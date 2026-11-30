package com.music.leftmusic.ui.spotify

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.music.leftmusic.data.model.Account
import com.music.leftmusic.data.model.ROW_ART_PX
import com.music.leftmusic.data.model.Song
import com.music.leftmusic.data.model.artworkAt
import com.music.leftmusic.ui.AppUi
import com.music.leftmusic.ui.components.longPressMenuClickable
import com.music.leftmusic.ui.haptics.Haptic
import com.music.leftmusic.ui.haptics.rememberHaptics
import kotlin.math.roundToInt

/** Authentic Spotify Android visual tokens. */
object SpotifyColors {
    val Background = Color(0xFF121212)
    val ElevatedBackground = Color(0xFF181818)
    val Card = Color(0xFF282828)
    val CardSubtle = Color(0xFF242424)
    val ChipUnselected = Color(0xFF2A2A2A)
    val Green = Color(0xFF1DB954)
    val GreenBright = Color(0xFF1ED760)
    val TextPrimary = Color.White
    val TextSecondary = Color(0xFFB3B3B3)
    val TextMuted = Color(0xFF727272)
    val Divider = Color(0xFF2A2A2A)
    val LikedGradientStart = Color(0xFF450AF5)
    val LikedGradientEnd = Color(0xFFC4EFD9)
    val DownloadsGradientStart = Color(0xFF006450)
    val DownloadsGradientEnd = Color(0xFF1DB954)
}

@Composable
fun SpotifyProfileAvatar(
    account: Account?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFF8D67AB))
            .clickable(onClick = onClick)
            .testTag("spotify_profile_avatar"),
        contentAlignment = Alignment.Center,
    ) {
        if (!account?.thumbnailUrl.isNullOrBlank()) {
            AsyncImage(
                model = account?.thumbnailUrl,
                contentDescription = account?.name ?: "Account",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else if (!account?.name.isNullOrBlank()) {
            Text(
                text = account!!.name.first().uppercase(),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                ),
                color = Color.Black,
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = "Settings",
                tint = Color.Black,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
fun SpotifyFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) SpotifyColors.Green else SpotifyColors.ChipUnselected,
        modifier = modifier.height(34.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 16.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 13.sp,
                ),
                color = if (selected) Color.Black else SpotifyColors.TextPrimary,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun SpotifyExplicitBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(2.dp))
            .background(SpotifyColors.TextSecondary.copy(alpha = 0.85f))
            .padding(horizontal = 4.dp, vertical = 0.5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "E",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 10.sp,
            ),
            color = SpotifyColors.Background,
        )
    }
}

@Composable
fun SpotifyDownloadedIcon(
    videoId: String,
    modifier: Modifier = Modifier,
) {
    val downloadedIds = AppUi.host.downloadedIds()
    if (videoId !in downloadedIds) return
    Box(
        modifier = modifier
            .size(14.dp)
            .clip(CircleShape)
            .background(SpotifyColors.Green),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.ArrowDownward,
            contentDescription = "Downloaded",
            tint = Color.Black,
            modifier = Modifier.size(10.dp),
        )
    }
}

@Composable
fun SpotifyPlayingBars(
    modifier: Modifier = Modifier,
    color: Color = SpotifyColors.Green,
) {
    val transition = rememberInfiniteTransition(label = "spotifyBars")
    val bar1 by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse),
        label = "b1",
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(tween(340, easing = LinearEasing), RepeatMode.Reverse),
        label = "b2",
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(500, easing = LinearEasing), RepeatMode.Reverse),
        label = "b3",
    )
    Row(
        modifier = modifier.height(14.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        listOf(bar1, bar2, bar3).forEach { fraction ->
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height((14f * fraction).dp.coerceAtLeast(3.dp))
                    .clip(RoundedCornerShape(1.dp))
                    .background(color),
            )
        }
    }
}

