package com.music.leftmusic.data

object MonotonicClock {
    fun nowMs(): Long = System.currentTimeMillis()
    fun markNow(): Long = System.currentTimeMillis()
}
