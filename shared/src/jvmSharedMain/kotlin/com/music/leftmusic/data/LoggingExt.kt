package com.music.leftmusic.data

fun Any.d(message: String) {
    DebugLog.d(this::class.simpleName ?: "LeftMusic", message)
}

fun Any.w(message: String) {
    DebugLog.w(this::class.simpleName ?: "LeftMusic", message)
}

fun Any.w(message: String, throwable: Throwable) {
    DebugLog.w(this::class.simpleName ?: "LeftMusic", message, throwable)
}

fun Any.e(message: String) {
    DebugLog.e(this::class.simpleName ?: "LeftMusic", message)
}

fun Any.e(message: String, throwable: Throwable) {
    DebugLog.e(this::class.simpleName ?: "LeftMusic", message, throwable)
}
