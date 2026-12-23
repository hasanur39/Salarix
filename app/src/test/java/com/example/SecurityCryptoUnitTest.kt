package com.example

import com.example.data.security.CryptoEncoding
import com.example.data.security.EncryptedBackupCrypto
import com.example.data.security.PasswordStrength
import com.example.data.security.PinHasher
import com.example.data.update.AppUpdateChecker
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SecurityCryptoUnitTest {

    @Test
    fun `base64 codec roundtrips empty and arbitrary lengths cleanly`() {
        val samples = listOf(
            ByteArray(0),
            "a".toByteArray(Charsets.UTF_8),
            "ab".toByteArray(Charsets.UTF_8),
            "abc".toByteArray(Charsets.UTF_8),
            "Salarix AES-256-GCM vault test!".toByteArray(Charsets.UTF_8)
        )
        samples.forEach { raw ->
            val encoded = CryptoEncoding.encodeBase64(raw)
            val decoded = CryptoEncoding.decodeBase64(encoded)
            assertArrayEquals(raw, decoded)
        }
        assertEquals("YWJj", CryptoEncoding.encodeBase64("abc".toByteArray(Charsets.UTF_8)))
    }

    @Test
    fun `constant time equals and wipe work properly`() {
        val a = byteArrayOf(1, 2, 3, 4)
        val b = byteArrayOf(1, 2, 3, 4)
        val c = byteArrayOf(1, 2, 3, 5)
        assertTrue(CryptoEncoding.constantTimeEquals(a, b))
        assertFalse(CryptoEncoding.constantTimeEquals(a, c))

        CryptoEncoding.wipe(a)
        assertArrayEquals(byteArrayOf(0, 0, 0, 0), a)

        val chars = charArrayOf('9', '4', '8', '1', '2', '3')
        CryptoEncoding.wipe(chars)
        assertTrue(chars.all { it == '\u0000' })
    }

    @Test
    fun `pin hasher validates, salts uniquely, and rejects wrong pins`() {
        assertTrue(PinHasher.isValidPinFormat("482910"))
        assertFalse(PinHasher.isValidPinFormat("12345"))
        assertFalse(PinHasher.isValidPinFormat("12345a"))

        val record1 = PinHasher.hashPin("482910".toCharArray(), iterations = 15_000)
        val record2 = PinHasher.hashPin("482910".toCharArray(), iterations = 15_000)
        assertNotEquals(record1.saltBase64, record2.saltBase64)
        assertNotEquals(record1.hashBase64, record2.hashBase64)

        assertTrue(PinHasher.verifyPin("482910".toCharArray(), record1))
        assertFalse(PinHasher.verifyPin("482911".toCharArray(), record1))
        assertFalse(PinHasher.verifyPin("482910".toCharArray(), record1.copy(iterations = 100)))
    }

    @Test
    fun `exponential lockout escalates strictly after 5 attempts`() {
        assertEquals(0L, PinHasher.lockoutDurationMs(0))
        assertEquals(0L, PinHasher.lockoutDurationMs(4))
        assertEquals(30_000L, PinHasher.lockoutDurationMs(5))
        assertEquals(60_000L, PinHasher.lockoutDurationMs(6))
        assertEquals(300_000L, PinHasher.lockoutDurationMs(7))
        assertEquals(900_000L, PinHasher.lockoutDurationMs(8))
        assertEquals(1_800_000L, PinHasher.lockoutDurationMs(12))
    }

    @Test
    fun `password strength meter classifies weak fair strong and excellent`() {
        assertEquals(PasswordStrength.WEAK, PinHasher.evaluatePasswordStrength("abc"))
        assertEquals(PasswordStrength.WEAK, PinHasher.evaluatePasswordStrength("abcdefgh"))
        assertEquals(PasswordStrength.FAIR, PinHasher.evaluatePasswordStrength("abcdef12"))
        assertEquals(PasswordStrength.STRONG, PinHasher.evaluatePasswordStrength("Salarix2026"))
        assertEquals(PasswordStrength.EXCELLENT, PinHasher.evaluatePasswordStrength("S@larix!2026Vault"))
    }

    @Test
    fun `encrypted backup roundtrips and rejects wrong password or tampering`() {
        val sampleJson = """{"formatVersion":2,"salary":{"basic":15000},"months":[{"monthId":"2026-12"}]}"""
        val password = "Str0ng!VaultPassword".toCharArray()

        val encrypted = EncryptedBackupCrypto.encryptJson(sampleJson, password, iterations = 60_000)
        assertTrue(EncryptedBackupCrypto.isEncryptedEnvelope(encrypted))
        assertFalse(EncryptedBackupCrypto.isEncryptedEnvelope(sampleJson))
        assertFalse(encrypted.contains("15000"))

        val decrypted = EncryptedBackupCrypto.decryptJson(encrypted, password)
        assertTrue(decrypted.isSuccess)
        assertEquals(sampleJson, decrypted.getOrThrow())

        val wrongPass = EncryptedBackupCrypto.decryptJson(encrypted, "Wr0ng!VaultPassword".toCharArray())
        assertTrue(wrongPass.isFailure)

        // Tampering with AAD header (iterations) must fail GCM authentication tag verification
        val tamperedHeader = encrypted.replace("60000", "60001")
        assertTrue(EncryptedBackupCrypto.decryptJson(tamperedHeader, password).isFailure)

        // Tampering with ciphertext body must fail GCM authentication tag verification
        val lastQuote = encrypted.lastIndexOf("\"")
        val mutatedChar = if (encrypted[lastQuote - 2] == 'A') 'B' else 'A'
        val tamperedBody = encrypted.substring(0, lastQuote - 2) + mutatedChar + encrypted.substring(lastQuote - 1)
        assertTrue(EncryptedBackupCrypto.decryptJson(tamperedBody, password).isFailure)

        // Leading UTF-8 BOM should still decrypt cleanly; empty envelope must fail
        val withBom = EncryptedBackupCrypto.decryptJson("\uFEFF$encrypted", password)
        assertTrue(withBom.isSuccess)
        assertEquals(sampleJson, withBom.getOrThrow())
        assertTrue(EncryptedBackupCrypto.decryptJson("", password).isFailure)
    }

    @Test
    fun `github url validator strictly enforces https and trusted hosts`() {
        assertTrue(AppUpdateChecker.isTrustedGitHubHttpsUrl("https://api.github.com/repos/hasanur39/Salarix/releases/latest"))
        assertTrue(AppUpdateChecker.isTrustedGitHubHttpsUrl("https://github.com/hasanur39/Salarix/releases/download/v1.0/app.apk"))
        assertTrue(AppUpdateChecker.isTrustedGitHubHttpsUrl("https://objects.githubusercontent.com/file.apk"))
        assertFalse(AppUpdateChecker.isTrustedGitHubHttpsUrl("http://github.com/hasanur39/Salarix/releases/latest"))
        assertFalse(AppUpdateChecker.isTrustedGitHubHttpsUrl("https://github.com.evil.example/app.apk"))
        assertFalse(AppUpdateChecker.isTrustedGitHubHttpsUrl("https://user@github.com/hasanur39/Salarix"))
        assertFalse(AppUpdateChecker.isTrustedGitHubHttpsUrl("https://github.com:8443/hasanur39/Salarix"))
        assertFalse(AppUpdateChecker.isTrustedGitHubHttpsUrl("https://github.com/hasanur39/\nSalarix"))
        assertFalse(AppUpdateChecker.isTrustedGitHubHttpsUrl("javascript:alert(1)"))

        assertEquals("hasanur39/Salarix", AppUpdateChecker.normalizeGitHubRepo("hasanur39/Salarix"))
        assertEquals("hasanur39/my.repo-1", AppUpdateChecker.normalizeGitHubRepo("https://github.com/hasanur39/my.repo-1.git"))
        assertEquals(null, AppUpdateChecker.normalizeGitHubRepo("../admin"))
        assertEquals(null, AppUpdateChecker.normalizeGitHubRepo("owner/.."))
        assertEquals(null, AppUpdateChecker.normalizeGitHubRepo("owner/.hidden"))
        assertEquals(null, AppUpdateChecker.normalizeGitHubRepo("-owner/repo"))
    }
}
