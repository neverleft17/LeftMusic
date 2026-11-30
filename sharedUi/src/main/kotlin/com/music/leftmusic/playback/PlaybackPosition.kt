package com.music.leftmusic.playback

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Playhead position container held by [PlayerState]. Updated on controller
 * callbacks and foreground ticks without recreating the outer state snapshot.
 */
@Stable
class PlaybackPosition {
    private var anchorMs by mutableLongStateOf(0L)
    private var anchorNanos by mutableLongStateOf(System.nanoTime())
    private var playing by mutableStateOf(false)

    var seeks by mutableIntStateOf(0)

    val positionMs: Long
        get() {
            val base = anchorMs
            if (!playing) return base
            val elapsedMs = ((System.nanoTime() - anchorNanos) / 1_000_000L).coerceAtLeast(0L)
            return base + elapsedMs
        }

    fun report(ms: Long, isPlaying: Boolean) {
        anchorMs = ms.coerceAtLeast(0L)
        anchorNanos = System.nanoTime()
        playing = isPlaying
    }
}
