package com.music.leftmusic.data

object LikeState {
    private val likedIds = mutableSetOf<String>()
    fun seedLiked(ids: Set<String>) {
        likedIds.clear()
        likedIds.addAll(ids)
    }
    fun isLiked(id: String): Boolean = likedIds.contains(id)
    fun like(id: String) { likedIds.add(id) }
    fun unlike(id: String) { likedIds.remove(id) }
}
