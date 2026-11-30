package com.music.leftmusic.ui.spotify

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.SpeakerGroup
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.music.leftmusic.data.lyrics.LyricLine
import com.music.leftmusic.data.lyrics.LyricsSource
import com.music.leftmusic.data.model.LikeStatus
import com.music.leftmusic.data.model.PlaybackSourceType
import com.music.leftmusic.data.model.ROW_ART_PX
import com.music.leftmusic.data.model.Song
import com.music.leftmusic.data.model.artworkAt
import com.music.leftmusic.playback.PlaybackPosition
import com.music.leftmusic.ui.LyricsProviderState
import com.music.leftmusic.ui.haptics.Haptic
import com.music.leftmusic.ui.haptics.rememberHaptics
import com.music.leftmusic.ui.player.CanvasArtworkPlayer
import com.music.leftmusic.ui.player.LocalPlayerFrost
import com.music.leftmusic.ui.player.PlayerDrawer
import com.music.leftmusic.ui.player.PlayerPlatform
import com.music.leftmusic.ui.theme.rememberArtworkPalette
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.delay

private enum class SpotifyPlayerMode {
    MAIN,
    LYRICS_FULL,
    QUEUE,
}

/**
 * Full Spotify Now Playing experience:
 * - Artwork-derived vertical gradient into #121212
 * - Centered "PLAYING FROM ..." header with collapse chevron & MoreVert menu
 * - Large sharp-cornered artwork with swipe-to-skip and live canvas support
 * - Title + Explicit + Artist + Green Check/Add Circle
 * - Crisp white scrubber + 5-button Spotify transport bar (green Shuffle/Repeat dots + 64dp White Play Circle)
 * - Scrollable inline colored Spotify Lyrics Preview card -> expands to Full-Screen Synced Lyrics
 * - Dedicated Spotify Queue view with "Now playing", "Next in queue", and persistent bottom controls
 */
