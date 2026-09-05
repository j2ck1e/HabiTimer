package ru.jcdesign.security

import android.util.Base64
import jakarta.inject.Inject
import java.security.MessageDigest
import java.security.SecureRandom

class PinRepository @Inject constructor(
    private val storage: EncryptedStorage
) {
    fun isPinSet(): Boolean = storage.contains(KEY_PIN_HASH) && storage.contains(KEY_PIN_SALT)

    fun savePin(pin: String) {
        val salt = ByteArray(16).apply {
            SecureRandom().nextBytes(this)
        }
        val hash = hashWithSalt(pin, salt)
        storage.save(KEY_PIN_HASH, Base64.encodeToString(hash, Base64.NO_WRAP))
        storage.save(KEY_PIN_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
    }

    fun verifyPin(pin: String): Boolean {
        val storedHash = storage.get(KEY_PIN_HASH)
        val storedSalt = storage.get(KEY_PIN_SALT)
        if (storedHash == null || storedSalt == null) {
            if (storage.contains(KEY_PIN_HASH) || storage.contains(KEY_PIN_SALT)) {
                clearPin()
            }
            return false
        }
        val inputHash = hashWithSalt(pin, Base64.decode(storedSalt, Base64.NO_WRAP))
        return inputHash.contentEquals(Base64.decode(storedHash, Base64.NO_WRAP))
    }

    fun clearPin() {
        storage.remove(KEY_PIN_HASH)
        storage.remove(KEY_PIN_SALT)
    }

    private fun hashWithSalt(pin: String, salt: ByteArray): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(salt)
        return digest.digest(pin.toByteArray())
    }

    companion object {
        private const val KEY_PIN_SALT = "key_pin_salt"
        private const val KEY_PIN_HASH = "key_pin_hash"
    }

}