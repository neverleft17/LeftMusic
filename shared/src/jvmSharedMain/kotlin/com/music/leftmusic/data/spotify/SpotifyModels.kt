package com.music.leftmusic.data.spotify

object SpotifyLibrary {
    suspend fun accessToken(): String? = null
}

data class SpotifyPlaylist(
    val id: String = "",
    val name: String = "",
    val owner: String = "",
    val imageUrl: String? = null
)

const val SPOTIFY_PAGE_PREFIX = "spotify:"
