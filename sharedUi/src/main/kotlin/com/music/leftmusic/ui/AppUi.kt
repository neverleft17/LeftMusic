package com.music.leftmusic.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.music.leftmusic.data.canvas.CanvasArtwork
import com.music.leftmusic.data.settings.LibrarySort
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

enum class LyricsProviderState {
    NOT_FETCHED,
    FETCHING,
    FOUND,
    NOT_FOUND,
}

interface AppUiHost {
    val swipeToPlayNext: StateFlow<Boolean>
    val pinnedPlaylists: StateFlow<List<String>>
    val librarySort: StateFlow<LibrarySort>

    @Composable
    fun downloadedIds(): Set<String>

    suspend fun releaseMotion(album: String, artist: String): CanvasArtwork? = null
    suspend fun artistMotion(browseId: String, artistName: String): CanvasArtwork? = null
}

private object NoopAppUiHost : AppUiHost {
    override val swipeToPlayNext: StateFlow<Boolean> = MutableStateFlow(false)
    override val pinnedPlaylists: StateFlow<List<String>> = MutableStateFlow(emptyList())
    override val librarySort: StateFlow<LibrarySort> = MutableStateFlow(LibrarySort.DEFAULT)

    @Composable
    override fun downloadedIds(): Set<String> = emptySet()
}

object AppUi {
    @Volatile
    var host: AppUiHost = NoopAppUiHost
        private set

    fun install(host: AppUiHost) {
        this.host = host
    }
}

@Composable
fun rememberIsForeground(): Boolean {
    val lifecycleOwner = LocalLifecycleOwner.current
    var isForeground by remember(lifecycleOwner) {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, _ ->
            isForeground = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    return isForeground
}
