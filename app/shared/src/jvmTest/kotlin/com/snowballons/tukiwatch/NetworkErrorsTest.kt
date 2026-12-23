package com.snowballons.tukiwatch

import com.snowballons.tukiwatch.net.OFFLINE_MESSAGE
import com.snowballons.tukiwatch.net.OFFLINE_TITLE
import com.snowballons.tukiwatch.net.NETWORK_ERROR_CLASS
import com.snowballons.tukiwatch.net.isNetworkError
import com.snowballons.tukiwatch.net.isOfflineError
import com.snowballons.tukiwatch.net.networkErrorDetails
import com.snowballons.tukiwatch.net.userMessage
import com.snowballons.tukiwatch.net.userTitle
import java.io.IOException
import java.net.ConnectException
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.CancellationException
import javax.net.ssl.SSLHandshakeException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NetworkErrorsTest {
    @Test
    fun ioExceptionsClassifyAsOffline() {
        assertTrue(isNetworkError(SocketTimeoutException()))
        assertTrue(isNetworkError(UnknownHostException("no dns")))
        assertTrue(isNetworkError(ConnectException("refused")))
        assertTrue(isNetworkError(SocketException("unreachable")))
        // Local I/O and TLS certificate errors are not "no internet".
        assertFalse(isNetworkError(IOException("closed")))
        assertFalse(isNetworkError(SSLHandshakeException("tls")))
    }

    @Test
    fun parityHintsMatchPythonClassifier() {
        assertTrue(isNetworkError(RuntimeException("Read Timeout")))
        assertTrue(isNetworkError(RuntimeException("connection error while reading")))
        assertTrue(isNetworkError(RuntimeException("EOF occurred in violation of protocol")))
    }

    @Test
    fun errorDetailsPickFriendlyOfflineCopy() {
        val details = networkErrorDetails()
        assertTrue(details.isOfflineError())
        assertEquals(NETWORK_ERROR_CLASS, details.errorClass)
        assertEquals(OFFLINE_TITLE, details.userTitle())
        assertEquals(OFFLINE_MESSAGE, details.userMessage())

        val deviceOffline = ErrorDetails(type = "no_plugin", error = "No plugin")
        assertFalse(deviceOffline.isOfflineError())
        assertTrue(deviceOffline.isOfflineError(deviceOffline = true))
        assertEquals(OFFLINE_MESSAGE, deviceOffline.userMessage(deviceOffline = true))
    }

    @Test
    fun pluginErrorUsesEngineMessageForRows() {
        val details = ErrorDetails(
            type = "plugin_error",
            error = "Failed to extract stream",
            message = "stream went offline",
            errorClass = "plugin_error",
        )
        assertEquals("Failed to extract stream", details.userTitle())
        assertEquals("stream went offline", details.userMessage())
    }

    @Test
    fun wrappedCausesAreWalked() {
        // The Chaquopy bridge and Streamlink wrap the real socket failure.
        assertTrue(isNetworkError(RuntimeException("resolve failed", IOException("Network Error"))))
        assertTrue(
            isNetworkError(IllegalStateException("outer", RuntimeException("mid", SocketTimeoutException()))),
        )
    }

    @Test
    fun messageHintsFromThePortedListMatch() {
        assertTrue(isNetworkError(RuntimeException("request failed: Failed to fetch")))
        assertTrue(isNetworkError(RuntimeException("LOAD FAILED")))
    }

    @Test
    fun pythonTransportErrorsMatch() {
        // A PyException from the Chaquopy bridge carries only Python text; the
        // axios-era hints alone would miss every real DNS/connection failure.
        assertTrue(
            isNetworkError(
                RuntimeException(
                    "Max retries exceeded with url: /live.m3u8 " +
                        "(Caused by NameResolutionError(\"Failed to resolve 'example.invalid'\"))",
                ),
            ),
        )
        assertTrue(isNetworkError(RuntimeException("HTTPSConnectionPool: connection refused")))
        assertTrue(isNetworkError(RuntimeException("Read timed out. (read timeout=30)")))
    }

    @Test
    fun pluginAndAppErrorsAreNotOffline() {
        assertFalse(isNetworkError(IllegalStateException("No plugin matches this URL")))
        assertFalse(isNetworkError(RuntimeException("403 client error: forbidden")))
        assertFalse(isNetworkError(null))
    }

    @Test
    fun cancellationIsNotOffline() {
        assertFalse(isNetworkError(CancellationException("scope gone")))
    }

    @Test
    fun causeLoopsTerminate() {
        val a = RuntimeException("a")
        val b = RuntimeException("b", a)
        // Defensive: a self-referencing chain must not hang the classifier.
        try {
            a.initCause(b)
        } catch (_: IllegalStateException) {
            // JDK forbids re-causing an already-caused throwable; nothing to prove.
        }
        assertFalse(isNetworkError(a))
    }
}
