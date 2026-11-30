package com.music.leftmusic.data

object LocaleTags {
    fun normalizeAppTag(raw: String): String = raw
    fun ytHl(tag: String): String = tag.take(2)
    fun ytGl(tag: String): String = tag.takeLast(2).uppercase().ifEmpty { "US" }
    fun ytSearchGl(tag: String): String? = ytGl(tag)
    fun acceptLanguage(tag: String): String = "$tag,en;q=0.9"
}