@Composable
fun SpotifyNowPlayingScreen(
    song: Song,
    playedBy: String?,
    windowWidth: Dp,
    windowHeight: Dp,
    menuOpen: () -> Boolean,
    onLiveCanvasChanged: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    isPlaying: Boolean,
    isLoading: Boolean,
    position: PlaybackPosition,
    durationMs: Long,
    audioVersionSwitching: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    previousRestarts: () -> Boolean,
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
    queueUndoNotice: @Composable (HazeState) -> Unit,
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
    val haptics = rememberHaptics()
    val hazeState = remember { HazeState() }

    val partyState by host.party.collectAsState()
    val outputFormat by host.outputFormat.collectAsState()
    val castState by host.castState.collectAsState()
    val lyricsOffsetMs by host.settings.lyricsOffsetMs.collectAsState()
    val animatedCanvas by host.settings.animatedCanvas.collectAsState()
    val playerFrost = host.rememberPlayerFrost()

    var mode by remember { mutableStateOf(SpotifyPlayerMode.MAIN) }
    var showCastDialog by remember { mutableStateOf(false) }
    var showPipelineDialog by remember { mutableStateOf(false) }
    var showOutputDrawer by remember { mutableStateOf(false) }

    BackHandler(enabled = mode != SpotifyPlayerMode.MAIN) {
        mode = SpotifyPlayerMode.MAIN
    }

    val openOutputPicker = host.rememberOutputPicker { showOutputDrawer = true }
    val audioOutputs = host.rememberAudioOutputs()

    val artworkUrl = host.rememberRemoteArtworkUrl(song) ?: song.thumbnailUrl
    val palette = rememberArtworkPalette(imageUrl = artworkUrl)

    // Rich Spotify top gradient color & vibrant lyrics card tint
    val topBg by animateColorAsState(
        targetValue = lerp(Color(0xFF2B2B33), palette.wash, 0.78f),
        animationSpec = tween(420),
        label = "spPlayerTopBg",
    )
    val lyricsCardColor by animateColorAsState(
        targetValue = remember(palette.accent, palette.wash) {
            val base = lerp(palette.wash, palette.accent, 0.45f)
            if (base.luminance() < 0.14f) lerp(base, Color(0xFF4B6B8A), 0.35f)
            else if (base.luminance() > 0.58f) lerp(base, Color(0xFF1F2A33), 0.35f)
            else base
        },
        animationSpec = tween(420),
        label = "spLyricsCardBg",
    )

    var canvasArtwork by remember(song.videoId) { mutableStateOf(host.cachedCanvas(song)) }
    LaunchedEffect(song.videoId, animatedCanvas) {
        if (animatedCanvas && canvasArtwork == null) {
            canvasArtwork = runCatching { host.canvasFor(song) }.getOrNull()
        }
    }
    val showLiveCanvas = animatedCanvas && canvasArtwork != null && mode == SpotifyPlayerMode.MAIN
    LaunchedEffect(showLiveCanvas) {
        onLiveCanvasChanged(showLiveCanvas)
    }

    var livePositionMs by remember(song.videoId) { mutableLongStateOf(position.positionMs) }
    var scrubbing by remember { mutableStateOf(false) }
    var scrubFraction by remember { mutableFloatStateOf(0f) }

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
    val shownPositionMs = if (scrubbing) (scrubFraction * safeDuration).toLong() else livePositionMs

    val sourceKindLabel = when (song.playbackSourceType) {
        PlaybackSourceType.HOME -> "PLAYING FROM HOME"
        PlaybackSourceType.SEARCH -> "PLAYING FROM SEARCH"
        PlaybackSourceType.QUEUE -> "PLAYING FROM QUEUE"
        PlaybackSourceType.EXPLORE -> "PLAYING FROM BROWSE"
        else -> if (!song.albumName.isNullOrBlank()) "PLAYING FROM ALBUM" else "PLAYING FROM PLAYLIST"
    }
    val sourceTitle = song.playbackSource ?: song.albumName ?: "SHEEN Music"

    CompositionLocalProvider(LocalPlayerFrost provides playerFrost) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SpotifyColors.Background)
                .testTag("spotify_now_playing"),
        ) {
            AnimatedContent(
                targetState = mode,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                label = "spotify_player_mode",
            ) { currentMode ->
                when (currentMode) {
                    SpotifyPlayerMode.MAIN -> {
                        val scrollState = rememberScrollState()
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0f to topBg,
                                        0.52f to lerp(topBg, SpotifyColors.Background, 0.72f),
                                        0.82f to SpotifyColors.Background,
                                        1f to SpotifyColors.Background,
                                    ),
                                )
                                .verticalScroll(scrollState)
                                .statusBarsPadding()
                                .navigationBarsPadding()
                                .padding(horizontal = 22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Spacer(Modifier.height(6.dp))

                            // Spotify Top Bar: Down Chevron | Playing From ... | MoreVert
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .testTag("spotify_player_collapse"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = "Collapse player",
                                        tint = Color.White,
                                        modifier = Modifier.size(30.dp),
                                    )
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            if (song.playbackSourceType == PlaybackSourceType.QUEUE) {
                                                mode = SpotifyPlayerMode.QUEUE
                                            } else {
                                                onOpenPlaybackSource()
                                            }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = sourceKindLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            letterSpacing = 1.1.sp,
                                            fontWeight = FontWeight.Medium,
                                        ),
                                        color = Color.White.copy(alpha = 0.78f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = if (!playedBy.isNullOrBlank()) "$sourceTitle • $playedBy" else sourceTitle,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }

                                if (partyState.inParty) {
                                    IconButton(
                                        onClick = onListenTogether,
                                        modifier = Modifier.size(40.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Group,
                                            contentDescription = "Listen Together",
                                            tint = SpotifyColors.Green,
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = onOpenMenu,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .testTag("spotify_player_menu"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MoreVert,
                                        contentDescription = "More options",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            }

                            Spacer(Modifier.height(22.dp))

                            // Large Spotify Artwork Card (with horizontal swipe to skip)
                            val maxArt = minOf(windowWidth - 44.dp, windowHeight * 0.43f)
                                .coerceAtLeast(210.dp)
                            var swipeAccum by remember { mutableFloatStateOf(0f) }
                            Box(
                                modifier = Modifier
                                    .widthIn(max = maxArt)
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .shadow(20.dp, RoundedCornerShape(8.dp))
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SpotifyColors.Card)
                                    .pointerInput(song.videoId, hasNext, hasPrevious) {
                                        detectHorizontalDragGestures(
                                            onDragStart = { swipeAccum = 0f },
                                            onHorizontalDrag = { _, delta -> swipeAccum += delta },
                                            onDragEnd = {
                                                if (swipeAccum < -120f) {
                                                    if (hasNext) {
                                                        haptics.play(Haptic.SkipNext)
                                                        onNext()
                                                    } else onBlockedControl()
                                                } else if (swipeAccum > 120f) {
                                                    if (hasPrevious || previousRestarts()) {
                                                        haptics.play(Haptic.SkipPrevious)
                                                        onPrevious()
                                                    } else onBlockedControl()
                                                }
                                                swipeAccum = 0f
                                            },
                                        )
                                    },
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
                                        tint = Color.White.copy(alpha = 0.45f),
                                        modifier = Modifier.size(72.dp),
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
                                            color = SpotifyColors.Green,
                                            strokeWidth = 2.5.dp,
                                            modifier = Modifier.size(34.dp),
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(28.dp))

                            // Title, Artist & Spotify Green Check / Add Circle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = song.title,
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 22.sp,
                                                letterSpacing = (-0.3).sp,
                                            ),
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false),
                                        )
                                        if (song.isExplicit == true) {
                                            SpotifyExplicitBadge()
                                        }
                                    }
                                    Text(
                                        text = song.artist,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontSize = 15.5.sp,
                                        ),
                                        color = Color.White.copy(alpha = 0.72f),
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
                                }

                                if (signedIn) {
                                    val liked = likeStatus == LikeStatus.LIKE
                                    IconButton(
                                        onClick = {
                                            haptics.play(Haptic.Select)
                                            onToggleLike()
                                        },
                                        modifier = Modifier.size(48.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (liked) Icons.Rounded.CheckCircle else Icons.Rounded.AddCircleOutline,
                                            contentDescription = if (liked) "Remove from Liked Songs" else "Add to Liked Songs",
                                            tint = if (liked) SpotifyColors.Green else Color.White,
                                            modifier = Modifier.size(28.dp),
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(14.dp))

                            // Authentic Spotify Progress Scrubber
                            SpotifySeekBar(
                                value = progressFraction,
                                onValueChange = {
                                    scrubbing = true
                                    scrubFraction = it
                                },
                                onValueChangeFinished = {
                                    scrubbing = false
                                    onSeekFraction(scrubFraction)
                                },
                                activeTrackColor = Color.White,
                                inactiveTrackColor = Color.White.copy(alpha = 0.24f),
                                thumbColor = Color.White,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("spotify_now_playing_seekbar"),
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = formatSpotifyTime(shownPositionMs),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.5.sp,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = Color.White.copy(alpha = 0.72f),
                                )
                                Text(
                                    text = "-${formatSpotifyTime((durationMs - shownPositionMs).coerceAtLeast(0L))}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.5.sp,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = Color.White.copy(alpha = 0.72f),
                                )
                            }

                            Spacer(Modifier.height(12.dp))

                            // Spotify 5-Button Transport Controls
                            SpotifyTransportBar(
                                isPlaying = isPlaying,
                                shuffleEnabled = shuffleEnabled,
                                repeatMode = repeatMode,
                                hasNext = hasNext,
                                hasPrevious = hasPrevious || previousRestarts(),
                                onToggleShuffle = {
                                    haptics.play(Haptic.Select)
                                    onToggleShuffle()
                                },
                                onPrevious = {
                                    if (hasPrevious || previousRestarts()) {
                                        haptics.play(Haptic.SkipPrevious)
                                        onPrevious()
                                    } else onBlockedControl()
                                },
                                onPlayPause = {
                                    haptics.play(if (isPlaying) Haptic.Pause else Haptic.Resume)
                                    onPlayPause()
                                },
                                onNext = {
                                    if (hasNext) {
                                        haptics.play(Haptic.SkipNext)
                                        onNext()
                                    } else onBlockedControl()
                                },
                                onCycleRepeat = {
                                    haptics.play(Haptic.Select)
                                    onCycleRepeat()
                                },
                            )

                            Spacer(Modifier.height(16.dp))

                            // Bottom Utility Bar: Connect/Output | Quality/EQ | Lyrics | Cast | Queue
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(onClick = openOutputPicker)
                                        .padding(horizontal = 4.dp, vertical = 6.dp),
                                ) {
                                    val activeOutput = audioOutputs.firstOrNull { it.isActive }
                                    Icon(
                                        imageVector = Icons.Rounded.SpeakerGroup,
                                        contentDescription = "Audio output",
                                        tint = if (activeOutput != null) SpotifyColors.Green else Color.White.copy(alpha = 0.78f),
                                        modifier = Modifier.size(20.dp),
                                    )
                                    if (activeOutput != null) {
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = activeOutput.name,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 11.5.sp,
                                            ),
                                            color = SpotifyColors.Green,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.widthIn(max = 120.dp),
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    if (outputFormat.summary.isNotBlank()) {
                                        Surface(
                                            onClick = { showPipelineDialog = true },
                                            shape = RoundedCornerShape(4.dp),
                                            color = Color.White.copy(alpha = 0.12f),
                                        ) {
                                            Text(
                                                text = outputFormat.summary,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = Color.White.copy(alpha = 0.88f),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                            )
                                        }
                                    } else {
                                        IconButton(
                                            onClick = { showPipelineDialog = true },
                                            modifier = Modifier.size(40.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.GraphicEq,
                                                contentDescription = "Audio settings",
                                                tint = Color.White.copy(alpha = 0.78f),
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }

                                    if (castState.supported) {
                                        IconButton(
                                            onClick = { showCastDialog = true },
                                            modifier = Modifier.size(40.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Cast,
                                                contentDescription = "Cast",
                                                tint = if (castState.connectedName != null) SpotifyColors.Green else Color.White.copy(alpha = 0.78f),
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { mode = SpotifyPlayerMode.LYRICS_FULL },
                                        modifier = Modifier
                                            .size(40.dp)
                                            .testTag("spotify_player_lyrics_btn"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lyrics,
                                            contentDescription = "Lyrics",
                                            tint = Color.White.copy(alpha = 0.85f),
                                            modifier = Modifier.size(21.dp),
                                        )
                                    }

                                    IconButton(
                                        onClick = { mode = SpotifyPlayerMode.QUEUE },
                                        modifier = Modifier
                                            .size(40.dp)
                                            .testTag("spotify_player_queue_btn"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                                            contentDescription = "Queue",
                                            tint = Color.White.copy(alpha = 0.85f),
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(18.dp))

                            // Iconic Spotify Colored Lyrics Preview Card right below the fold!
                            SpotifyLyricsPreviewCard(
                                cardColor = lyricsCardColor,
                                lyrics = lyrics,
                                lyricsUnavailable = lyricsUnavailable,
                                positionMs = livePositionMs + lyricsOffsetMs,
                                onExpand = { mode = SpotifyPlayerMode.LYRICS_FULL },
                            )

                            // Album credit pill if album is available
                            val albumName = song.albumName
                            val albumId = song.albumId
                            if (!albumName.isNullOrBlank() && !albumId.isNullOrBlank()) {
                                Spacer(Modifier.height(14.dp))
                                Surface(
                                    onClick = { onOpenAlbum(albumId) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = SpotifyColors.CardSubtle,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        if (!artworkUrl.isNullOrBlank()) {
                                            AsyncImage(
                                                model = artworkUrl.artworkAt(ROW_ART_PX),
                                                contentDescription = albumName,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(RoundedCornerShape(4.dp)),
                                            )
                                            Spacer(Modifier.width(12.dp))
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "ALBUM",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    letterSpacing = 0.8.sp,
                                                    fontSize = 10.sp,
                                                ),
                                                color = SpotifyColors.TextSecondary,
                                            )
                                            Text(
                                                text = albumName,
                                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(28.dp))
                        }
                    }

                    SpotifyPlayerMode.LYRICS_FULL -> {
                        SpotifyFullLyricsView(
                            song = song,
                            backgroundColor = lyricsCardColor,
                            lyrics = lyrics,
                            lyricsSource = lyricsSource,
                            lyricsProviderStates = lyricsProviderStates,
                            lyricsUnavailable = lyricsUnavailable,
                            positionMs = livePositionMs + lyricsOffsetMs,
                            progressFraction = progressFraction,
                            durationMs = durationMs,
                            isPlaying = isPlaying,
                            onSeek = onSeek,
                            onSeekFraction = onSeekFraction,
                            onPlayPause = onPlayPause,
                            onSelectProvider = onSelectLyricsProvider,
                            onClose = { mode = SpotifyPlayerMode.MAIN },
                        )
                    }

                    SpotifyPlayerMode.QUEUE -> {
                        SpotifyQueueView(
                            sourceTitle = sourceTitle,
                            queue = queue,
                            queueIndex = queueIndex,
                            isPlaying = isPlaying,
                            shuffleEnabled = shuffleEnabled,
                            repeatMode = repeatMode,
                            autoplayEnabled = autoplayEnabled,
                            hasNext = hasNext,
                            hasPrevious = hasPrevious || previousRestarts(),
                            onToggleAutoplay = onToggleAutoplay,
                            onToggleShuffle = onToggleShuffle,
                            onCycleRepeat = onCycleRepeat,
                            onPlayPause = onPlayPause,
                            onNext = onNext,
                            onPrevious = onPrevious,
                            onJumpTo = onJumpTo,
                            onQueueSongMenu = onQueueSongMenu,
                            onClearQueue = onClearQueue,
                            onClose = { mode = SpotifyPlayerMode.MAIN },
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
                    title = "Connect to a device",
                    onDismiss = { showOutputDrawer = false },
                ) {
                    if (audioOutputs.isEmpty()) {
                        Text(
                            text = "This phone",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SpotifyColors.Green,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(vertical = 8.dp),
                        )
                    } else {
                        audioOutputs.forEach { device ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (device.isActive) SpotifyColors.Green.copy(alpha = 0.14f) else Color.Transparent)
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
                                    color = if (device.isActive) SpotifyColors.Green else Color.White,
                                    fontWeight = if (device.isActive) FontWeight.Bold else FontWeight.Normal,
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
            containerColor = SpotifyColors.Card,
            titleContentColor = SpotifyColors.TextPrimary,
            textContentColor = SpotifyColors.TextPrimary,
            title = { Text("Lyrics Timing Offset", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        text = "${if (lyricsOffsetMs >= 0) "+" else ""}$lyricsOffsetMs ms",
                        style = MaterialTheme.typography.titleMedium,
                        color = SpotifyColors.Green,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(12.dp))
                    SpotifySeekBar(
                        value = lyricsOffsetMs.toFloat(),
                        onValueChange = {
                            val rounded = (it / 50f).toInt() * 50
                            host.settings.setLyricsOffsetMs(rounded)
                        },
                        valueRange = -5000f..5000f,
                        activeTrackColor = SpotifyColors.Green,
                        inactiveTrackColor = Color.White.copy(alpha = 0.22f),
                        thumbColor = Color.White,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = onDismissLyricsOffset) {
                    Text("Done", color = SpotifyColors.Green, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { host.settings.setLyricsOffsetMs(0) }) {
                    Text("Reset", color = SpotifyColors.TextSecondary)
                }
            },
        )
    }
}

@Composable
private fun SpotifyTransportBar(
    isPlaying: Boolean,
    shuffleEnabled: Boolean,
    repeatMode: Int,
    hasNext: Boolean,
    hasPrevious: Boolean,
    onToggleShuffle: () -> Unit,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onCycleRepeat: () -> Unit,
    compact: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Shuffle + active green dot
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(onClick = onToggleShuffle, modifier = Modifier.size(44.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (shuffleEnabled) SpotifyColors.Green else Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(24.dp),
                )
            }
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(if (shuffleEnabled) SpotifyColors.Green else Color.Transparent),
            )
        }

        IconButton(
            onClick = onPrevious,
            modifier = Modifier.size(48.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipPrevious,
                contentDescription = "Previous",
                tint = if (hasPrevious) Color.White else Color.White.copy(alpha = 0.4f),
                modifier = Modifier.size(if (compact) 32.dp else 38.dp),
            )
        }

        // Iconic Spotify White Circle Play/Pause Button
        Surface(
            onClick = onPlayPause,
            shape = CircleShape,
            color = Color.White,
            modifier = Modifier
                .size(if (compact) 54.dp else 64.dp)
                .testTag("spotify_player_play_pause"),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Color.Black,
                    modifier = Modifier.size(if (compact) 30.dp else 36.dp),
                )
            }
        }

        IconButton(
            onClick = onNext,
            modifier = Modifier.size(48.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipNext,
                contentDescription = "Next",
                tint = if (hasNext) Color.White else Color.White.copy(alpha = 0.4f),
                modifier = Modifier.size(if (compact) 32.dp else 38.dp),
            )
        }

        // Repeat + active green dot
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(onClick = onCycleRepeat, modifier = Modifier.size(44.dp)) {
                val icon = if (repeatMode == 1) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat
                Icon(
                    imageVector = icon,
                    contentDescription = "Repeat",
                    tint = if (repeatMode != 0) SpotifyColors.Green else Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(24.dp),
                )
            }
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(if (repeatMode != 0) SpotifyColors.Green else Color.Transparent),
            )
        }
    }
}

