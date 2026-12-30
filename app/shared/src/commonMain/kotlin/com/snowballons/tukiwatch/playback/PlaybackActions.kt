package com.snowballons.tukiwatch.playback

/** Commands the playback foreground service accepts from notifications. */
enum class PlaybackCommand { START, PAUSE, PLAY, STOP, SUSPEND }

/**
 * Intent action names for the playback service, kept in shared code so the
 * routing from action string to [PlaybackCommand] carries unit tests.
 */
object PlaybackActions {
    const val START = "com.snowballons.tukiwatch.action.START_PLAYBACK"
    const val PAUSE = "com.snowballons.tukiwatch.action.PAUSE_PLAYBACK"
    const val PLAY = "com.snowballons.tukiwatch.action.PLAY_PLAYBACK"
    const val STOP = "com.snowballons.tukiwatch.action.STOP_PLAYBACK"
    const val SUSPEND = "com.snowballons.tukiwatch.action.SUSPEND_PLAYBACK"

    /** Null for an unknown or missing action, matching the service's ignored case. */
    fun commandFor(action: String?): PlaybackCommand? = when (action) {
        START -> PlaybackCommand.START
        PAUSE -> PlaybackCommand.PAUSE
        PLAY -> PlaybackCommand.PLAY
        STOP -> PlaybackCommand.STOP
        SUSPEND -> PlaybackCommand.SUSPEND
        else -> null
    }
}
