package com.snowballons.tukiwatch.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SplashTimingTest {

    @Test
    fun entranceIsScaledToTheDesignTimeline() {
        val duration = DefaultSplashDurationMs
        val entranceMs = duration - ExitDurationMs
        assertEquals(0f, splashDesignTime(0L, duration))
        assertEquals(1150f, splashDesignTime(entranceMs / 2, duration), 0.01f)
        assertEquals(2300f, splashDesignTime(entranceMs, duration), 0.01f)
        // Design time holds while the exit plays.
        assertEquals(2300f, splashDesignTime(duration, duration), 0.01f)
    }

    @Test
    fun exitStartsAfterTheEntranceAndEndsAtTheDuration() {
        val duration = DefaultSplashDurationMs
        val entranceMs = duration - ExitDurationMs
        assertEquals(0f, splashExitProgress(0L, duration))
        assertEquals(0f, splashExitProgress(entranceMs, duration))
        assertEquals(1f, splashExitProgress(duration, duration))
        val mid = splashExitProgress(entranceMs + ExitDurationMs / 2, duration)
        assertTrue(mid > 0f && mid < 1f)
    }

    @Test
    fun defaultSplashIsShorterThanTheOldThreeSeconds() {
        assertEquals(1800L, DefaultSplashDurationMs)
        assertTrue(ExitDurationMs < DefaultSplashDurationMs)
    }
}
