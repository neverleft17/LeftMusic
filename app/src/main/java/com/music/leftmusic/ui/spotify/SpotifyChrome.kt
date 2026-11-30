package com.music.leftmusic.ui.spotify

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.music.leftmusic.data.model.LikeStatus
import com.music.leftmusic.data.model.ROW_ART_PX
import com.music.leftmusic.data.model.Song
import com.music.leftmusic.data.model.artworkAt
import com.music.leftmusic.playback.PlaybackPosition
import com.music.leftmusic.ui.components.MiniPlayerPull
import com.music.leftmusic.ui.components.miniPlayerGestures
import com.music.leftmusic.ui.components.playerDockArt
import com.music.leftmusic.ui.haptics.Haptic
import com.music.leftmusic.ui.haptics.rememberHaptics
import com.music.leftmusic.ui.player.PlayerDock
import com.music.leftmusic.ui.theme.rememberArtworkPalette
import kotlinx.coroutines.delay

/**
 * Spotify's iconic floating rounded dark card mini-player with artwork-derived tint,
 * like/check action, play/pause toggle, swipe-to-skip, pull-to-expand, and a live
 * 2dp bottom progress bar.
 */
@Composable
fun SpotifyMiniPlayer(
    song: Song,
    isPlaying: Boolean,
    isLoading: Boolean,
    position: PlaybackPosition,
    durationMs: Long,
    signedIn: Boolean,
    likeStatus: LikeStatus?,
    onToggleLike: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onExpand: () -> Unit,
    controlsLocked: Boolean = false,
    onBlockedControl: () -> Unit = {},
    dock: PlayerDock? = null,
    pull: MiniPlayerPull? = null,
    modifier: Modifier = Modifier,
    autoMixArtwork: (@Composable (String?, Modifier) -> Unit)? = null,
) {
    val haptics = rememberHaptics()
    val palette = rememberArtworkPalette(imageUrl = song.thumbnailUrl)
    val targetCardColor = remember(palette.wash) {
        lerp(Color(0xFF1F1F24), palette.wash, 0.58f)
    }
    val cardColor by animateColorAsState(
        targetValue = targetCardColor,
        animationSpec = tween(350),
        label = "spotifyMiniBg",
    )

    var livePositionMs by remember(song.videoId) { mutableLongStateOf(position.positionMs) }
    LaunchedEffect(song.videoId, isPlaying, position.seeks) {
        while (true) {
            livePositionMs = position.positionMs
            delay(if (isPlaying) 250L else 600L)
        }
    }
    val safeDuration = durationMs.coerceAtLeast(1L)
    val progress = (livePositionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)

    val cardShape = RoundedCornerShape(8.dp)
    Box(
        modifier = modifier
            .padding(horizontal = 8.dp)
            .miniPlayerGestures(
                pull = pull,
                onNext = {
                    haptics.play(Haptic.SkipNext)
                    onNext()
                },
                onPrevious = {
                    haptics.play(Haptic.SkipPrevious)
                    onPrevious()
                },
                locked = controlsLocked,
                onBlocked = onBlockedControl,
            )
            .fillMaxWidth()
            .clip(cardShape)
            .background(cardColor)
            .clickable(onClick = onExpand)
            .testTag("spotify_mini_player"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 4.dp, top = 7.dp, bottom = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Square 42dp artwork
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .playerDockArt(dock, 4.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(SpotifyColors.Card),
                    contentAlignment = Alignment.Center,
                ) {
                    val model = song.thumbnailUrl?.artworkAt(ROW_ART_PX)
                    if (autoMixArtwork != null) {
                        autoMixArtwork(model, Modifier.fillMaxSize())
                    } else if (!model.isNullOrBlank()) {
                        AsyncImage(
                            model = model,
                            contentDescription = song.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = SpotifyColors.TextMuted,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Spacer(Modifier.width(10.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                        ),
                        color = SpotifyColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                        ),
                        color = Color.White.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (signedIn) {
                    val liked = likeStatus == LikeStatus.LIKE
                    IconButton(
                        onClick = {
                            haptics.play(Haptic.Select)
                            onToggleLike()
                        },
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            imageVector = if (liked) Icons.Rounded.CheckCircle else Icons.Rounded.AddCircleOutline,
                            contentDescription = if (liked) "Remove from Liked Songs" else "Add to Liked Songs",
                            tint = if (liked) SpotifyColors.Green else Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                if (isLoading) {
                    Box(
                        modifier = Modifier.size(42.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                } else {
                    IconButton(
                        onClick = {
                            haptics.play(if (isPlaying) Haptic.Pause else Haptic.Resume)
                            onPlayPause()
                        },
                        modifier = Modifier
                            .size(42.dp)
                            .testTag("spotify_mini_play_pause"),
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }

            // Signature 2dp bottom progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .height(2.dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(Color.White.copy(alpha = 0.22f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .background(Color.White),
                )
            }
        }
    }
}

private data class SpotifyNavTab(
    val tabIndex: Int,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
)

/**
 * Spotify's iconic 3-tab bottom bar (Home, Search, Your Library) anchored flush
 * to the bottom with a translucent dark gradient scrim.
 */
@Composable
fun SpotifyBottomNavBar(
    selectedTab: Int,
    homeTabIndex: Int,
    searchTabIndex: Int,
    libraryTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    onActiveTabTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberHaptics()
    val tabs = remember(homeTabIndex, searchTabIndex, libraryTabIndex) {
        listOf(
            SpotifyNavTab(homeTabIndex, "Home", Icons.Rounded.Home, Icons.Outlined.Home, "spotify_tab_home"),
            SpotifyNavTab(searchTabIndex, "Search", Icons.Rounded.Search, Icons.Outlined.Search, "spotify_tab_search"),
            SpotifyNavTab(libraryTabIndex, "Your Library", Icons.Rounded.LibraryMusic, Icons.Outlined.LibraryMusic, "spotify_tab_library"),
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0f to Color(0x00121212),
                    0.22f to Color(0xE8121212),
                    0.55f to Color(0xFA121212),
                    1f to Color(0xFF121212),
                ),
            )
            .navigationBarsPadding()
            .padding(top = 6.dp, bottom = 6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEach { tab ->
                val selected = selectedTab == tab.tabIndex
                val tint = if (selected) Color.White else SpotifyColors.TextSecondary
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .testTag(tab.tag)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            if (selected) {
                                onActiveTabTap()
                            } else {
                                haptics.play(Haptic.Select)
                                onTabSelected(tab.tabIndex)
                            }
                        }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                        tint = tint,
                        modifier = Modifier.size(26.dp),
                    )
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.5.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                        color = tint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Authentic Spotify Android top app bar for Settings, Settings sub-pages, and pushed screens:
 * solid dark elevated header, crisp back arrow (no iOS glass bubble), centered bold title,
 * and subtle bottom hairline.
 */
@Composable
fun SpotifyTopAppBar(
    title: String,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    actions: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SpotifyColors.ElevatedBackground)
            .statusBarsPadding()
            .testTag("spotify_top_app_bar"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 4.dp),
        ) {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(48.dp)
                        .testTag("spotify_top_back_btn"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = SpotifyColors.TextPrimary,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.5.sp,
                    letterSpacing = (-0.15).sp,
                ),
                color = SpotifyColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 56.dp),
            )
            if (actions != null) {
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    actions()
                }
            }
        }
        HorizontalDivider(
            thickness = 0.5.dp,
            color = SpotifyColors.Divider,
        )
    }
}

@Composable
fun spotifyTopBarContentPadding(): Dp =
    WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 56.dp

