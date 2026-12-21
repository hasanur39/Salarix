package com.example.data.security

import android.content.Context
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyInfo
import android.security.keystore.KeyProperties
import android.security.keystore.StrongBoxUnavailableException
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec

enum class KeyProtectionLevel {
    STRONGBOX,
    HARDWARE_TEE,
    SOFTWARE_KEYSTORE
}

/**
 * Manages the SQLCipher database passphrase using an Android Keystore AES-256-GCM master key.
 * - Prefers StrongBox dedicated hardware security module on Android 9+ with automatic TEE fallback.
 * - Binds wrapped ciphertext to a versioned AAD label so entries cannot be swapped across keys.
 * - Transparently migrates legacy v1 wrapped passphrases to v2 without losing existing databases.
 */
class DatabaseKeyManager(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun getOrCreatePassphrase(): ByteArray {
        val v2Encoded = prefs.getString(KEY_WRAPPED_PASSPHRASE_V2, null)
        if (v2Encoded != null) {
            return decryptPassphrase(v2Encoded, useAad = true)
        }

        // Transparently migrate existing v1 passphrase if present so user data is preserved.
        val v1Encoded = prefs.getString(KEY_WRAPPED_PASSPHRASE_V1, null)
        if (v1Encoded != null) {
            val legacyPlain = decryptPassphrase(v1Encoded, useAad = false)
            return try {
                val rewrapped = encryptPassphrase(legacyPlain)
                check(
                    prefs.edit()
                        .putString(KEY_WRAPPED_PASSPHRASE_V2, rewrapped)
                        .remove(KEY_WRAPPED_PASSPHRASE_V1)
                        .commit()
                ) { "Failed to migrate wrapped database passphrase" }
                legacyPlain.copyOf()
            } finally {
                CryptoEncoding.wipe(legacyPlain)
            }
        }

        val rawPassphrase = ByteArray(PASSPHRASE_BYTES).apply {
            SecureRandom().nextBytes(this)
        }
        val wrapped = encryptPassphrase(rawPassphrase)
        check(prefs.edit().putString(KEY_WRAPPED_PASSPHRASE_V2, wrapped).commit()) {
            "Failed to persist wrapped database passphrase"
        }
        return rawPassphrase
    }

    fun inspectProtectionLevel(): KeyProtectionLevel {
        return try {
            val key = getOrCreateMasterKey()
            val factory = SecretKeyFactory.getInstance(key.algorithm, ANDROID_KEYSTORE)
            val keyInfo = factory.getKeySpec(key, KeyInfo::class.java) as? KeyInfo
                ?: return KeyProtectionLevel.SOFTWARE_KEYSTORE
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                    when (keyInfo.securityLevel) {
                        KeyProperties.SECURITY_LEVEL_STRONGBOX -> KeyProtectionLevel.STRONGBOX
                        KeyProperties.SECURITY_LEVEL_TRUSTED_ENVIRONMENT -> KeyProtectionLevel.HARDWARE_TEE
                        else -> KeyProtectionLevel.SOFTWARE_KEYSTORE
                    }
                }
                else -> {
                    @Suppress("DEPRECATION")
                    if (keyInfo.isInsideSecureHardware) {
                        KeyProtectionLevel.HARDWARE_TEE
                    } else {
                        KeyProtectionLevel.SOFTWARE_KEYSTORE
                    }
                }
            }
        } catch (_: Exception) {
            KeyProtectionLevel.SOFTWARE_KEYSTORE
        }
    }

    private fun getOrCreateMasterKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                return generateMasterKey(useStrongBox = true)
            } catch (_: StrongBoxUnavailableException) {
                // Device lacks dedicated StrongBox HSM; fall back cleanly to TEE hardware Keystore.
            } catch (_: Exception) {
                // Some OEMs throw ProviderException for StrongBox; fall back to standard Keystore.
            }
        }
        return generateMasterKey(useStrongBox = false)
    }

    private fun generateMasterKey(useStrongBox: Boolean): SecretKey {
        val generator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEYSTORE
        )
        val builder = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setRandomizedEncryptionRequired(true)

        if (useStrongBox && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            builder.setIsStrongBoxBacked(true)
        }
        generator.init(builder.build())
        return generator.generateKey()
    }

    private fun encryptPassphrase(plainBytes: ByteArray): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateMasterKey())
        cipher.updateAAD(PASSPHRASE_AAD)
        val iv = cipher.iv
        val cipherText = cipher.doFinal(plainBytes)
        val combined = ByteArray(iv.size + cipherText.size)
        System.arraycopy(iv, 0, combined, 0, iv.size)
        System.arraycopy(cipherText, 0, combined, iv.size, cipherText.size)
        return CryptoEncoding.encodeBase64(combined)
    }

    private fun decryptPassphrase(encoded: String, useAad: Boolean): ByteArray {
        val combined = CryptoEncoding.decodeBase64(encoded)
        require(combined.size > GCM_IV_LENGTH + 16) { "Corrupted wrapped database key" }
        val iv = combined.copyOfRange(0, GCM_IV_LENGTH)
        val cipherText = combined.copyOfRange(GCM_IV_LENGTH, combined.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        val spec = GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateMasterKey(), spec)
        if (useAad) {
            cipher.updateAAD(PASSPHRASE_AAD)
        }
        return cipher.doFinal(cipherText)
    }

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "my_finances_db_aes256_key"
        private const val PREFS_NAME = "my_finances_keystore_prefs"
        private const val KEY_WRAPPED_PASSPHRASE_V1 = "wrapped_db_passphrase_v1"
        private const val KEY_WRAPPED_PASSPHRASE_V2 = "wrapped_db_passphrase_v2"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_IV_LENGTH = 12
        private const val GCM_TAG_LENGTH_BITS = 128
        private const val PASSPHRASE_BYTES = 32
        private val PASSPHRASE_AAD = "salarix_db_passphrase_v2".toByteArray(Charsets.UTF_8)
    }
}
