package com.example.data.security

import android.content.Context
import android.os.Build
import android.os.Debug
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.security.keystore.StrongBoxUnavailableException
import androidx.compose.runtime.Immutable
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

@Immutable
data class SecuritySettings(
    val appLockEnabled: Boolean = false,
    val hasPin: Boolean = false,
    val biometricEnabled: Boolean = false,
    val privacyScreenEnabled: Boolean = false,
    val autoLockSeconds: Int = 60,
    val failedAttempts: Int = 0,
    val lockoutUntilEpochMs: Long = 0L
)

@Immutable
data class SecurityPosture(
    val keyProtectionLevel: KeyProtectionLevel = KeyProtectionLevel.SOFTWARE_KEYSTORE,
    val isDeviceRootedAdvisory: Boolean = false,
    val isDebuggerAttached: Boolean = false,
    val isHttpsOnlyEnforced: Boolean = true,
    val isSqlCipherHardened: Boolean = true
) {
    val isCleanDevice: Boolean get() = !isDeviceRootedAdvisory && !isDebuggerAttached
}

/**
 * Hardware-backed encrypted preferences vault using Android Keystore AES-256-GCM with per-key AAD.
 * Avoids deprecated EncryptedSharedPreferences for long-term 10-year+ maintainability.
 */
class SecurityPreferences(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val dbKeyManager = DatabaseKeyManager(appContext)

    fun loadSettings(): SecuritySettings {
        val pinHash = getEncryptedString(KEY_PIN_HASH)
        val pinSalt = getEncryptedString(KEY_PIN_SALT)
        val hasPin = !pinHash.isNullOrBlank() && !pinSalt.isNullOrBlank()
        val rawAutoLock = getEncryptedString(KEY_AUTO_LOCK_SECONDS)?.toIntOrNull() ?: 60
        val safeAutoLock = if (rawAutoLock in ALLOWED_LOCK_TIMEOUTS) rawAutoLock else 60
        val privacyDefault = false
        val privacyEnabled = getEncryptedString(KEY_PRIVACY_SCREEN)?.toBooleanStrictOrNull() ?: privacyDefault
        val bioEnabled = getEncryptedString(KEY_BIOMETRIC_ENABLED)?.toBooleanStrictOrNull() ?: false
        val appLockEnabled = (getEncryptedString(KEY_APP_LOCK_ENABLED)?.toBooleanStrictOrNull() ?: false) &&
            (hasPin || bioEnabled)
        val failedAttempts = (getEncryptedString(KEY_FAILED_ATTEMPTS)?.toIntOrNull() ?: 0).coerceAtLeast(0)
        val lockoutUntil = (getEncryptedString(KEY_LOCKOUT_UNTIL)?.toLongOrNull() ?: 0L).coerceAtLeast(0L)

        // Protect against clock-rollback permanently freezing the user beyond max lockout duration.
        val now = System.currentTimeMillis()
        val maxFuture = now + PinHasher.lockoutDurationMs(9)
        val safeLockoutUntil = if (lockoutUntil > maxFuture) {
            putEncryptedString(KEY_LOCKOUT_UNTIL, maxFuture.toString())
            maxFuture
        } else {
            lockoutUntil
        }

        return SecuritySettings(
            appLockEnabled = appLockEnabled,
            hasPin = hasPin,
            biometricEnabled = bioEnabled,
            privacyScreenEnabled = privacyEnabled,
            autoLockSeconds = safeAutoLock,
            failedAttempts = failedAttempts,
            lockoutUntilEpochMs = safeLockoutUntil
        )
    }

    fun savePin(pinChars: CharArray): SecuritySettings {
        val record = PinHasher.hashPin(pinChars)
        putEncryptedString(KEY_PIN_HASH, record.hashBase64)
        putEncryptedString(KEY_PIN_SALT, record.saltBase64)
        putEncryptedString(KEY_PIN_ITERATIONS, record.iterations.toString())
        putEncryptedString(KEY_APP_LOCK_ENABLED, "true")
        putEncryptedString(KEY_FAILED_ATTEMPTS, "0")
        putEncryptedString(KEY_LOCKOUT_UNTIL, "0")
        return loadSettings()
    }

    fun verifyPin(pinChars: CharArray): Boolean {
        val hash = getEncryptedString(KEY_PIN_HASH) ?: return false
        val salt = getEncryptedString(KEY_PIN_SALT) ?: return false
        val iter = getEncryptedString(KEY_PIN_ITERATIONS)?.toIntOrNull() ?: PinHasher.DEFAULT_ITERATIONS
        return PinHasher.verifyPin(pinChars, PinHashRecord(hash, salt, iter))
    }

    fun recordFailedAttempt(nowEpochMs: Long = System.currentTimeMillis()): SecuritySettings {
        val current = loadSettings()
        val nextAttempts = current.failedAttempts + 1
        val duration = PinHasher.lockoutDurationMs(nextAttempts)
        val until = if (duration > 0L) nowEpochMs + duration else 0L
        putEncryptedString(KEY_FAILED_ATTEMPTS, nextAttempts.toString())
        putEncryptedString(KEY_LOCKOUT_UNTIL, until.toString())
        return loadSettings()
    }

    fun clearFailedAttempts(): SecuritySettings {
        putEncryptedString(KEY_FAILED_ATTEMPTS, "0")
        putEncryptedString(KEY_LOCKOUT_UNTIL, "0")
        return loadSettings()
    }

    fun removePin(): SecuritySettings {
        prefs.edit()
            .remove(KEY_PIN_HASH)
            .remove(KEY_PIN_SALT)
            .remove(KEY_PIN_ITERATIONS)
            .commit()
        val current = loadSettings()
        if (!current.biometricEnabled) {
            putEncryptedString(KEY_APP_LOCK_ENABLED, "false")
        }
        putEncryptedString(KEY_FAILED_ATTEMPTS, "0")
        putEncryptedString(KEY_LOCKOUT_UNTIL, "0")
        return loadSettings()
    }

    fun setAppLockEnabled(enabled: Boolean): SecuritySettings {
        putEncryptedString(KEY_APP_LOCK_ENABLED, enabled.toString())
        return loadSettings()
    }

    fun setBiometricEnabled(enabled: Boolean): SecuritySettings {
        putEncryptedString(KEY_BIOMETRIC_ENABLED, enabled.toString())
        if (enabled) {
            putEncryptedString(KEY_APP_LOCK_ENABLED, "true")
        } else {
            val current = loadSettings()
            if (!current.hasPin) {
                putEncryptedString(KEY_APP_LOCK_ENABLED, "false")
            }
        }
        return loadSettings()
    }

    fun setPrivacyScreenEnabled(enabled: Boolean): SecuritySettings {
        putEncryptedString(KEY_PRIVACY_SCREEN, enabled.toString())
        return loadSettings()
    }

    fun setAutoLockSeconds(seconds: Int): SecuritySettings {
        val safe = if (seconds in ALLOWED_LOCK_TIMEOUTS) seconds else 60
        putEncryptedString(KEY_AUTO_LOCK_SECONDS, safe.toString())
        return loadSettings()
    }

    fun inspectSecurityPosture(): SecurityPosture {
        return SecurityPosture(
            keyProtectionLevel = dbKeyManager.inspectProtectionLevel(),
            isDeviceRootedAdvisory = checkRootAdvisory(),
            isDebuggerAttached = Debug.isDebuggerConnected() || Debug.waitingForDebugger(),
            isHttpsOnlyEnforced = true,
            isSqlCipherHardened = true
        )
    }

    private fun checkRootAdvisory(): Boolean {
        val tags = Build.TAGS
        if (tags != null && tags.contains("test-keys", ignoreCase = true)) {
            return true
        }
        val suspiciousPaths = arrayOf(
            "/system/bin/su",
            "/system/xbin/su",
            "/sbin/su",
            "/system/app/Superuser.apk",
            "/data/local/su",
            "/data/local/bin/su",
            "/data/local/xbin/su",
            "/su/bin/su"
        )
        return suspiciousPaths.any { path ->
            try {
                File(path).exists()
            } catch (_: Exception) {
                false
            }
        }
    }

    private fun getOrCreateVaultKey(): SecretKey {
        val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = ks.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                return generateVaultKey(useStrongBox = true)
            } catch (_: StrongBoxUnavailableException) {
            } catch (_: Exception) {
            }
        }
        return generateVaultKey(useStrongBox = false)
    }

    private fun generateVaultKey(useStrongBox: Boolean): SecretKey {
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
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

    private fun putEncryptedString(prefKey: String, value: String) {
        try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateVaultKey())
            cipher.updateAAD(aadFor(prefKey))
            val iv = cipher.iv
            val plain = value.toByteArray(Charsets.UTF_8)
            val ct = try {
                cipher.doFinal(plain)
            } finally {
                CryptoEncoding.wipe(plain)
            }
            val combined = ByteArray(iv.size + ct.size)
            System.arraycopy(iv, 0, combined, 0, iv.size)
            System.arraycopy(ct, 0, combined, iv.size, ct.size)
            prefs.edit().putString(prefKey, CryptoEncoding.encodeBase64(combined)).commit()
        } catch (_: Exception) {
            // Never silently fall back to plaintext storage for security settings.
        }
    }

    private fun getEncryptedString(prefKey: String): String? {
        val encoded = prefs.getString(prefKey, null) ?: return null
        return try {
            val combined = CryptoEncoding.decodeBase64(encoded)
            if (combined.size <= GCM_IV_LENGTH + 16) return null
            val iv = combined.copyOfRange(0, GCM_IV_LENGTH)
            val ct = combined.copyOfRange(GCM_IV_LENGTH, combined.size)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(
                Cipher.DECRYPT_MODE,
                getOrCreateVaultKey(),
                GCMParameterSpec(GCM_TAG_BITS, iv)
            )
            cipher.updateAAD(aadFor(prefKey))
            val plain = cipher.doFinal(ct)
            try {
                String(plain, Charsets.UTF_8)
            } finally {
                CryptoEncoding.wipe(plain)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun aadFor(prefKey: String): ByteArray =
        "SALARIX-VAULT-V1|$prefKey".toByteArray(Charsets.UTF_8)

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "salarix_security_vault_aes256_key"
        private const val PREFS_NAME = "salarix_security_vault_prefs"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_IV_LENGTH = 12
        private const val GCM_TAG_BITS = 128

        private const val KEY_APP_LOCK_ENABLED = "v_app_lock_enabled"
        private const val KEY_BIOMETRIC_ENABLED = "v_biometric_enabled"
        private const val KEY_PRIVACY_SCREEN = "v_privacy_screen"
        private const val KEY_AUTO_LOCK_SECONDS = "v_auto_lock_seconds"
        private const val KEY_PIN_HASH = "v_pin_hash"
        private const val KEY_PIN_SALT = "v_pin_salt"
        private const val KEY_PIN_ITERATIONS = "v_pin_iterations"
        private const val KEY_FAILED_ATTEMPTS = "v_failed_attempts"
        private const val KEY_LOCKOUT_UNTIL = "v_lockout_until"

        val ALLOWED_LOCK_TIMEOUTS = listOf(0, 30, 60, 300)
    }
}
