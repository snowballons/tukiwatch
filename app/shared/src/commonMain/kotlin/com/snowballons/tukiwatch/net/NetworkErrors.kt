package com.snowballons.tukiwatch.net

import com.snowballons.tukiwatch.ErrorDetails

/**
 * Port of `app/src/lib/networkErrors.ts`: tells "no internet" apart from server
 * or app errors so screens show the offline UI with a retry affordance.
 *
 * The transport changed (axios/RN-fetch → Chaquopy + Streamlink + raw sockets),
 * so the original `err.code` set is expressed as exception-type names and the
 * message hints are kept verbatim. Walks the cause chain because the
 * Kotlin/Python bridge and Streamlink wrap the real IO failure.
 */

const val OFFLINE_MESSAGE = "No internet connection. Check your connection and try again."
const val OFFLINE_TITLE = "No internet connection"

/** `error_details.error_class` value the engine uses for transport failures. */
const val NETWORK_ERROR_CLASS = "network"

private val NETWORK_MESSAGE_HINTS = listOf(
    // axios / React Native (the original networkErrors.ts set)
    "network error",
    "network request failed",
    "failed to fetch",
    "load failed",
    "network connection lost",
    // Python requests / urllib3, as surfaced through Chaquopy and Streamlink
    "name or service not known",
    "name resolution error",
    "failed to resolve",
    "nodename nor servname",
    "temporary failure in name resolution",
    "max retries exceeded",
    "connection refused",
    "connection reset",
    "connection aborted",
    "network is unreachable",
    "no route to host",
    "timed out",
    "timeout",
    "connection error",
    "eof occurred",
    "remote end closed connection",
)

/**
 * Exception simple-names that mean "the network/OS refused us", covering the
 * codes in networkErrors.ts (ECONNABORTED/ETIMEDOUT → SocketTimeoutException,
 * ENOTFOUND/EAI_AGAIN → UnknownHostException, ECONNREFUSED → ConnectException,
 * EHOSTUNREACH/ENETUNREACH/EPIPE → SocketException, ERR_NETWORK → IOException).
 */
private val NETWORK_EXCEPTION_NAMES = setOf(
    "SocketException",
    "SocketTimeoutException",
    "UnknownHostException",
    "ConnectException",
    "NoRouteToHostException",
    "PortUnreachableException",
)

/** Structured offline details shared by the engine, preview, player and liveness. */
fun networkErrorDetails(message: String = OFFLINE_MESSAGE): ErrorDetails = ErrorDetails(
    type = "plugin_error",
    error = OFFLINE_TITLE,
    message = message,
    reason = "The device has no internet connection, or the host could not be reached.",
    alternative = "Check your connection and try again.",
    errorClass = NETWORK_ERROR_CLASS,
)

fun ErrorDetails.isOfflineError(deviceOffline: Boolean = false): Boolean =
    deviceOffline || errorClass == NETWORK_ERROR_CLASS

/** Short heading for error cards. Offline wins over the raw plugin text. */
fun ErrorDetails.userTitle(deviceOffline: Boolean = false): String = when {
    isOfflineError(deviceOffline) -> OFFLINE_TITLE
    !error.isNullOrBlank() -> error
    type == "no_plugin" -> "No plugin available for this URL"
    type == "browser_required" -> "Browser required"
    else -> "Stream error"
}

/** Human message: the single offline sentence, otherwise the engine message. */
fun ErrorDetails.userMessage(deviceOffline: Boolean = false): String = when {
    isOfflineError(deviceOffline) -> OFFLINE_MESSAGE
    !message.isNullOrBlank() -> message
    !reason.isNullOrBlank() -> reason
    else -> "Could not resolve this stream."
}

/** Raw engine fields, kept for the optional Details section. */
fun ErrorDetails.technicalText(): String = listOfNotNull(
    type?.takeIf { it.isNotBlank() }?.let { "type: $it" },
    errorClass?.takeIf { it.isNotBlank() }?.let { "class: $it" },
    error?.takeIf { it.isNotBlank() }?.let { "error: $it" },
    reason?.takeIf { it.isNotBlank() }?.let { "reason: $it" },
    message?.takeIf { it.isNotBlank() }?.let { "message: $it" },
    alternative?.takeIf { it.isNotBlank() }?.let { "hint: $it" },
).joinToString("\n")

fun isNetworkError(error: Throwable?): Boolean {
    var current: Throwable? = error
    val seen = HashSet<Throwable>()
    while (current != null && seen.add(current)) {
        // A coroutine timeout is the AbortError analogue in networkErrors.ts:
        // retryable, and on mobile usually a dropped connection. Checked before
        // the CancellationException guard because it subclasses it.
        if (current::class.simpleName == "TimeoutCancellationException") return true
        if (current is kotlinx.coroutines.CancellationException) return false
        if (current::class.simpleName in NETWORK_EXCEPTION_NAMES) return true
        current.message?.let { msg ->
            val lower = msg.lowercase()
            if (NETWORK_MESSAGE_HINTS.any { lower.contains(it) }) return true
        }
        current = current.cause
    }
    return false
}
