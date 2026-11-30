package com.music.leftmusic.ui.player

import android.content.Context
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.music.leftmusic.data.model.ROW_ART_PX
import com.music.leftmusic.data.model.Song
import com.music.leftmusic.data.model.artworkAt
import com.music.leftmusic.ui.utils.containSheetGestures
import com.music.leftmusic.ui.components.LocalDisableGlassAndBlur
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Stable
class PlayerDock {
    var sheetTravel by mutableFloatStateOf(0f)
    var sheetOffset: (() -> Float)? by mutableStateOf(null)
    var attached by mutableStateOf(false)

    private var miniCoordinates: LayoutCoordinates? = null
    private var miniCorner: Dp = 8.dp

    val coversMiniArt: Boolean
        get() = openFraction() > 0.05f && attached

    fun openFraction(): Float {
        val travel = sheetTravel
        val offset = sheetOffset?.invoke() ?: return 0f
        if (travel <= 0f || offset.isNaN()) return 0f
        return (1f - (offset / travel)).coerceIn(0f, 1f)
    }

    fun reportMiniArt(coordinates: LayoutCoordinates, corner: Dp) {
        miniCoordinates = coordinates
        miniCorner = corner
    }

    fun releaseMiniArt(coordinates: LayoutCoordinates) {
        if (miniCoordinates === coordinates) {
            miniCoordinates = null
        }
    }
}

val LocalPlayerDock = compositionLocalOf<PlayerDock?> { null }

@Stable
class PlayerPlayPauseMotion(
    internal val isPlaying: Boolean,
    private val scope: CoroutineScope,
    private val reduceMotion: Boolean,
) {
    internal val scale = Animatable(1f)

    fun onTap() {
        if (reduceMotion) return
        scope.launch {
            scale.snapTo(0.84f)
            scale.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium))
        }
    }
}

@Composable
fun rememberPlayerPlayPauseMotion(
    isPlaying: Boolean,
    active: Boolean = true,
    reduceMotion: Boolean = false,
): PlayerPlayPauseMotion {
    val scope = rememberCoroutineScope()
    return remember(isPlaying, active, reduceMotion, scope) {
        PlayerPlayPauseMotion(isPlaying = isPlaying, scope = scope, reduceMotion = reduceMotion || !active)
    }
}

@Composable
fun PlayerPlayPauseGlyph(
    motion: PlayerPlayPauseMotion,
    play: ImageVector,
    pause: ImageVector,
    playPainter: Painter? = null,
    pausePainter: Painter? = null,
    contentDescription: String?,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val scale = motion.scale.value
    val painter = if (motion.isPlaying) pausePainter else playPainter
    val mod = modifier.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
    if (painter != null) {
        Icon(
            painter = painter,
            contentDescription = contentDescription,
            tint = tint,
            modifier = mod,
        )
    } else {
        Icon(
            imageVector = if (motion.isPlaying) pause else play,
            contentDescription = contentDescription,
            tint = tint,
            modifier = mod,
        )
    }
}

@Stable
class PlayerSkipMotion(
    private val scope: CoroutineScope,
    private val reduceMotion: Boolean,
    private val direction: Float = 1f,
) {
    internal val nudge = Animatable(0f)

    fun onTap() {
        if (reduceMotion) return
        scope.launch {
            nudge.snapTo(direction * 5f)
            nudge.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium))
        }
    }
}

@Composable
fun rememberPlayerSkipMotion(
    active: Boolean = true,
    reduceMotion: Boolean = false,
    backward: Boolean = false,
): PlayerSkipMotion {
    val scope = rememberCoroutineScope()
    val dir = if (backward) -1f else 1f
    return remember(active, reduceMotion, dir, scope) {
        PlayerSkipMotion(scope = scope, reduceMotion = reduceMotion || !active, direction = dir)
    }
}

@Composable
fun PlayerSkipGlyph(
    motion: PlayerSkipMotion,
    contentDescription: String?,
    tint: Color,
    modifier: Modifier = Modifier,
    backward: Boolean = false,
) {
    val icon = if (backward) Icons.Rounded.FastRewind else Icons.Rounded.FastForward
    Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.graphicsLayer {
            translationX = motion.nudge.value
        },
    )
}

