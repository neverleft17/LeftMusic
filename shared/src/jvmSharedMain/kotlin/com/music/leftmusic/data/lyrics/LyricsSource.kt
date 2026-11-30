package com.music.leftmusic.data.lyrics

enum class LyricsSource(val label: String) {
    MUSIXMATCH("Musixmatch"),
    GENIUS("Genius"),
    YOUTUBE("YouTube"),
    PAXSENIX("PaxSenix"),
    LOCAL("Local");

    companion object {
        val offered: List<LyricsSource> = entries
    }
}

data class LyricsProviderState(
    val available: Boolean = true,
    val label: String = "Source"
)
