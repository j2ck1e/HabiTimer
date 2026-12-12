package ru.jcdesign.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.core.content.edit
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

interface PinStorage {
    fun save(key: String, value: String)
    fun get(key: String): String?
    fun remove(key: String)
    fun contains(key: String): Boolean
}

class EncryptedStorage(
    context: Context,
) : PinStorage {

    private val prefs = context.getSharedPreferences(PIN_PREFS, Context.MODE_PRIVATE)
    private val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
    private val alias = PIN_KEY

    init {
        if (!keyStore.containsAlias(alias)) {
            val keyGen =
                KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEY_STORE)
            keyGen.init(
                KeyGenParameterSpec.Builder(
                    alias,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
                ).apply {
                    setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    setKeySize(KEY_SIZE)
                }.build(),
            )
            keyGen.generateKey()
        }
    }

    private fun getKey(): SecretKey =
        (keyStore.getEntry(alias, null) as KeyStore.SecretKeyEntry).secretKey

    fun encrypt(value: String): String {
        val cipher = Cipher.getInstance(CIPHER_TRANSFORM)
        cipher.init(Cipher.ENCRYPT_MODE, getKey())
        val iv = cipher.iv
        val encrypted = cipher.doFinal(value.toByteArray())
        return Base64.encodeToString(iv + encrypted, Base64.NO_WRAP)
    }

    fun decrypt(encrypted: String): String? {
        return try {
            val data = Base64.decode(encrypted, Base64.NO_WRAP)
            if (data.size <= GCM_IV_LENGTH) return null
            val iv = data.copyOfRange(0, GCM_IV_LENGTH)
            val cipherText = data.copyOfRange(GCM_IV_LENGTH, data.size)
            val cipher = Cipher.getInstance(CIPHER_TRANSFORM)
            cipher.init(Cipher.DECRYPT_MODE, getKey(), GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
            String(cipher.doFinal(cipherText))
        } catch (_: GeneralSecurityException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    override fun save(key: String, value: String) = prefs.edit { putString(key, encrypt(value)) }
    override fun get(key: String): String? = prefs.getString(key, null)?.let { decrypt(it) }
    override fun remove(key: String) = prefs.edit { remove(key) }
    override fun contains(key: String): Boolean = prefs.contains(key)

    companion object {
        private const val PIN_PREFS = "pin_prefs"
        private const val PIN_KEY = "pin_key"
        private const val ANDROID_KEY_STORE = "AndroidKeyStore"
        private const val CIPHER_TRANSFORM = "AES/GCM/NoPadding"
        private const val KEY_SIZE = 256
        private const val GCM_IV_LENGTH = 12
        private const val GCM_TAG_LENGTH_BITS = 128
    }
}
