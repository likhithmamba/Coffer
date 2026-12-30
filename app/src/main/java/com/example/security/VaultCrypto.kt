package com.example.security

import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Authenticated AES-256-GCM vault encryption using PBKDF2WithHmacSHA256 (120,000 iterations).
 * Uses only standard JDK/Android crypto primitives and API 24-safe Base64 encoding.
 */
object VaultCrypto {
    private const val ENVELOPE_FORMAT = "COFFER_VAULT_V1"
    private const val PBKDF2_ITERATIONS = 120_000
    private const val SALT_BYTES = 16
    private const val IV_BYTES = 12
    private const val KEY_BITS = 256
    private const val GCM_TAG_BITS = 128

    private val stringFieldRegex = Regex(""""([a-z]+)"\s*:\s*"([A-Za-z0-9+/=_\-]+)"""")
    private val intFieldRegex = Regex(""""iterations"\s*:\s*([0-9]{1,7})""")

    fun encrypt(plaintextUtf8: String, passphrase: String): String {
        require(passphrase.length >= 8) { "Passphrase must be at least 8 characters" }
        val random = SecureRandom()
        val salt = ByteArray(SALT_BYTES).also { random.nextBytes(it) }
        val iv = ByteArray(IV_BYTES).also { random.nextBytes(it) }

        val chars = passphrase.toCharArray()
        val keyBytes = try {
            deriveKey(chars, salt, PBKDF2_ITERATIONS)
        } finally {
            chars.fill('\u0000')
        }

        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(
                Cipher.ENCRYPT_MODE,
                SecretKeySpec(keyBytes, "AES"),
                GCMParameterSpec(GCM_TAG_BITS, iv)
            )
            val ciphertext = cipher.doFinal(plaintextUtf8.toByteArray(Charsets.UTF_8))

            val saltB64 = PortableBase64.encode(salt)
            val ivB64 = PortableBase64.encode(iv)
            val ctB64 = PortableBase64.encode(ciphertext)
            """{"format":"$ENVELOPE_FORMAT","iterations":$PBKDF2_ITERATIONS,"salt":"$saltB64","iv":"$ivB64","ciphertext":"$ctB64"}"""
        } finally {
            keyBytes.fill(0)
        }
    }

    fun decrypt(envelopeJson: String, passphrase: String): String {
        require(passphrase.isNotEmpty()) { "Enter the vault passphrase" }
        val fields = mutableMapOf<String, String>()
        for (m in stringFieldRegex.findAll(envelopeJson)) {
            fields[m.groupValues[1]] = m.groupValues[2]
        }
        val format = fields["format"]
        require(format == ENVELOPE_FORMAT) { "Unrecognized backup format" }

        val iterations = intFieldRegex.find(envelopeJson)?.groupValues?.getOrNull(1)?.toIntOrNull()
            ?: throw IllegalArgumentException("Missing key derivation parameters")
        require(iterations in 10_000..600_000) { "Unsupported key derivation parameters" }

        val salt = PortableBase64.decode(fields["salt"] ?: throw IllegalArgumentException("Missing salt"))
        val iv = PortableBase64.decode(fields["iv"] ?: throw IllegalArgumentException("Missing IV"))
        val ciphertext = PortableBase64.decode(fields["ciphertext"] ?: throw IllegalArgumentException("Missing ciphertext"))
        require(salt.size == SALT_BYTES && iv.size == IV_BYTES && ciphertext.isNotEmpty()) {
            "Corrupted backup envelope"
        }

        val chars = passphrase.toCharArray()
        val keyBytes = try {
            deriveKey(chars, salt, iterations)
        } finally {
            chars.fill('\u0000')
        }

        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(
                Cipher.DECRYPT_MODE,
                SecretKeySpec(keyBytes, "AES"),
                GCMParameterSpec(GCM_TAG_BITS, iv)
            )
            val plain = cipher.doFinal(ciphertext)
            String(plain, Charsets.UTF_8)
        } finally {
            keyBytes.fill(0)
        }
    }

    private fun deriveKey(passphrase: CharArray, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(passphrase, salt, iterations, KEY_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}

/** Pure RFC-4648 Base64 codec working identically on Android API 24+ and JVM unit tests. */
internal object PortableBase64 {
    private const val ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
    private val decodeTable = IntArray(128) { -1 }.apply {
        for (i in ALPHABET.indices) this[ALPHABET[i].code] = i
    }

    fun encode(data: ByteArray): String {
        val out = StringBuilder(((data.size + 2) / 3) * 4)
        var i = 0
        while (i < data.size) {
            val b0 = data[i].toInt() and 0xFF
            val b1 = if (i + 1 < data.size) data[i + 1].toInt() and 0xFF else 0
            val b2 = if (i + 2 < data.size) data[i + 2].toInt() and 0xFF else 0
            val triple = (b0 shl 16) or (b1 shl 8) or b2
            out.append(ALPHABET[(triple shr 18) and 0x3F])
            out.append(ALPHABET[(triple shr 12) and 0x3F])
            out.append(if (i + 1 < data.size) ALPHABET[(triple shr 6) and 0x3F] else '=')
            out.append(if (i + 2 < data.size) ALPHABET[triple and 0x3F] else '=')
            i += 3
        }
        return out.toString()
    }

    fun decode(input: String): ByteArray {
        val cleaned = input.filter { !it.isWhitespace() }
        require(cleaned.length % 4 == 0) { "Invalid Base64 length" }
        val padding = when {
            cleaned.endsWith("==") -> 2
            cleaned.endsWith("=") -> 1
            else -> 0
        }
        val outLen = (cleaned.length / 4) * 3 - padding
        val out = ByteArray(outLen.coerceAtLeast(0))
        var outIdx = 0
        var i = 0
        while (i < cleaned.length) {
            val c0 = decodeChar(cleaned[i])
            val c1 = decodeChar(cleaned[i + 1])
            val c2 = if (cleaned[i + 2] == '=') 0 else decodeChar(cleaned[i + 2])
            val c3 = if (cleaned[i + 3] == '=') 0 else decodeChar(cleaned[i + 3])
            val triple = (c0 shl 18) or (c1 shl 12) or (c2 shl 6) or c3
            if (outIdx < outLen) out[outIdx++] = ((triple shr 16) and 0xFF).toByte()
            if (outIdx < outLen) out[outIdx++] = ((triple shr 8) and 0xFF).toByte()
            if (outIdx < outLen) out[outIdx++] = (triple and 0xFF).toByte()
            i += 4
        }
        return out
    }

    private fun decodeChar(c: Char): Int {
        val code = c.code
        require(code in 0..127 && decodeTable[code] >= 0) { "Invalid Base64 character" }
        return decodeTable[code]
    }
}