@Composable
private fun SpotifyLyricsPreviewCard(
    cardColor: Color,
    lyrics: List<LyricLine>?,
    lyricsUnavailable: Boolean,
    positionMs: Long,
    onExpand: () -> Unit,
) {
    val lines = remember(lyrics) { lyrics.orEmpty().filterNot { it.isGap } }
    val activeIdx = remember(lines, positionMs) {
        var idx = 0
        for (i in lines.indices) {
            if (lines[i].timeMs <= positionMs) idx = i else break
        }
        idx
    }

    Surface(
        onClick = onExpand,
        shape = RoundedCornerShape(14.dp),
        color = cardColor,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("spotify_lyrics_preview_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Lyrics",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                    ),
                    color = Color.White,
                )
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.28f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "EXPAND",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 0.8.sp,
                            ),
                            color = Color.White,
                        )
                        Icon(
                            imageVector = Icons.Rounded.OpenInFull,
                            contentDescription = "Expand lyrics",
                            tint = Color.White,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }
            }

            when {
                lyricsUnavailable -> {
                    Text(
                        text = "Couldn't load lyrics for this song.",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White.copy(alpha = 0.72f),
                    )
                }
                lyrics == null -> {
                    Text(
                        text = "Loading lyrics...",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White.copy(alpha = 0.75f),
                    )
                }
                lines.isEmpty() -> {
                    Text(
                        text = "Instrumental or no synced lyrics available.",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White.copy(alpha = 0.75f),
                    )
                }
                else -> {
                    val windowStart = activeIdx.coerceIn(0, (lines.size - 1).coerceAtLeast(0))
                    val previewLines = lines.subList(windowStart, (windowStart + 4).coerceAtMost(lines.size))
                    previewLines.forEachIndexed { offset, line ->
                        Text(
                            text = line.text,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                lineHeight = 26.sp,
                            ),
                            color = if (offset == 0) Color.White else Color.Black.copy(alpha = 0.58f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpotifyFullLyricsView(
    song: Song,
    backgroundColor: Color,
    lyrics: List<LyricLine>?,
    lyricsSource: LyricsSource?,
    lyricsProviderStates: Map<LyricsSource, LyricsProviderState>,
    lyricsUnavailable: Boolean,
    positionMs: Long,
    progressFraction: Float,
    durationMs: Long,
    isPlaying: Boolean,
    onSeek: (Long) -> Unit,
    onSeekFraction: (Float) -> Unit,
    onPlayPause: () -> Unit,
    onSelectProvider: (LyricsSource) -> Unit,
    onClose: () -> Unit,
) {
    val listState = rememberLazyListState()
    val lines = remember(lyrics) { lyrics.orEmpty().filterNot { it.isGap } }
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Close lyrics",
                    tint = Color.White,
                    modifier = Modifier.size(30.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.size(48.dp))
        }

        // Provider pills if multiple
        val providers = lyricsProviderStates.keys.ifEmpty { listOfNotNull(lyricsSource) }
        if (providers.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                providers.take(4).forEach { source ->
                    val selected = source == lyricsSource
                    Surface(
                        onClick = { onSelectProvider(source) },
                        shape = CircleShape,
                        color = if (selected) Color.White else Color.Black.copy(alpha = 0.25f),
                    ) {
                        Text(
                            text = source.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) Color.Black else Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }

        // Lyrics Body
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            when {
                lyricsUnavailable -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "No lyrics available for this track.",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                lyrics == null -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color.White)
                    }
                }
                else -> {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        itemsIndexed(lines, key = { i, l -> "sp_lyr_${l.timeMs}_$i" }) { index, line ->
                            val isCurrent = index == activeIndex
                            val isPast = activeIndex >= 0 && index < activeIndex
                            Text(
                                text = line.text,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 24.sp,
                                    lineHeight = 32.sp,
                                ),
                                color = when {
                                    isCurrent -> Color.White
                                    isPast -> Color.White.copy(alpha = 0.72f)
                                    else -> Color.Black.copy(alpha = 0.56f)
                                },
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

        // Compact Bottom Player Bar inside Full Lyrics
        var lyricsScrubbing by remember { mutableStateOf(false) }
        var lyricsScrubFraction by remember { mutableFloatStateOf(progressFraction) }
        val shownFraction = if (lyricsScrubbing) lyricsScrubFraction else progressFraction
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.22f))
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SpotifySeekBar(
                value = shownFraction,
                onValueChange = {
                    lyricsScrubbing = true
                    lyricsScrubFraction = it
                },
                onValueChangeFinished = {
                    lyricsScrubbing = false
                    onSeekFraction(lyricsScrubFraction)
                },
                activeTrackColor = Color.White,
                inactiveTrackColor = Color.White.copy(alpha = 0.3f),
                thumbColor = Color.White,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = formatSpotifyTime((shownFraction * durationMs).toLong()),
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = Color.White.copy(alpha = 0.8f),
                )
                Surface(
                    onClick = onPlayPause,
                    shape = CircleShape,
                    color = Color.White,
                    modifier = Modifier.size(52.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color.Black,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
                Text(
                    text = formatSpotifyTime(durationMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.8f),
                )
            }
        }
    }
}

@Composable
private fun SpotifyQueueView(
    sourceTitle: String,
    queue: List<Song>,
    queueIndex: Int,
    isPlaying: Boolean,
    shuffleEnabled: Boolean,
    repeatMode: Int,
    autoplayEnabled: Boolean,
    hasNext: Boolean,
    hasPrevious: Boolean,
    onToggleAutoplay: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onJumpTo: (Int) -> Unit,
    onQueueSongMenu: (Int, Song) -> Unit,
    onClearQueue: () -> Unit,
    onClose: () -> Unit,
) {
    val listState = rememberLazyListState()
    val currentSong = queue.getOrNull(queueIndex)
    val upcoming = remember(queue, queueIndex) {
        if (queueIndex in queue.indices) {
            queue.mapIndexed { idx, s -> idx to s }.drop(queueIndex + 1)
        } else {
            queue.mapIndexed { idx, s -> idx to s }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpotifyColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Queue Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close queue",
                    tint = Color.White,
                )
            }
            Text(
                text = "Queue",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                ),
                color = Color.White,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onToggleAutoplay) {
                Icon(
                    imageVector = Icons.Rounded.AllInclusive,
                    contentDescription = "Autoplay",
                    tint = if (autoplayEnabled) SpotifyColors.Green else SpotifyColors.TextSecondary,
                )
            }
            IconButton(onClick = onClearQueue) {
                Icon(
                    imageVector = Icons.Rounded.DeleteSweep,
                    contentDescription = "Clear queue",
                    tint = SpotifyColors.TextSecondary,
                )
            }
        }

        HorizontalDivider(color = SpotifyColors.Divider)

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(vertical = 12.dp),
            modifier = Modifier.weight(1f),
        ) {
            if (currentSong != null) {
                item(key = "sp_q_now_hdr") {
                    Text(
                        text = "Now playing",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                        ),
                        color = SpotifyColors.TextPrimary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                }
                item(key = "sp_q_now_song") {
                    SpotifyTrackRow(
                        song = currentSong,
                        isCurrent = true,
                        isPlaying = isPlaying,
                        onClick = {},
                        onMoreClick = { onQueueSongMenu(queueIndex, currentSong) },
                    )
                }
            }

            item(key = "sp_q_next_hdr") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Next from: $sourceTitle",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                        ),
                        color = SpotifyColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            if (upcoming.isEmpty()) {
                item(key = "sp_q_empty") {
                    Text(
                        text = "No upcoming tracks in queue.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SpotifyColors.TextSecondary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp),
                    )
                }
            } else {
                itemsIndexed(upcoming, key = { idx, pair -> "sp_q_${pair.first}_${pair.second.videoId}_$idx" }) { _, (originalIndex, item) ->
                    SpotifyTrackRow(
                        song = item,
                        isCurrent = false,
                        isPlaying = false,
                        onClick = { onJumpTo(originalIndex) },
                        onMoreClick = { onQueueSongMenu(originalIndex, item) },
                    )
                }
            }
        }

        // Persistent Spotify Bottom Transport Controls inside Queue
        HorizontalDivider(color = SpotifyColors.Divider)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(SpotifyColors.ElevatedBackground)
                .padding(horizontal = 24.dp, vertical = 12.dp),
        ) {
            SpotifyTransportBar(
                isPlaying = isPlaying,
                shuffleEnabled = shuffleEnabled,
                repeatMode = repeatMode,
                hasNext = hasNext,
                hasPrevious = hasPrevious,
                onToggleShuffle = onToggleShuffle,
                onPrevious = onPrevious,
                onPlayPause = onPlayPause,
                onNext = onNext,
                onCycleRepeat = onCycleRepeat,
                compact = true,
            )
        }
    }
}

private fun formatSpotifyTime(ms: Long): String {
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