@Composable
fun SpotifyTrackRow(
    song: Song,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
    trackNumber: Int? = null,
    showArtwork: Boolean = true,
    subtitleOverride: String? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .longPressMenuClickable(
                onClick = onClick,
                onLongClick = onMoreClick,
            )
            .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (trackNumber != null) {
            Box(
                modifier = Modifier.width(28.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (isCurrent && isPlaying) {
                    SpotifyPlayingBars()
                } else {
                    Text(
                        text = trackNumber.toString(),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                        ),
                        color = if (isCurrent) SpotifyColors.Green else SpotifyColors.TextSecondary,
                    )
                }
            }
        }

        if (showArtwork) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(SpotifyColors.Card),
                contentAlignment = Alignment.Center,
            ) {
                if (!song.thumbnailUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = song.thumbnailUrl.artworkAt(ROW_ART_PX),
                        contentDescription = song.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = SpotifyColors.TextMuted,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (isCurrent && isPlaying && trackNumber == null) {
                    SpotifyPlayingBars()
                }
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                    ),
                    color = if (isCurrent) SpotifyColors.Green else SpotifyColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SpotifyDownloadedIcon(videoId = song.videoId)
                if (song.isExplicit == true) {
                    SpotifyExplicitBadge()
                }
                Text(
                    text = subtitleOverride ?: song.artist,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                    color = SpotifyColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        IconButton(
            onClick = onMoreClick,
            modifier = Modifier.size(48.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = "More options",
                tint = SpotifyColors.TextSecondary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/**
 * Authentic Spotify Android seekbar:
 * - Sleek 3.5dp rounded track (expands smoothly to 5dp while scrubbing)
 * - Zero Material 3 thumb gap and zero stop-indicator dots
 * - Crisp solid circular white dot thumb (11dp at rest, 15dp with subtle halo while scrubbing)
 * - Instant tap-to-seek and smooth horizontal drag-to-scrub that never fights parent vertical scroll
 */
@Composable
fun SpotifySeekBar(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    onValueChangeFinished: (() -> Unit)? = null,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
    activeTrackColor: Color = Color.White,
    inactiveTrackColor: Color = Color.White.copy(alpha = 0.24f),
    thumbColor: Color = Color.White,
    trackHeightRest: Dp = 3.5.dp,
    trackHeightActive: Dp = 5.dp,
    thumbRadiusRest: Dp = 5.5.dp,
    thumbRadiusActive: Dp = 7.5.dp,
) {
    val haptics = rememberHaptics()
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnFinished by rememberUpdatedState(onValueChangeFinished)
    val currentRange by rememberUpdatedState(valueRange)
    val currentSteps by rememberUpdatedState(steps)

    var dragging by remember { mutableStateOf(false) }

    val trackHeight by animateDpAsState(
        targetValue = if (dragging) trackHeightActive else trackHeightRest,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 600f),
        label = "spSeekTrackH",
    )
    val thumbRadius by animateDpAsState(
        targetValue = if (dragging) thumbRadiusActive else thumbRadiusRest,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 650f),
        label = "spSeekThumbR",
    )

    val span = (valueRange.endInclusive - valueRange.start).takeIf { it > 0f } ?: 1f
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)

    fun snapAndMap(rawFraction: Float): Float {
        val clamped = rawFraction.coerceIn(0f, 1f)
        val snapped = if (currentSteps > 0) {
            val segments = currentSteps + 1
            (clamped * segments).roundToInt().toFloat() / segments.toFloat()
        } else {
            clamped
        }
        val rangeSpan = currentRange.endInclusive - currentRange.start
        return (currentRange.start + snapped * rangeSpan)
            .coerceIn(currentRange.start, currentRange.endInclusive)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(32.dp)
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                val insetPx = thumbRadiusRest.toPx()
                fun fractionForX(x: Float): Float {
                    val usable = (size.width - insetPx * 2f).coerceAtLeast(1f)
                    return ((x - insetPx) / usable).coerceIn(0f, 1f)
                }

                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var startedDrag = false
                    val dragChange = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ ->
                        startedDrag = true
                        change.consume()
                    }
                    if (startedDrag && dragChange != null) {
                        dragging = true
                        haptics.play(Haptic.Select)
                        currentOnValueChange(snapAndMap(fractionForX(dragChange.position.x)))
                        horizontalDrag(down.id) { change ->
                            change.consume()
                            currentOnValueChange(snapAndMap(fractionForX(change.position.x)))
                        }
                        dragging = false
                        currentOnFinished?.invoke()
                    } else {
                        // Clean tap without scrolling: seek immediately on finger up.
                        val up = currentEvent.changes.firstOrNull { it.id == down.id }
                        if (up != null && up.changedToUp()) {
                            haptics.play(Haptic.Select)
                            currentOnValueChange(snapAndMap(fractionForX(down.position.x)))
                            currentOnFinished?.invoke()
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp),
        ) {
            val centerY = size.height / 2f
            val insetPx = thumbRadiusRest.toPx()
            val startX = insetPx
            val endX = (size.width - insetPx).coerceAtLeast(startX)
            val thumbX = startX + (endX - startX) * fraction
            val strokePx = trackHeight.toPx()
            val alphaMult = if (enabled) 1f else 0.45f

            // Inactive full track
            drawLine(
                color = inactiveTrackColor.copy(alpha = inactiveTrackColor.alpha * alphaMult),
                start = Offset(startX, centerY),
                end = Offset(endX, centerY),
                strokeWidth = strokePx,
                cap = StrokeCap.Round,
            )

            // Active filled track straight into thumb center (zero gap)
            if (thumbX > startX) {
                drawLine(
                    color = activeTrackColor.copy(alpha = activeTrackColor.alpha * alphaMult),
                    start = Offset(startX, centerY),
                    end = Offset(thumbX, centerY),
                    strokeWidth = strokePx,
                    cap = StrokeCap.Round,
                )
            }

            // Subtle halo while actively scrubbing
            if (dragging) {
                drawCircle(
                    color = thumbColor.copy(alpha = 0.22f),
                    radius = (thumbRadius + 5.5.dp).toPx(),
                    center = Offset(thumbX, centerY),
                )
            }

            // Crisp Spotify circular thumb dot
            drawCircle(
                color = thumbColor.copy(alpha = thumbColor.alpha * alphaMult),
                radius = thumbRadius.toPx(),
                center = Offset(thumbX, centerY),
            )
        }
    }
}

/** Authentic Spotify Android Settings search bar. */
@Composable
fun SpotifySettingsSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(SpotifyColors.Card)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = SpotifyColors.TextSecondary,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(10.dp))
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = SpotifyColors.TextPrimary,
                fontSize = 15.sp,
            ),
            cursorBrush = SolidColor(SpotifyColors.Green),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {}),
            modifier = Modifier.weight(1f),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                            color = SpotifyColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    inner()
                }
            },
        )
        if (query.isNotEmpty()) {
            IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Clear search",
                    tint = SpotifyColors.TextSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
