package com.music.leftmusic.data.sources

object SourceTrackKeys {
    fun parse(key: String): Pair<String, String>? {
        val parts = key.split(":", limit = 2)
        return if (parts.size == 2) parts[0] to parts[1] else null
    }
    fun build(sourceId: String, trackId: String): String = "$sourceId:$trackId"
}
