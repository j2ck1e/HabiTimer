package com.jcdesign.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import jakarta.inject.Inject
import java.security.KeyStore
import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import androidx.core.content.edit

class EncryptedStorage(
    context: Context
) {

    private val prefs = context.getSharedPreferences(PIN_PREFS, Context.MODE_PRIVATE)
    private val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
    private val alias = PIN_KEY

    init {
        if (!keyStore.containsAlias(alias)) {
            val keyGen =
                KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
            keyGen.init(
                KeyGenParameterSpec.Builder(
                    alias,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                ).apply {
                    setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    setKeySize(256)
                }.build()
            )
            keyGen.generateKey()
        }
    }

    private fun getKey(): SecretKey =
        (keyStore.getEntry(alias, null) as KeyStore.SecretKeyEntry).secretKey

    fun encrypt(value: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getKey())
        val iv = cipher.iv
        val encrypted = cipher.doFinal(value.toByteArray())
        return Base64.encodeToString(iv + encrypted, Base64.NO_WRAP)
    }

    fun decrypt(encrypted: String): String {
        val data = Base64.decode(encrypted, Base64.NO_WRAP)
        val iv = data.copyOfRange(0, 12)
        val cipherText = data.copyOfRange(12, data.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, getKey(), GCMParameterSpec(128, iv))
        return String(cipher.doFinal(cipherText))
    }

    fun save(key: String, value: String) = prefs.edit().putString(key, encrypt(value)).apply()
    fun get(key: String): String? = prefs.getString(key, null)?.let { decrypt(it) }
    fun remove(key: String) = prefs.edit { remove(key) }
    fun contains(key: String): Boolean = prefs.contains(key)


    companion object {
        private const val PIN_PREFS = "pin_prefs"
        private const val PIN_KEY = "pin_key"
    }
}