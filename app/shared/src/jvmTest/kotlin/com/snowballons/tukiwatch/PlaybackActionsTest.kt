package com.snowballons.tukiwatch

import com.snowballons.tukiwatch.playback.PlaybackActions
import com.snowballons.tukiwatch.playback.PlaybackCommand
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PlaybackActionsTest {
    @Test
    fun eachActionMapsToItsCommand() {
        assertEquals(PlaybackCommand.START, PlaybackActions.commandFor(PlaybackActions.START))
        assertEquals(PlaybackCommand.PAUSE, PlaybackActions.commandFor(PlaybackActions.PAUSE))
        assertEquals(PlaybackCommand.PLAY, PlaybackActions.commandFor(PlaybackActions.PLAY))
        assertEquals(PlaybackCommand.STOP, PlaybackActions.commandFor(PlaybackActions.STOP))
        assertEquals(PlaybackCommand.SUSPEND, PlaybackActions.commandFor(PlaybackActions.SUSPEND))
    }

    @Test
    fun unknownOrMissingActionIsIgnored() {
        assertNull(PlaybackActions.commandFor(null))
        assertNull(PlaybackActions.commandFor("com.example.OTHER"))
    }
}
