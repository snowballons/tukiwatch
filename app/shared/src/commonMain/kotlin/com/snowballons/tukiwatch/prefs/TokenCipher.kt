package com.snowballons.tukiwatch.prefs

/**
 * At-rest transformation for the user-supplied Helix access token.
 *
 * Only the access token goes through this cipher. The client id is a public
 * app identifier, so it is stored as plain text. The Android host supplies a
 * Keystore-backed cipher; JVM tests and other hosts default to
 * [PlainTokenCipher].
 */
interface TokenCipher {
    /** Returns the value to write to the preference store. */
    fun encrypt(plain: String): String

    /**
     * Returns the plain token for [stored], or `null` when the value cannot be
     * decrypted on this device (for example after a restore that left the
     * Keystore key behind). A plain-text legacy value is returned unchanged.
     */
    fun decrypt(stored: String): String?
}

/** No-op cipher used where no platform key store exists. */
object PlainTokenCipher : TokenCipher {
    override fun encrypt(plain: String): String = plain
    override fun decrypt(stored: String): String = stored
}
