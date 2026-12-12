package ru.jcdesign.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.security.MessageDigest
import java.util.Base64

class PinRepositoryTest {
    private val storage = FakePinStorage()
    private var nowMillis = 100_000L
    private val repository = PinRepository(storage) { nowMillis }

    @Test
    fun saveAndVerifyUsesVersionedPbkdf2Record() {
        repository.savePin("1234")

        assertTrue(repository.isPinSet())
        assertTrue(repository.verifyPin("1234"))
        assertFalse(repository.verifyPin("4321"))
        assertEquals("2", storage.values["key_pin_hash_version"])
    }

    @Test
    fun legacySha256PinIsMigratedAfterSuccessfulVerification() {
        val salt = ByteArray(16) { it.toByte() }
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(salt)
        val hash = digest.digest("1234".toByteArray())
        val encoder = Base64.getEncoder().withoutPadding()
        storage.values["key_pin_hash"] = encoder.encodeToString(hash)
        storage.values["key_pin_salt"] = encoder.encodeToString(salt)

        assertTrue(repository.verifyPin("1234"))
        assertEquals("2", storage.values["key_pin_hash_version"])
        assertTrue(repository.verifyPin("1234"))
    }

    @Test
    fun malformedRecordIsTreatedAsMissingPin() {
        storage.values["key_pin_hash"] = "not-base64"
        storage.values["key_pin_salt"] = "also-not-base64"

        assertFalse(repository.isPinSet())
        assertFalse(repository.verifyPin("1234"))
        assertTrue(storage.values.isEmpty())
    }

    @Test
    fun lockoutPersistsAcrossInstancesAndExpires() {
        assertEquals(0, repository.recordFailedAttempt(maxAttempts = 3, lockoutSeconds = 30))
        assertEquals(0, repository.recordFailedAttempt(maxAttempts = 3, lockoutSeconds = 30))
        assertEquals(30, repository.recordFailedAttempt(maxAttempts = 3, lockoutSeconds = 30))

        val recreatedRepository = PinRepository(storage) { nowMillis }
        nowMillis += 10_000L
        assertEquals(20, recreatedRepository.getRemainingLockoutSeconds(maxLockoutSeconds = 30))

        // Backward clock jump cannot extend lockout past maxLockoutSeconds
        nowMillis -= 60_000L
        assertEquals(30, recreatedRepository.getRemainingLockoutSeconds(maxLockoutSeconds = 30))

        nowMillis = 130_001L
        assertEquals(0, recreatedRepository.getRemainingLockoutSeconds(maxLockoutSeconds = 30))
    }

    @Test
    fun successfulVerificationClearsFailedAttemptsAndLockout() {
        repository.savePin("1234")
        repository.recordFailedAttempt(maxAttempts = 3, lockoutSeconds = 30)
        repository.recordFailedAttempt(maxAttempts = 3, lockoutSeconds = 30)

        assertTrue(repository.verifyPin("1234"))
        assertEquals(0, repository.recordFailedAttempt(maxAttempts = 3, lockoutSeconds = 30))
    }

    private class FakePinStorage : PinStorage {
        val values = mutableMapOf<String, String>()

        override fun save(key: String, value: String) {
            values[key] = value
        }

        override fun get(key: String): String? = values[key]

        override fun remove(key: String) {
            values.remove(key)
        }

        override fun contains(key: String): Boolean = key in values
    }
}
