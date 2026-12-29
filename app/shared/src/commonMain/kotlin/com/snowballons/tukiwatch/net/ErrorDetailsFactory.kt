package com.snowballons.tukiwatch.net

import com.snowballons.tukiwatch.ErrorDetails

/**
 * One place that builds the "unexpected" [ErrorDetails] shown when a stream
 * cannot be resolved or played. The technical text stays in `message`, which
 * the UI only shows inside its details card.
 */
object ErrorDetailsFactory {
    fun unexpected(
        message: String?,
        reason: String = "Stream resolution failed",
        error: String = "Could not resolve stream",
        type: String = "unexpected",
        errorClass: String? = "unexpected",
    ): ErrorDetails = ErrorDetails(
        type = type,
        error = error,
        message = message,
        reason = reason,
        alternative = null,
        errorClass = errorClass,
    )

    /** Kotlin/Python bridge failure, i.e. the engine call itself threw. */
    fun bridgeFailure(t: Throwable): ErrorDetails = unexpected(
        message = "${t::class.simpleName}: ${t.message}",
        reason = "Kotlin/Python bridge failure",
        error = "Unexpected error",
        errorClass = if (isNetworkError(t)) NETWORK_ERROR_CLASS else "unexpected",
    )
}
