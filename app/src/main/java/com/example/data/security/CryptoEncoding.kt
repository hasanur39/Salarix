package com.example.data.security

import java.security.MessageDigest
import java.util.Arrays

/**
 * Pure-Kotlin cryptographic encoding & memory-hygiene helpers.
 * Works identically on Android API 24+ and pure JVM unit tests without android.util stubs.
 */
object CryptoEncoding {

    private const val BASE64_ALPHABET =
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"

    private val DECODE_TABLE = IntArray(128) { -1 }.apply {
        BASE64_ALPHABET.forEachIndexed { idx, ch -> this[ch.code] = idx }
        this['='.code] = -2
    }

    fun encodeBase64(input: ByteArray): String {
        if (input.isEmpty()) return ""
        val out = StringBuilder(((input.size + 2) / 3) * 4)
        var i = 0
        while (i < input.size) {
            val b0 = input[i].toInt() and 0xFF
            val hasB1 = i + 1 < input.size
            val hasB2 = i + 2 < input.size
            val b1 = if (hasB1) input[i + 1].toInt() and 0xFF else 0
            val b2 = if (hasB2) input[i + 2].toInt() and 0xFF else 0

            val triplet = (b0 shl 16) or (b1 shl 8) or b2
            out.append(BASE64_ALPHABET[(triplet ushr 18) and 0x3F])
            out.append(BASE64_ALPHABET[(triplet ushr 12) and 0x3F])
            out.append(if (hasB1) BASE64_ALPHABET[(triplet ushr 6) and 0x3F] else '=')
            out.append(if (hasB2) BASE64_ALPHABET[triplet and 0x3F] else '=')
            i += 3
        }
        return out.toString()
    }

    fun decodeBase64(input: String): ByteArray {
        val cleaned = buildString(input.length) {
            for (ch in input) {
                if (ch != '\n' && ch != '\r' && ch != ' ' && ch != '\t') {
                    append(ch)
                }
            }
        }
        if (cleaned.isEmpty()) return ByteArray(0)
        require(cleaned.length % 4 == 0) { "Invalid Base64 length" }

        val padding = when {
            cleaned.endsWith("==") -> 2
            cleaned.endsWith("=") -> 1
            else -> 0
        }
        val outLen = (cleaned.length / 4) * 3 - padding
        val out = ByteArray(outLen)
        var outIdx = 0
        var i = 0
        while (i < cleaned.length) {
            val c0 = decodeChar(cleaned[i])
            val c1 = decodeChar(cleaned[i + 1])
            val c2 = decodeChar(cleaned[i + 2])
            val c3 = decodeChar(cleaned[i + 3])
            require(c0 >= 0 && c1 >= 0) { "Invalid Base64 character" }
            val v2 = if (c2 == -2) 0 else { require(c2 >= 0) { "Invalid Base64 character" }; c2 }
            val v3 = if (c3 == -2) 0 else { require(c3 >= 0) { "Invalid Base64 character" }; c3 }

            val triplet = (c0 shl 18) or (c1 shl 12) or (v2 shl 6) or v3
            if (outIdx < outLen) out[outIdx++] = ((triplet ushr 16) and 0xFF).toByte()
            if (outIdx < outLen) out[outIdx++] = ((triplet ushr 8) and 0xFF).toByte()
            if (outIdx < outLen) out[outIdx++] = (triplet and 0xFF).toByte()
            i += 4
        }
        return out
    }

    private fun decodeChar(ch: Char): Int {
        val code = ch.code
        require(code < 128) { "Invalid Base64 character" }
        val v = DECODE_TABLE[code]
        require(v != -1) { "Invalid Base64 character" }
        return v
    }

    /** Constant-time byte-array equality check to resist timing side-channels. */
    fun constantTimeEquals(a: ByteArray, b: ByteArray): Boolean = MessageDigest.isEqual(a, b)

    /** Best-effort zeroization of sensitive key / passphrase material in memory. */
    fun wipe(bytes: ByteArray?) {
        if (bytes != null) Arrays.fill(bytes, 0.toByte())
    }

    /** Best-effort zeroization of sensitive character arrays (PIN / passwords) in memory. */
    fun wipe(chars: CharArray?) {
        if (chars != null) Arrays.fill(chars, '\u0000')
    }
}
