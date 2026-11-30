package com.music.leftmusic.ui.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SpeakerGroup
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.music.leftmusic.data.canvas.CanvasArtwork
import com.music.leftmusic.data.lyrics.LyricLine
import com.music.leftmusic.data.lyrics.LyricsSource
import com.music.leftmusic.data.model.LikeStatus
import com.music.leftmusic.data.model.PlaybackSourceType
import com.music.leftmusic.data.model.QueueEntryIdentity
import com.music.leftmusic.data.model.Song
import com.music.leftmusic.playback.PlaybackPosition
import com.music.leftmusic.ui.LyricsProviderState
import com.music.leftmusic.ui.components.ExplicitSongTitle
import com.music.leftmusic.ui.components.RowMoreButton
import com.music.leftmusic.ui.components.SearchPlayingBars
import com.music.leftmusic.ui.components.thumbnailBorder
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay

private enum class NowPlayingPane {
    ARTWORK,
    LYRICS,
    QUEUE,
}

@Composable
fun NowPlayingScreen(
    song: Song,
    playedBy: String?,
    accountName: String?,
    windowWidth: Dp,
    windowHeight: Dp,
    menuOpen: () -> Boolean,
    onLiveCanvasChanged: (Boolean) -> Unit,
    isPlaying: Boolean,
    isLoading: Boolean,
    position: PlaybackPosition,
    durationMs: Long,
    audioVersionSwitching: Boolean,
    qualityUpgraded: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    previousRestarts: () -> Boolean,
    currentPlaybackSong: () -> Song?,
    onBlockedControl: () -> Unit,
    onSeekFraction: (Float) -> Unit,
    onSeek: (Long) -> Unit,
    queue: List<Song>,
    queueIndex: Int,
    hasPrevious: Boolean,
    hasNext: Boolean,
    repeatMode: Int,
    shuffleEnabled: Boolean,
    autoplayEnabled: Boolean,
    signedIn: Boolean,
    likeStatus: LikeStatus?,
    onToggleLike: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleAutoplay: () -> Unit,
    onJumpTo: (Int) -> Unit,
    onRemoveFromQueue: (Int) -> Unit,
    onQueueSwipeToQueue: suspend (Int, Song) -> Boolean,
    onQueueBulkAction: suspend (List<Song>, QueueBulkAction) -> Boolean,
    onQueueRemoveEntries: suspend (List<QueueEntryIdentity>) -> Unit,
    onQueueAddAllToPlaylist: (List<Song>) -> Unit,
    queueUndoNotice: @Composable (HazeState) -> Unit,
    onMoveInQueue: (Int, Int) -> Unit,
    onQueueDragActiveChange: (Boolean) -> Unit,
    onQueueSongMenu: (Int, Song) -> Unit,
    onOpenMenu: () -> Unit,
    onOpenAlbum: (String) -> Unit,
    onOpenArtist: (String?, String) -> Unit,
    onOpenPlaybackSource: () -> Unit,
    lyrics: List<LyricLine>?,
    lyricsSource: LyricsSource?,
    lyricsProviderStates: Map<LyricsSource, LyricsProviderState>,
    onSelectLyricsProvider: (LyricsSource) -> Unit,
    lyricsUnavailable: Boolean,
    lyricsOffsetOpen: Boolean,
    onDismissLyricsOffset: () -> Unit,
    onListenTogether: () -> Unit,
    onClearQueue: () -> Unit,
) {
    val host = PlayerPlatform.host
    val hazeState = remember { HazeState() }

    val partyState by host.party.collectAsState()
    val outputFormat by host.outputFormat.collectAsState()
    val castState by host.castState.collectAsState()
    val lyricsOffsetMs by host.settings.lyricsOffsetMs.collectAsState()
    val animatedCanvas by host.settings.animatedCanvas.collectAsState()
    val playerFrost = host.rememberPlayerFrost()

    var activePane by remember { mutableStateOf(NowPlayingPane.ARTWORK) }
    var showCastDialog by remember { mutableStateOf(false) }
    var showPipelineDialog by remember { mutableStateOf(false) }
    var showOutputDrawer by remember { mutableStateOf(false) }

    val openOutputPicker = host.rememberOutputPicker { showOutputDrawer = true }
    val audioOutputs = host.rememberAudioOutputs()

    val artworkUrl = host.rememberRemoteArtworkUrl(song) ?: song.thumbnailUrl
    val meshPalette = rememberArtworkColors(artworkUrl)

    var canvasArtwork by remember(song.videoId) { mutableStateOf(host.cachedCanvas(song)) }
    LaunchedEffect(song.videoId, animatedCanvas) {
        if (animatedCanvas && canvasArtwork == null) {
            canvasArtwork = runCatching { host.canvasFor(song) }.getOrNull()
        }
    }

    val showLiveCanvas = animatedCanvas && canvasArtwork != null && activePane == NowPlayingPane.ARTWORK
    LaunchedEffect(showLiveCanvas) {
        onLiveCanvasChanged(showLiveCanvas)
    }

    var livePositionMs by remember(song.videoId) { mutableLongStateOf(position.positionMs) }
    var scrubbing by remember { mutableStateOf(false) }
    var scrubFraction by remember { mutableStateOf(0f) }

    LaunchedEffect(song.videoId, isPlaying, position.seeks) {
        while (true) {
            if (!scrubbing) {
                livePositionMs = position.positionMs
            }
            delay(if (isPlaying) 120L else 350L)
        }
    }

    val safeDuration = durationMs.coerceAtLeast(1L)
    val progressFraction = if (scrubbing) {
        scrubFraction
    } else {
        (livePositionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
    }

    val playPauseMotion = rememberPlayerPlayPauseMotion(isPlaying)
    val prevMotion = rememberPlayerSkipMotion(backward = true)
    val nextMotion = rememberPlayerSkipMotion(backward = false)

    CompositionLocalProvider(LocalPlayerFrost provides playerFrost) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0E0E13)),
        ) {
            MeshGradientBackground(
                palette = meshPalette,
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(hazeState),
                animated = isPlaying && !menuOpen(),
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.28f)),
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Drag handle
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp, bottom = 10.dp)
                        .width(38.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.35f)),
                )

                // Top header bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                if (song.playbackSourceType == PlaybackSourceType.QUEUE) {
                                    activePane = NowPlayingPane.QUEUE
                                } else {
                                    onOpenPlaybackSource()
                                }
                            }
                            .padding(vertical = 4.dp),
                    ) {
                        Text(
                            text = (song.playbackSource ?: song.albumName ?: "Now Playing").uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!playedBy.isNullOrBlank()) {
                            Text(
                                text = "Played by $playedBy",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.58f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    if (partyState.inParty) {
                        IconButton(onClick = onListenTogether) {
                            Icon(
                                imageVector = Icons.Rounded.Group,
                                contentDescription = "Listen Together",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }

                    IconButton(onClick = onOpenMenu) {
                        Icon(
                            imageVector = Icons.Rounded.MoreHoriz,
                            contentDescription = "More options",
                            tint = Color.White,
                        )
                    }
                }

                // Main center area: Artwork / Lyrics / Queue
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    AnimatedContent(
                        targetState = activePane,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "player_pane",
                    ) { pane ->
                        when (pane) {
                            NowPlayingPane.ARTWORK -> {
                                val maxArt = minOf(windowWidth - 48.dp, windowHeight * 0.42f)
                                    .coerceAtLeast(180.dp)
                                Box(
                                    modifier = Modifier
                                        .widthIn(max = maxArt)
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .thumbnailBorder(RoundedCornerShape(16.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (!artworkUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = artworkUrl,
                                            contentDescription = song.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.MusicNote,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.5f),
                                            modifier = Modifier.size(64.dp),
                                        )
                                    }

                                    val activeCanvas = canvasArtwork
                                    if (animatedCanvas && activeCanvas != null) {
                                        CanvasArtworkPlayer(
                                            canvas = activeCanvas,
                                            isPlaying = isPlaying && !menuOpen(),
                                            nowPlaying = true,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    }

                                    if (audioVersionSwitching || isLoading) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color.Black.copy(alpha = 0.35f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            CircularProgressIndicator(
                                                color = Color.White,
                                                strokeWidth = 2.5.dp,
                                                modifier = Modifier.size(32.dp),
                                            )
                                        }
                                    }
                                }
                            }

                            NowPlayingPane.LYRICS -> {
                                LyricsPane(
                                    lyrics = lyrics,
                                    lyricsSource = lyricsSource,
                                    lyricsProviderStates = lyricsProviderStates,
                                    lyricsUnavailable = lyricsUnavailable,
                                    positionMs = livePositionMs + lyricsOffsetMs,
                                    onSeek = onSeek,
                                    onSelectProvider = onSelectLyricsProvider,
                                )
                            }

                            NowPlayingPane.QUEUE -> {
                                QueuePane(
                                    queue = queue,
                                    queueIndex = queueIndex,
                                    isPlaying = isPlaying,
                                    autoplayEnabled = autoplayEnabled,
                                    onToggleAutoplay = onToggleAutoplay,
                                    onJumpTo = onJumpTo,
                                    onQueueSongMenu = onQueueSongMenu,
                                    onClearQueue = onClearQueue,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Title, Artist & Like row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        ExplicitSongTitle(
                            song = song,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = song.artist,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.clickable {
                                val firstArtist = song.artists.firstOrNull()
                                onOpenArtist(
                                    firstArtist?.browseId ?: song.artistId,
                                    firstArtist?.name ?: song.artist,
                                )
                            },
                        )
                        val albumName = song.albumName
                        val albumId = song.albumId
                        if (!albumName.isNullOrBlank() && !albumId.isNullOrBlank()) {
                            Text(
                                text = albumName,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.56f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.clickable { onOpenAlbum(albumId) },
                            )
                        }
                    }

                    if (signedIn) {
                        val liked = likeStatus == LikeStatus.LIKE
                        IconButton(onClick = onToggleLike) {
                            Icon(
                                imageVector = if (liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = if (liked) "Unlike" else "Like",
                                tint = if (liked) Color(0xFFFF4D6D) else Color.White,
                            )
                        }
                    }
                }

                // Output quality badge (if present)
                if (outputFormat.summary.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .align(Alignment.Start)
                            .clickable { showPipelineDialog = true },
                    ) {
                        Text(
                            text = outputFormat.summary,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Scrubber + timestamps
                ThinSlider(
                    value = progressFraction,
                    onValueChange = {
                        scrubbing = true
                        scrubFraction = it
                    },
                    onValueChangeFinished = {
                        scrubbing = false
                        onSeekFraction(scrubFraction)
                    },
                    activeColor = Color.White,
                    inactiveColor = Color.White.copy(alpha = 0.28f),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    val shownPos = if (scrubbing) (scrubFraction * safeDuration).toLong() else livePositionMs
                    Text(
                        text = formatTimeMs(shownPos),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.7f),
                    )
                    Text(
                        text = formatTimeMs(durationMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.7f),
                    )
                }

                Spacer(Modifier.height(8.dp))

                // Transport controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onToggleShuffle) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = "Shuffle",
                            tint = if (shuffleEnabled) Color.White else Color.White.copy(alpha = 0.45f),
                        )
                    }

                    IconButton(
                        onClick = {
                            if (hasPrevious || previousRestarts()) {
                                prevMotion.onTap()
                                onPrevious()
                            } else {
                                onBlockedControl()
                            }
                        },
                        modifier = Modifier.size(52.dp),
                    ) {
                        PlayerSkipGlyph(
                            motion = prevMotion,
                            contentDescription = "Previous",
                            tint = Color.White,
                            backward = true,
                            modifier = Modifier.size(32.dp),
                        )
                    }

                    Surface(
                        onClick = {
                            playPauseMotion.onTap()
                            onPlayPause()
                        },
                        shape = CircleShape,
                        color = Color.White,
                        modifier = Modifier.size(64.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            PlayerPlayPauseGlyph(
                                motion = playPauseMotion,
                                play = Icons.Rounded.PlayArrow,
                                pause = Icons.Rounded.Pause,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = Color(0xFF101015),
                                modifier = Modifier.size(34.dp),
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            if (hasNext) {
                                nextMotion.onTap()
                                onNext()
                            } else {
                                onBlockedControl()
                            }
                        },
                        modifier = Modifier.size(52.dp),
                    ) {
                        PlayerSkipGlyph(
                            motion = nextMotion,
                            contentDescription = "Next",
                            tint = if (hasNext) Color.White else Color.White.copy(alpha = 0.45f),
                            backward = false,
                            modifier = Modifier.size(32.dp),
                        )
                    }

                    IconButton(onClick = onCycleRepeat) {
                        val icon = if (repeatMode == 1) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat
                        Icon(
                            imageVector = icon,
                            contentDescription = "Repeat",
                            tint = if (repeatMode != 0) Color.White else Color.White.copy(alpha = 0.45f),
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Bottom action strip: Lyrics / Output / Pipeline / Cast / Queue
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = {
                            activePane = if (activePane == NowPlayingPane.LYRICS) {
                                NowPlayingPane.ARTWORK
                            } else {
                                NowPlayingPane.LYRICS
                            }
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lyrics,
                            contentDescription = "Lyrics",
                            tint = if (activePane == NowPlayingPane.LYRICS) Color.White else Color.White.copy(alpha = 0.6f),
                        )
                    }

                    IconButton(onClick = openOutputPicker) {
                        Icon(
                            imageVector = Icons.Rounded.SpeakerGroup,
                            contentDescription = "Audio output",
                            tint = Color.White.copy(alpha = 0.72f),
                        )
                    }

                    IconButton(onClick = { showPipelineDialog = true }) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = "Audio settings",
                            tint = Color.White.copy(alpha = 0.72f),
                        )
                    }

                    if (castState.supported) {
                        IconButton(onClick = { showCastDialog = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Cast,
                                contentDescription = "Cast",
                                tint = if (castState.connectedName != null) Color.White else Color.White.copy(alpha = 0.6f),
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            activePane = if (activePane == NowPlayingPane.QUEUE) {
                                NowPlayingPane.ARTWORK
                            } else {
                                NowPlayingPane.QUEUE
                            }
                        },
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                            contentDescription = "Queue",
                            tint = if (activePane == NowPlayingPane.QUEUE) Color.White else Color.White.copy(alpha = 0.6f),
                        )
                    }
                }
            }

            // Queue undo toast overlay
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp),
            ) {
                queueUndoNotice(hazeState)
            }

            if (showCastDialog) {
                host.CastDialog(hazeState = hazeState, onDismiss = { showCastDialog = false })
            }

            if (showPipelineDialog) {
                host.AudioPipelineDialog(
                    hazeState = hazeState,
                    isPlaying = isPlaying,
                    onDismiss = { showPipelineDialog = false },
                )
            }

            if (showOutputDrawer) {
                PlayerDrawer(
                    hazeState = hazeState,
                    title = "Audio Output",
                    onDismiss = { showOutputDrawer = false },
                ) {
                    if (audioOutputs.isEmpty()) {
                        Text(
                            text = "Default device speaker",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.75f),
                            modifier = Modifier.padding(vertical = 8.dp),
                        )
                    } else {
                        audioOutputs.forEach { device ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (device.isActive) Color.White.copy(alpha = 0.14f) else Color.Transparent)
                                    .clickable {
                                        host.selectAudioOutput(device.id)
                                        showOutputDrawer = false
                                    }
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = device.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White,
                                    fontWeight = if (device.isActive) FontWeight.SemiBold else FontWeight.Normal,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (lyricsOffsetOpen) {
        AlertDialog(
            onDismissRequest = onDismissLyricsOffset,
            title = { Text("Lyrics Timing Offset") },
            text = {
                Column {
                    Text(
                        text = "${if (lyricsOffsetMs >= 0) "+" else ""}$lyricsOffsetMs ms",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(8.dp))
                    Slider(
                        value = lyricsOffsetMs.toFloat(),
                        onValueChange = {
                            val rounded = (it / 50f).toInt() * 50
                            host.settings.setLyricsOffsetMs(rounded)
                        },
                        valueRange = -5000f..5000f,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = onDismissLyricsOffset) {
                    Text("Done")
                }
            },
            dismissButton = {
                TextButton(onClick = { host.settings.setLyricsOffsetMs(0) }) {
                    Text("Reset")
                }
            },
        )
    }
}

@Composable
private fun LyricsPane(
    lyrics: List<LyricLine>?,
    lyricsSource: LyricsSource?,
    lyricsProviderStates: Map<LyricsSource, LyricsProviderState>,
    lyricsUnavailable: Boolean,
    positionMs: Long,
    onSeek: (Long) -> Unit,
    onSelectProvider: (LyricsSource) -> Unit,
) {
    val listState = rememberLazyListState()
    val lines = lyrics.orEmpty().filterNot { it.isGap }
    val activeIndex = remember(lines, positionMs) {
        var idx = -1
        for (i in lines.indices) {
            if (lines[i].timeMs <= positionMs) idx = i else break
        }
        idx
    }

    LaunchedEffect(activeIndex) {
        if (activeIndex >= 0 && activeIndex < lines.size) {
            listState.animateScrollToItem((activeIndex - 2).coerceAtLeast(0))
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        val availableProviders = lyricsProviderStates.keys.ifEmpty {
            listOfNotNull(lyricsSource)
        }
        if (availableProviders.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                availableProviders.take(4).forEach { source ->
                    FilterChip(
                        selected = source == lyricsSource,
                        onClick = { onSelectProvider(source) },
                        label = { Text(source.label, maxLines = 1) },
                    )
                }
            }
        }

        when {
            lyricsUnavailable -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No lyrics available for this track.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.7f),
                    )
                }
            }

            lyrics == null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color.White)
                }
            }

            else -> {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    itemsIndexed(lines, key = { index, line -> "lyric_${line.timeMs}_$index" }) { index, line ->
                        val isActive = index == activeIndex
                        Text(
                            text = line.text,
                            style = if (isActive) {
                                MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                            } else {
                                MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium)
                            },
                            color = if (isActive) Color.White else Color.White.copy(alpha = 0.45f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSeek(line.timeMs) }
                                .padding(vertical = 2.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QueuePane(
    queue: List<Song>,
    queueIndex: Int,
    isPlaying: Boolean,
    autoplayEnabled: Boolean,
    onToggleAutoplay: () -> Unit,
    onJumpTo: (Int) -> Unit,
    onQueueSongMenu: (Int, Song) -> Unit,
    onClearQueue: () -> Unit,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(queueIndex) {
        if (queueIndex in queue.indices) {
            listState.scrollToItem(queueIndex)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Up Next (${queue.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onToggleAutoplay) {
                Icon(
                    imageVector = Icons.Rounded.AllInclusive,
                    contentDescription = "Autoplay",
                    tint = if (autoplayEnabled) Color.White else Color.White.copy(alpha = 0.45f),
                )
            }
            IconButton(onClick = onClearQueue) {
                Icon(
                    imageVector = Icons.Rounded.DeleteSweep,
                    contentDescription = "Clear queue",
                    tint = Color.White.copy(alpha = 0.8f),
                )
            }
        }

        if (queue.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Queue is empty",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.65f),
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
            ) {
                itemsIndexed(queue, key = { index, s -> "q_${s.videoId}_$index" }) { index, item ->
                    val current = index == queueIndex
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (current) Color.White.copy(alpha = 0.14f) else Color.Transparent)
                            .clickable { onJumpTo(index) }
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.White.copy(alpha = 0.08f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (!item.thumbnailUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = item.thumbnailUrl,
                                    contentDescription = item.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            if (current && isPlaying) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.42f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    SearchPlayingBars(color = Color.White)
                                }
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (current) FontWeight.SemiBold else FontWeight.Normal,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = item.artist,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.68f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        RowMoreButton(
                            onClick = { onQueueSongMenu(index, item) },
                            tint = Color.White.copy(alpha = 0.78f),
                        )
                    }
                }
            }
        }
    }
}

private fun formatTimeMs(ms: Long): String {
    val totalSeconds = (ms.coerceAtLeast(0L) / 1000L).toInt()
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        "$hours:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
    } else {
        "$minutes:${seconds.toString().padStart(2, '0')}"
    }
}
