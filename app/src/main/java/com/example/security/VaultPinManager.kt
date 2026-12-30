package com.example.security

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Cryptographic PIN hashing helper for Coffer's optional offline Vault Lock.
 * Uses PBKDF2WithHmacSHA256 with a random 16-byte salt and constant-time equality check.
 * Never persists plaintext PINs.
 */
object VaultPinManager {
    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val ITERATIONS = 80_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16
    const val MIN_PIN_LENGTH = 4
    const val MAX_PIN_LENGTH = 6
    const val MAX_ATTEMPTS_BEFORE_COOLDOWN = 5

    data class HashedPin(val hashHex: String, val saltHex: String)

    fun isValidPinFormat(pin: String): Boolean =
        pin.length in MIN_PIN_LENGTH..MAX_PIN_LENGTH && pin.all { it.isDigit() }

    fun hashPin(pin: String): HashedPin {
        require(isValidPinFormat(pin)) { "PIN must be $MIN_PIN_LENGTH–$MAX_PIN_LENGTH digits." }
        val salt = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(salt)
        val hash = derive(pin, salt)
        return HashedPin(hashHex = hash.toHex(), saltHex = salt.toHex())
    }

    fun verifyPin(pin: String, storedHashHex: String?, storedSaltHex: String?): Boolean {
        if (storedHashHex.isNullOrBlank() || storedSaltHex.isNullOrBlank()) return false
        if (!isValidPinFormat(pin)) return false
        val salt = storedSaltHex.fromHexOrNull() ?: return false
        val expected = storedHashHex.fromHexOrNull() ?: return false
        val actual = derive(pin, salt)
        return MessageDigest.isEqual(actual, expected)
    }

    fun cooldownSecondsForFailures(failures: Int): Int = when {
        failures < MAX_ATTEMPTS_BEFORE_COOLDOWN -> 0
        failures == MAX_ATTEMPTS_BEFORE_COOLDOWN -> 15
        failures == MAX_ATTEMPTS_BEFORE_COOLDOWN + 1 -> 30
        else -> 60
    }

    private fun derive(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
        return try {
            SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun ByteArray.toHex(): String = buildString(size * 2) {
        for (b in this@toHex) {
            val v = b.toInt() and 0xFF
            append(HEX[v ushr 4])
            append(HEX[v and 0x0F])
        }
    }

    private fun String.fromHexOrNull(): ByteArray? {
        if (length % 2 != 0) return null
        val out = ByteArray(length / 2)
        for (i in out.indices) {
            val hi = HEX.indexOf(this[i * 2].lowercaseChar())
            val lo = HEX.indexOf(this[i * 2 + 1].lowercaseChar())
            if (hi < 0 || lo < 0) return null
            out[i] = ((hi shl 4) or lo).toByte()
        }
        return out
    }

    private const val HEX = "0123456789abcdef"
}
