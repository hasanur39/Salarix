package com.example.data.security

import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class PinHashRecord(
    val hashBase64: String,
    val saltBase64: String,
    val iterations: Int
)

enum class PasswordStrength {
    WEAK,
    FAIR,
    STRONG,
    EXCELLENT
}

/**
 * OWASP-aligned PBKDF2-HMAC-SHA256 hashing for app PINs, password strength checks,
 * and exponential brute-force lockout scheduling.
 */
object PinHasher {

    const val DEFAULT_ITERATIONS = 210_000
    const val MIN_PIN_LENGTH = 6
    const val MAX_PIN_LENGTH = 6
    private const val SALT_BYTES = 32
    private const val KEY_BITS = 256
    private const val KDF_ALGORITHM = "PBKDF2WithHmacSHA256"

    private val secureRandom = SecureRandom()

    fun isValidPinFormat(pin: String): Boolean =
        pin.length == MIN_PIN_LENGTH && pin.all { it in '0'..'9' }

    fun hashPin(pinChars: CharArray, iterations: Int = DEFAULT_ITERATIONS): PinHashRecord {
        require(pinChars.size == MIN_PIN_LENGTH && pinChars.all { it in '0'..'9' }) {
            "PIN must be exactly $MIN_PIN_LENGTH digits"
        }
        val salt = ByteArray(SALT_BYTES).also { secureRandom.nextBytes(it) }
        val derived = deriveKey(pinChars, salt, iterations)
        return try {
            PinHashRecord(
                hashBase64 = CryptoEncoding.encodeBase64(derived),
                saltBase64 = CryptoEncoding.encodeBase64(salt),
                iterations = iterations
            )
        } finally {
            CryptoEncoding.wipe(derived)
            CryptoEncoding.wipe(salt)
        }
    }

    fun verifyPin(pinChars: CharArray, record: PinHashRecord): Boolean {
        if (record.iterations < 10_000) return false
        val salt = try {
            CryptoEncoding.decodeBase64(record.saltBase64)
        } catch (_: Exception) {
            return false
        }
        val expected = try {
            CryptoEncoding.decodeBase64(record.hashBase64)
        } catch (_: Exception) {
            CryptoEncoding.wipe(salt)
            return false
        }
        if (salt.isEmpty() || expected.isEmpty()) {
            CryptoEncoding.wipe(salt)
            CryptoEncoding.wipe(expected)
            return false
        }
        val actual = deriveKey(pinChars, salt, record.iterations)
        return try {
            CryptoEncoding.constantTimeEquals(actual, expected)
        } finally {
            CryptoEncoding.wipe(actual)
            CryptoEncoding.wipe(expected)
            CryptoEncoding.wipe(salt)
        }
    }

    fun deriveKey(password: CharArray, salt: ByteArray, iterations: Int, keyBits: Int = KEY_BITS): ByteArray {
        val spec = PBEKeySpec(password, salt, iterations, keyBits)
        return try {
            SecretKeyFactory.getInstance(KDF_ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    /**
     * Persistent exponential backoff after repeated wrong PIN entries:
     * - 1..4 failures: no lockout (0 ms)
     * - 5 failures: 30s
     * - 6 failures: 60s
     * - 7 failures: 5 min
     * - 8 failures: 15 min
     * - 9+ failures: 30 min
     */
    fun lockoutDurationMs(failedAttempts: Int): Long = when {
        failedAttempts < 5 -> 0L
        failedAttempts == 5 -> 30_000L
        failedAttempts == 6 -> 60_000L
        failedAttempts == 7 -> 300_000L
        failedAttempts == 8 -> 900_000L
        else -> 1_800_000L
    }

    fun evaluatePasswordStrength(password: String): PasswordStrength {
        if (password.length < 8) return PasswordStrength.WEAK
        var score = 0
        if (password.length >= 10) score++
        if (password.length >= 14) score++
        if (password.any { it.isUpperCase() }) score++
        if (password.any { it.isLowerCase() }) score++
        if (password.any { it.isDigit() }) score++
        if (password.any { !it.isLetterOrDigit() }) score++
        return when {
            score >= 5 -> PasswordStrength.EXCELLENT
            score >= 4 -> PasswordStrength.STRONG
            score >= 2 -> PasswordStrength.FAIR
            else -> PasswordStrength.WEAK
        }
    }
}
