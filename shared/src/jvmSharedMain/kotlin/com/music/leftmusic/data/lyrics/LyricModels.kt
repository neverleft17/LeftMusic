package com.music.leftmusic.data.lyrics

enum class LyricAlignment {
    LEFT, CENTER, RIGHT, Start, End, Center
}

val LyricLine.isWordSynced: Boolean get() = words.isNotEmpty()

data class LyricWord(
    val text: String = "",
    val timeMs: Long = 0L,
    val endMs: Long = 0L,
    val startMs: Long = timeMs,
    val startChar: Int = 0,
    val endChar: Int = text.length,
    val spacingIsExplicit: Boolean = false
)

data class LyricLine(
    val timeMs: Long = 0L,
    val sungUntilMs: Long = timeMs,
    val text: String = "",
    val words: List<LyricWord> = emptyList(),
    val syllables: List<Any> = emptyList(),
    val background: Boolean = false,
    val alignment: LyricAlignment = LyricAlignment.CENTER,
    val isGap: Boolean = false,
    val spacingIsExplicit: Boolean = false
) {
    val durationMs: Long get() = (words.lastOrNull()?.endMs ?: timeMs) - timeMs
}

fun List<LyricLine>.withInstrumentalGaps(): List<LyricLine> = this
fun wordsFromRuns(vararg args: Any?): List<LyricWord> = emptyList()