@Composable
fun ThinSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    onValueChangeFinished: () -> Unit = {},
    idleHeight: Dp = 5.dp,
    activeHeight: Dp = 9.dp,
    activeColor: Color = Color.White,
    inactiveColor: Color = Color.White.copy(alpha = 0.28f),
    enabled: Boolean = true,
) {
    var dragging by remember { mutableStateOf(false) }
    var widthPx by remember { mutableFloatStateOf(1f) }
    val clamped = value.coerceIn(0f, 1f)
    val trackHeight by animateDpAsState(
        targetValue = if (dragging) activeHeight else idleHeight,
        label = "thinSliderH",
    )

    Box(
        modifier = modifier
            .height(28.dp)
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures { offset ->
                    val frac = (offset.x / widthPx).coerceIn(0f, 1f)
                    onValueChange(frac)
                    onValueChangeFinished()
                }
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        dragging = true
                        onValueChange((offset.x / widthPx).coerceIn(0f, 1f))
                    },
                    onDragEnd = {
                        dragging = false
                        onValueChangeFinished()
                    },
                    onDragCancel = {
                        dragging = false
                        onValueChangeFinished()
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        onValueChange((change.position.x / widthPx).coerceIn(0f, 1f))
                    },
                )
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(trackHeight)
                .clip(CircleShape)
                .background(inactiveColor),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .height(trackHeight)
                    .clip(CircleShape)
                    .background(activeColor),
            )
        }
    }
}

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun PlayerDrawer(
    hazeState: HazeState,
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    titleGap: Dp = 12.dp,
    maxHeight: Dp = 560.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .containSheetGestures()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.BottomCenter,
    ) {
        val disableGlass = LocalDisableGlassAndBlur.current
        val shape = RoundedCornerShape(
            topStart = if (disableGlass) 16.dp else 28.dp,
            topEnd = if (disableGlass) 16.dp else 28.dp,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = maxHeight)
                .clip(shape)
                .then(
                    if (disableGlass) {
                        Modifier.background(Color(0xFF1E1E1E))
                    } else {
                        Modifier
                            .hazeEffect(
                                state = hazeState,
                                style = HazeMaterials.regular(Color(0xFF1C1C1E)),
                            )
                            .background(Color(0xFF1C1C1E).copy(alpha = 0.88f))
                    },
                )
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = {},
                )
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = Color.White.copy(alpha = 0.8f),
                    )
                }
            }
            Spacer(Modifier.height(titleGap))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                content = content,
            )
        }
    }
}

@Composable
fun QueueSongPreview(
    song: Song,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = song.artworkAt(ROW_ART_PX),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White.copy(alpha = 0.08f)),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (song.artist.isNotBlank()) {
                Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.68f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun rememberMiniAutoMixArtwork(
    @Suppress("UNUSED_PARAMETER") song: Song?,
    @Suppress("UNUSED_PARAMETER") queue: List<Song>,
    @Suppress("UNUSED_PARAMETER") queueIndex: Int,
): (@Composable (String?, Modifier) -> Unit)? = null

suspend fun prefetchAutoMixArtwork(
    context: Context,
    artUrl: String,
    generation: Long,
    prepareCover: (Long) -> Boolean = { true },
    prepareMiniCover: (Long) -> Boolean = { false },
    stillArmed: (Long) -> Boolean = { true },
) {
    if (!stillArmed(generation)) return
    if (!prepareCover(generation) && !prepareMiniCover(generation)) return
    withContext(Dispatchers.IO) {
        runCatching {
            val loader = ImageLoader(context)
            loader.execute(
                ImageRequest.Builder(context)
                    .data(artUrl)
                    .build(),
            )
        }
    }
}

fun discardBlockedAutoMixAmbient(
    @Suppress("UNUSED_PARAMETER") allowed: (Long) -> Boolean,
) {
    // No cached ambient render state to discard in simplified Android host.
}
