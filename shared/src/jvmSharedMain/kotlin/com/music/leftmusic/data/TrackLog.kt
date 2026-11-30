package com.music.leftmusic.data

import kotlin.coroutines.EmptyCoroutineContext

object TrackLog {
    fun log(msg: String) {}
    fun error(msg: String, throwable: Throwable? = null) {}
    fun info(msg: String) {}
    fun d(tag: String, message: String) {}
    fun w(tag: String, message: String) {}
    fun w(tag: String, message: String, throwable: Throwable) {}
    fun e(tag: String, message: String) {}
    fun e(tag: String, message: String, throwable: Throwable) {}
    fun about(videoId: String): EmptyCoroutineContext = EmptyCoroutineContext
}
