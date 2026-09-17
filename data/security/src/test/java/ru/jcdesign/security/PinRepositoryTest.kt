package ru.jcdesign.security

import java.security.MessageDigest
import java.util.Base64
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PinRepositoryTest {
    private val storage = FakePinStorage()
    private val repository = PinRepository(storage)

    @Test
    fun saveAndVerifyUsesVersionedPbkdf2Record() {
        repository.savePin("1234")

        assertTrue(repository.isPinSet())
        assertTrue(repository.verifyPin("1234"))
        assertFalse(repository.verifyPin("4321"))
        assertTrue(storage.values["key_pin_hash_version"] == "2")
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
        assertTrue(storage.values["key_pin_hash_version"] == "2")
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
