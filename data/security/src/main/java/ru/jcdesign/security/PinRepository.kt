package ru.jcdesign.security

import jakarta.inject.Inject
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class PinRepository @Inject constructor(
    private val storage: PinStorage
) {
    fun isPinSet(): Boolean = readRecord() != null

    fun savePin(pin: String) {
        val salt = ByteArray(16).apply {
            SecureRandom().nextBytes(this)
        }
        val hash = pbkdf2(pin, salt)
        storage.save(KEY_PIN_HASH, Base64.getEncoder().withoutPadding().encodeToString(hash))
        storage.save(KEY_PIN_SALT, Base64.getEncoder().withoutPadding().encodeToString(salt))
        storage.save(KEY_PIN_VERSION, CURRENT_VERSION.toString())
    }

    fun verifyPin(pin: String): Boolean {
        val record = readRecord() ?: run {
            if (storage.contains(KEY_PIN_HASH) || storage.contains(KEY_PIN_SALT)) clearPin()
            return false
        }
        return when (record.version) {
            LEGACY_VERSION -> {
                val valid = MessageDigest.isEqual(sha256(pin, record.salt), record.hash)
                if (valid) savePin(pin)
                valid
            }
            CURRENT_VERSION -> MessageDigest.isEqual(pbkdf2(pin, record.salt), record.hash)
            else -> false
        }
    }

    fun clearPin() {
        storage.remove(KEY_PIN_HASH)
        storage.remove(KEY_PIN_SALT)
        storage.remove(KEY_PIN_VERSION)
    }

    private fun sha256(pin: String, salt: ByteArray): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(salt)
        return digest.digest(pin.toByteArray())
    }

    private fun pbkdf2(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, PBKDF2_ITERATIONS, HASH_BITS)
        return SecretKeyFactory.getInstance(PBKDF2_ALGORITHM).generateSecret(spec).encoded
    }

    private fun readRecord(): PinRecord? = try {
        val hashText = storage.get(KEY_PIN_HASH) ?: return null
        val saltText = storage.get(KEY_PIN_SALT) ?: return null
        val hash = Base64.getDecoder().decode(hashText)
        val salt = Base64.getDecoder().decode(saltText)
        val version = storage.get(KEY_PIN_VERSION)?.toIntOrNull() ?: LEGACY_VERSION
        val validSalt = salt.size == SALT_SIZE
        val validHash = when (version) {
            LEGACY_VERSION -> hash.size == SHA256_BYTES
            CURRENT_VERSION -> hash.size == PBKDF2_BYTES
            else -> false
        }
        if (!validSalt || !validHash) null else PinRecord(version, hash, salt)
    } catch (_: IllegalArgumentException) {
        null
    }

    private data class PinRecord(val version: Int, val hash: ByteArray, val salt: ByteArray)

    companion object {
        private const val KEY_PIN_SALT = "key_pin_salt"
        private const val KEY_PIN_VERSION = "key_pin_hash_version"
        private const val KEY_PIN_HASH = "key_pin_hash"
        private const val LEGACY_VERSION = 1
        private const val CURRENT_VERSION = 2
        private const val SALT_SIZE = 16
        private const val SHA256_BYTES = 32
        private const val HASH_BITS = 256
        private const val PBKDF2_BYTES = HASH_BITS / 8
        private const val PBKDF2_ITERATIONS = 120_000
        private const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"
    }

}
