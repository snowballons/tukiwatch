package com.snowballons.tukiwatch

import com.snowballons.tukiwatch.net.isOfflineFromNetworkCapabilities
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ConnectivityRulesTest {
    @Test
    fun validatedInternetNetworkIsOnline() {
        assertFalse(isOfflineFromNetworkCapabilities(hasInternet = true, hasValidated = true))
    }

    @Test
    fun networkWithoutInternetCapabilityIsOffline() {
        assertTrue(isOfflineFromNetworkCapabilities(hasInternet = false, hasValidated = true))
    }

    @Test
    fun networkWithoutValidationIsOffline() {
        // Captive portals and connected-without-internet Wi-Fi land here.
        assertTrue(isOfflineFromNetworkCapabilities(hasInternet = true, hasValidated = false))
    }
}
