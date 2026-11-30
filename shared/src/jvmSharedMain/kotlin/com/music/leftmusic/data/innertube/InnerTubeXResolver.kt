package com.music.leftmusic.data.innertube

data class InnerTubeXStream(
    val profileId: String = "",
    val url: String = "",
    val kbps: Int = 128,
    val mimeType: String = "audio/mp4",
    val loudnessDb: Double? = null
)

object InnerTubeXResolver {
    val about: String = ""
    fun onSessionChanged() {}
    fun onRefused(url: String): String? = null

    fun headersFor(url: String): Map<String, String>? = null
    fun extract(
        videoId: String,
        maxKbps: Int,
        skip: Set<String>,
        requireM4a: Boolean,
        uploaded: Boolean,
        premium: Boolean
    ): InnerTubeXStream? = null
}
