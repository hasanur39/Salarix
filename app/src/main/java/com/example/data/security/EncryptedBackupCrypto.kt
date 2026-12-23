package com.example.data.security

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

@JsonClass(generateAdapter = true)
data class EncryptedBackupEnvelope(
    val salarixBackupFormat: String = EncryptedBackupCrypto.FORMAT_ID,
    val version: Int = EncryptedBackupCrypto.ENVELOPE_VERSION,
    val kdf: String = EncryptedBackupCrypto.KDF_ID,
    val iterations: Int = EncryptedBackupCrypto.DEFAULT_ITERATIONS,
    val salt: String = "",
    val iv: String = "",
    val ciphertext: String = ""
)

/**
 * Zero-knowledge password-protected backup encryption using AES-256-GCM + PBKDF2-HMAC-SHA256.
 * Header fields (format, version, kdf, iterations, salt) are authenticated as GCM AAD so any
 * tampering with metadata or ciphertext fails decryption immediately.
 */
object EncryptedBackupCrypto {

    const val FORMAT_ID = "AES-256-GCM-PBKDF2-SHA256"
    const val KDF_ID = "PBKDF2WithHmacSHA256"
    const val ENVELOPE_VERSION = 1
    const val DEFAULT_ITERATIONS = 210_000
    const val MIN_PASSWORD_LENGTH = 8

    private const val MAX_ENVELOPE_CHARS = 8 * 1024 * 1024
    private const val MIN_ALLOWED_ITERATIONS = 50_000
    private const val MAX_ALLOWED_ITERATIONS = 1_000_000
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val SALT_BYTES = 32
    private const val IV_BYTES = 12
    private const val TAG_BITS = 128

    private val secureRandom = SecureRandom()
    private val moshi: Moshi by lazy { Moshi.Builder().build() }
    private val adapter by lazy { moshi.adapter(EncryptedBackupEnvelope::class.java).indent("  ") }

    fun isEncryptedEnvelope(rawText: String): Boolean {
        val trimmed = rawText.trimStart('\uFEFF').trim()
        if (!trimmed.startsWith("{") || !trimmed.contains("salarixBackupFormat")) return false
        return try {
            val env = adapter.fromJson(trimmed) ?: return false
            env.salarixBackupFormat == FORMAT_ID && env.version == ENVELOPE_VERSION
        } catch (_: Exception) {
            false
        }
    }

    fun encryptJson(
        plainJson: String,
        password: CharArray,
        iterations: Int = DEFAULT_ITERATIONS
    ): String {
        require(password.size >= MIN_PASSWORD_LENGTH) {
            "Backup password must be at least $MIN_PASSWORD_LENGTH characters"
        }
        require(iterations in MIN_ALLOWED_ITERATIONS..MAX_ALLOWED_ITERATIONS) {
            "Invalid KDF iteration count"
        }

        val salt = ByteArray(SALT_BYTES).also { secureRandom.nextBytes(it) }
        val iv = ByteArray(IV_BYTES).also { secureRandom.nextBytes(it) }
        val saltB64 = CryptoEncoding.encodeBase64(salt)
        val plainBytes = plainJson.toByteArray(Charsets.UTF_8)
        val keyBytes = PinHasher.deriveKey(password, salt, iterations, 256)

        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(
                Cipher.ENCRYPT_MODE,
                SecretKeySpec(keyBytes, "AES"),
                GCMParameterSpec(TAG_BITS, iv)
            )
            cipher.updateAAD(buildAad(ENVELOPE_VERSION, KDF_ID, iterations, saltB64))
            val cipherBytes = cipher.doFinal(plainBytes)
            val envelope = EncryptedBackupEnvelope(
                salarixBackupFormat = FORMAT_ID,
                version = ENVELOPE_VERSION,
                kdf = KDF_ID,
                iterations = iterations,
                salt = saltB64,
                iv = CryptoEncoding.encodeBase64(iv),
                ciphertext = CryptoEncoding.encodeBase64(cipherBytes)
            )
            adapter.toJson(envelope)
        } finally {
            CryptoEncoding.wipe(plainBytes)
            CryptoEncoding.wipe(keyBytes)
            CryptoEncoding.wipe(salt)
            CryptoEncoding.wipe(iv)
        }
    }

    fun decryptJson(rawEnvelopeJson: String, password: CharArray): Result<String> {
        return runCatching {
            val cleaned = rawEnvelopeJson.trimStart('\uFEFF').trim()
            require(cleaned.isNotEmpty() && cleaned.length <= MAX_ENVELOPE_CHARS) {
                "Encrypted backup is empty or exceeds maximum allowed size."
            }
            val env = adapter.fromJson(cleaned)
                ?: throw IllegalArgumentException("Malformed encrypted backup.")
            require(env.salarixBackupFormat == FORMAT_ID) { "Unsupported encryption format." }
            require(env.version == ENVELOPE_VERSION) { "Unsupported backup envelope version." }
            require(env.kdf == KDF_ID) { "Unsupported KDF algorithm." }
            require(env.iterations in MIN_ALLOWED_ITERATIONS..MAX_ALLOWED_ITERATIONS) {
                "Unsafe KDF iteration count."
            }

            val salt = CryptoEncoding.decodeBase64(env.salt)
            val iv = CryptoEncoding.decodeBase64(env.iv)
            val cipherBytes = CryptoEncoding.decodeBase64(env.ciphertext)
            require(salt.size >= 16) { "Invalid backup salt." }
            require(iv.size == IV_BYTES) { "Invalid GCM IV length." }
            require(cipherBytes.size > 16) { "Invalid encrypted payload." }

            val keyBytes = PinHasher.deriveKey(password, salt, env.iterations, 256)
            var plainBytes: ByteArray? = null
            try {
                val cipher = Cipher.getInstance(TRANSFORMATION)
                cipher.init(
                    Cipher.DECRYPT_MODE,
                    SecretKeySpec(keyBytes, "AES"),
                    GCMParameterSpec(TAG_BITS, iv)
                )
                cipher.updateAAD(buildAad(env.version, env.kdf, env.iterations, env.salt))
                plainBytes = cipher.doFinal(cipherBytes)
                String(plainBytes, Charsets.UTF_8)
            } finally {
                CryptoEncoding.wipe(plainBytes)
                CryptoEncoding.wipe(keyBytes)
                CryptoEncoding.wipe(salt)
                CryptoEncoding.wipe(iv)
            }
        }
    }

    private fun buildAad(version: Int, kdf: String, iterations: Int, saltB64: String): ByteArray {
        return "SALARIX-BACKUP-V$version|$kdf|$iterations|$saltB64".toByteArray(Charsets.UTF_8)
    }
}
