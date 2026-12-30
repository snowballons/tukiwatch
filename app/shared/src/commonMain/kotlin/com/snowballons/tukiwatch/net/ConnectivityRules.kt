package com.snowballons.tukiwatch.net

/**
 * Device offline rule shared by the Android connectivity listener: a network
 * counts as offline when it has no internet capability or the OS has not
 * validated it. Unknown capability state is handled by the caller, which
 * stays optimistic (not offline).
 */
fun isOfflineFromNetworkCapabilities(hasInternet: Boolean, hasValidated: Boolean): Boolean =
    !hasInternet || !hasValidated
