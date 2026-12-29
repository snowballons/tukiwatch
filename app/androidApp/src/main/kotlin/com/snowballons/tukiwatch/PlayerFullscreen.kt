package com.snowballons.tukiwatch

import android.app.Activity
import android.content.pm.ActivityInfo
import android.os.Build
import android.view.WindowManager
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * Window-level fullscreen helpers for the player.
 *
 * Cutout mode is set to SHORT_EDGES (not DEFAULT): this app is edge-to-edge
 * and draws under the transparent status/nav bars, so it must also be allowed
 * to draw under the cutout in portrait. DEFAULT forces the system to reserve
 * the cutout strip at the window level and clips content out of it — which
 * can't be undone by consumeWindowInsets because it's a hard window
 * constraint, not an inset. That left a persistent right-side gap on cutout
 * devices after exiting fullscreen, visible across every screen until the
 * process restarted.
 */

/** Applies immersive mode to the current window. Safe to call repeatedly. */
internal fun applyImmersiveBars(activity: Activity?) {
    activity?.window?.let { win ->
        WindowInsetsControllerCompat(win, win.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}

/** Hides system bars and locks landscape for a true fullscreen experience. */
internal fun enterFullscreen(activity: Activity?) {
    activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
    activity?.window?.let { win ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            win.attributes = win.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
    }
    applyImmersiveBars(activity)
}

/** Restores portrait/unspecified orientation and shows system bars. */
internal fun exitFullscreen(activity: Activity?) {
    activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    activity?.window?.let { win ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            win.attributes = win.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        WindowInsetsControllerCompat(win, win.decorView)
            .show(WindowInsetsCompat.Type.systemBars())
    }
}
