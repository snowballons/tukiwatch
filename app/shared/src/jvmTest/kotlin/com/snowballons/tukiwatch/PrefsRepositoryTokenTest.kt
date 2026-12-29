package com.snowballons.tukiwatch

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import com.snowballons.tukiwatch.prefs.PrefsRepository
import com.snowballons.tukiwatch.prefs.TokenCipher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** In-memory DataStore for prefs tests. */
private class FakeDataStore : DataStore<Preferences> {
    private val state = MutableStateFlow(mutablePreferencesOf())
    override val data: Flow<Preferences> = state

    override suspend fun updateData(
        transform: suspend (t: Preferences) -> Preferences,
    ): Preferences {
        val updated = transform(state.value).toMutablePreferences()
        state.value = updated
        return updated
    }

    suspend fun raw(key: String): String? = state.value[stringPreferencesKey(key)]
    suspend fun putRaw(key: String, value: String) {
        state.value[stringPreferencesKey(key)] = value
    }
}

/** Reversible test cipher: "x:" + reversed text. */
private object ReverseCipher : TokenCipher {
    override fun encrypt(plain: String): String = PREFIX + plain.reversed()
    override fun decrypt(stored: String): String? =
        if (stored.startsWith(PREFIX)) stored.removePrefix(PREFIX).reversed() else stored

    const val PREFIX = "x:"
}

/** Cipher that cannot read anything it wrote (as after a key loss). */
private object BrokenCipher : TokenCipher {
    override fun encrypt(plain: String): String = "v1:" + plain.reversed()
    override fun decrypt(stored: String): String? =
        if (stored.startsWith("v1:")) null else stored
}

class PrefsRepositoryTokenTest {

    @Test
    fun tokenIsEncryptedAtRestAndDecryptedOnRead() = runBlocking {
        val store = FakeDataStore()
        val repo = PrefsRepository(store, ReverseCipher)

        repo.setHelixCredentials("client-id", "secret-token")

        // The raw store must not hold the plain token.
        val rawToken = store.raw("helix_access_token")
        assertTrue(rawToken!!.startsWith("x:"))
        assertFalse(rawToken.contains("secret-token"))
        // Client id is a public value and stays readable.
        assertEquals("client-id", store.raw("helix_client_id"))

        val prefs = repo.prefs.first()
        assertEquals("secret-token", prefs.helixAccessToken)
        assertEquals("client-id", prefs.helixClientId)
        assertTrue(prefs.hasHelixCredentials)
    }

    @Test
    fun plaintextLegacyTokenIsReadUnchanged() = runBlocking {
        val store = FakeDataStore()
        store.putRaw("helix_client_id", "client-id")
        store.putRaw("helix_access_token", "legacy-token")
        val repo = PrefsRepository(store, ReverseCipher)

        val prefs = repo.prefs.first()
        assertEquals("legacy-token", prefs.helixAccessToken)
        assertTrue(prefs.hasHelixCredentials)
    }

    @Test
    fun unreadableTokenShowsAsMissingInsteadOfCrashing() = runBlocking {
        val store = FakeDataStore()
        val repo = PrefsRepository(store, BrokenCipher)
        repo.setHelixCredentials("client-id", "secret-token")

        val prefs = repo.prefs.first()
        assertNull(prefs.helixAccessToken)
        assertFalse(prefs.hasHelixCredentials)
    }

    @Test
    fun clearingCredentialsRemovesBothKeys() = runBlocking {
        val store = FakeDataStore()
        val repo = PrefsRepository(store, ReverseCipher)
        repo.setHelixCredentials("client-id", "secret-token")
        repo.setHelixCredentials(null, "  ")

        assertNull(store.raw("helix_client_id"))
        assertNull(store.raw("helix_access_token"))
        assertFalse(repo.prefs.first().hasHelixCredentials)
    }
}
