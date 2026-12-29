package com.snowballons.tukiwatch.prefs

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Encrypts the Helix access token with an AES-256-GCM key held in the Android
 * Keystore. The key never leaves the Keystore; the preference store only sees
 * the IV + ciphertext blob, base64-encoded and tagged with [PREFIX].
 *
 * Values written before this cipher existed have no prefix and are treated as
 * legacy plain text on read, so an update never loses a saved token.
 */
class AndroidTokenCipher : TokenCipher {

    @Volatile
    private var cachedStored: String? = null

    @Volatile
    private var cachedPlain: String? = null

    override fun encrypt(plain: String): String {
        if (plain.isEmpty()) return plain
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val iv = cipher.iv
        val ciphertext = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
        val combined = ByteArray(iv.size + ciphertext.size)
        iv.copyInto(combined)
        ciphertext.copyInto(combined, iv.size)
        return PREFIX + Base64.getEncoder().encodeToString(combined)
    }

    override fun decrypt(stored: String): String? {
        // No tag: written by an older build in plain text.
        if (!stored.startsWith(PREFIX)) return stored
        if (stored == cachedStored) return cachedPlain
        return try {
            val combined = Base64.getDecoder().decode(stored.removePrefix(PREFIX))
            require(combined.size > IV_BYTES) { "ciphertext too short" }
            val iv = combined.copyOfRange(0, IV_BYTES)
            val ciphertext = combined.copyOfRange(IV_BYTES, combined.size)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
            val plain = String(cipher.doFinal(ciphertext), Charsets.UTF_8)
            cachedStored = stored
            cachedPlain = plain
            plain
        } catch (_: Exception) {
            // Key missing or invalidated (for example a restore onto a new
            // device). The token is unreadable; the user must enter it again.
            null
        }
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (keyStore.getEntry(ALIAS, null) as? KeyStore.SecretKeyEntry)?.secretKey?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generator.generateKey()
    }

    private companion object {
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val ALIAS = "tukiwatch_helix_token"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val IV_BYTES = 12
        const val PREFIX = "enc:v1:"
    }
}
