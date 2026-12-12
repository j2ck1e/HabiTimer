package ru.jcdesign.security

import jakarta.inject.Inject
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class PinRepository internal constructor(
    private val storage: PinStorage,
    private val nowProvider: () -> Long,
) {
    @Inject
    constructor(storage: PinStorage) : this(
        storage = storage,
        nowProvider = System::currentTimeMillis,
    )

    fun isPinSet(): Boolean = readRecord() != null

    fun savePin(pin: String) {
        val salt = ByteArray(SALT_SIZE).apply {
            SecureRandom().nextBytes(this)
        }
        val hash = pbkdf2(pin, salt)
        storage.save(KEY_PIN_HASH, Base64.getEncoder().withoutPadding().encodeToString(hash))
        storage.save(KEY_PIN_SALT, Base64.getEncoder().withoutPadding().encodeToString(salt))
        storage.save(KEY_PIN_VERSION, CURRENT_VERSION.toString())
        clearLockout()
    }

    fun verifyPin(pin: String): Boolean {
        val record = readRecord() ?: run {
            if (storage.contains(KEY_PIN_HASH) || storage.contains(KEY_PIN_SALT)) clearPin()
            return false
        }
        val valid = when (record.version) {
            LEGACY_VERSION -> {
                val matches = MessageDigest.isEqual(sha256(pin, record.salt), record.hash)
                if (matches) savePin(pin)
                matches
            }
            CURRENT_VERSION -> MessageDigest.isEqual(pbkdf2(pin, record.salt), record.hash)
            else -> false
        }
        if (valid) {
            clearLockout()
        }
        return valid
    }

    fun getRemainingLockoutSeconds(maxLockoutSeconds: Int): Int {
        val lockoutUntil = storage.get(KEY_LOCKOUT_UNTIL)?.toLongOrNull()
        val remainingMillis = if (lockoutUntil != null) lockoutUntil - nowProvider() else 0L
        return if (remainingMillis <= 0L) {
            if (lockoutUntil != null) storage.remove(KEY_LOCKOUT_UNTIL)
            0
        } else {
            val remainingSeconds = ((remainingMillis + MILLIS_PER_SECOND - 1) / MILLIS_PER_SECOND).toInt()
            remainingSeconds.coerceAtMost(maxLockoutSeconds)
        }
    }

    fun recordFailedAttempt(maxAttempts: Int, lockoutSeconds: Int): Int {
        val attempts = (storage.get(KEY_FAILED_ATTEMPTS)?.toIntOrNull() ?: 0) + 1
        return if (attempts >= maxAttempts) {
            storage.remove(KEY_FAILED_ATTEMPTS)
            val lockoutUntil = nowProvider() + lockoutSeconds * MILLIS_PER_SECOND
            storage.save(KEY_LOCKOUT_UNTIL, lockoutUntil.toString())
            lockoutSeconds
        } else {
            storage.save(KEY_FAILED_ATTEMPTS, attempts.toString())
            0
        }
    }

    fun clearLockout() {
        storage.remove(KEY_FAILED_ATTEMPTS)
        storage.remove(KEY_LOCKOUT_UNTIL)
    }

    fun clearPin() {
        storage.remove(KEY_PIN_HASH)
        storage.remove(KEY_PIN_SALT)
        storage.remove(KEY_PIN_VERSION)
        clearLockout()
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
        private const val KEY_FAILED_ATTEMPTS = "key_pin_failed_attempts"
        private const val KEY_LOCKOUT_UNTIL = "key_pin_lockout_until"
        private const val LEGACY_VERSION = 1
        private const val CURRENT_VERSION = 2
        private const val SALT_SIZE = 16
        private const val SHA256_BYTES = 32
        private const val HASH_BITS = 256
        private const val PBKDF2_BYTES = HASH_BITS / 8
        private const val PBKDF2_ITERATIONS = 120_000
        private const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"
        private const val MILLIS_PER_SECOND = 1_000L
    }
}
