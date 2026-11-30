package com.music.leftmusic.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.chrisbanes.haze.HazeEffectScope
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import kotlin.math.floor

val BAR_GUTTER: Dp = 16.dp
val PAGE_GUTTER: Dp = 16.dp
val FLOATING_BAR_MAX_WIDTH: Dp = 540.dp
val ROW_DIVIDER_INSET: Dp = 76.dp
val NUMBERED_ROW_DIVIDER_INSET: Dp = 48.dp
val SHELF_CARD_WIDTH: Dp = 152.dp
val VIDEO_CARD_WIDTH: Dp = 240.dp
val LIBRARY_GRID_SPACING: Dp = 14.dp

val MenuFrostDark: Color = Color(0xFF1F1F23)
const val MENU_FROST_ALPHA: Float = 0.78f

val LocalPlayingBarsMotion = compositionLocalOf { true }
val LocalSearchFieldOnSurface = compositionLocalOf { false }
val LocalDisableGlassAndBlur = staticCompositionLocalOf { false }

object VideoThumbnails {
    var square by mutableStateOf(false)
}

@Immutable
data class HeldItem(
    val bounds: Rect,
    val image: ImageBitmap? = null,
)

object LongPressOrigin {
    private var pending: HeldItem? = null

    fun record(item: HeldItem) {
        pending = item
    }

    fun consume(): HeldItem? = pending.also { pending = null }
}

object MenuAnchor {
    private var pending: Rect? = null

    fun record(bounds: Rect) {
        pending = bounds
    }

    fun consume(): Rect? = pending.also { pending = null }
}

fun Modifier.menuAnchor(): Modifier = composed {
    var bounds by remember { mutableStateOf<Rect?>(null) }
    this.onGloballyPositioned { coords ->
        bounds = coords.boundsInWindow()
    }.clickable(enabled = false) {
        bounds?.let(MenuAnchor::record)
    }
}

@OptIn(ExperimentalFoundationApi::class)
fun Modifier.longPressMenuClickable(
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    @Suppress("UNUSED_PARAMETER") liftPadding: PaddingValues = PaddingValues(0.dp),
): Modifier = composed {
    var bounds by remember { mutableStateOf<Rect?>(null) }
    this
        .onGloballyPositioned { coords ->
            bounds = coords.boundsInWindow()
        }
        .combinedClickable(
            enabled = enabled,
            onClick = onClick,
            onLongClick = onLongClick?.let { handler ->
                {
                    bounds?.let {
                        LongPressOrigin.record(HeldItem(bounds = it))
                        MenuAnchor.record(it)
                    }
                    handler()
                }
            },
        )
}

class SquirclePillShape(
    topStart: CornerSize = CornerSize(50),
    topEnd: CornerSize = CornerSize(50),
    bottomEnd: CornerSize = CornerSize(50),
    bottomStart: CornerSize = CornerSize(50),
) : CornerBasedShape(topStart, topEnd, bottomEnd, bottomStart) {
    override fun createOutline(
        size: Size,
        topStart: Float,
        topEnd: Float,
        bottomEnd: Float,
        bottomStart: Float,
        layoutDirection: LayoutDirection,
    ): Outline {
        val radius = minOf(size.width, size.height) / 2f
        val tl = topStart.coerceAtMost(radius)
        val tr = topEnd.coerceAtMost(radius)
        val br = bottomEnd.coerceAtMost(radius)
        val bl = bottomStart.coerceAtMost(radius)
        return Outline.Rounded(
            RoundRect(
                left = 0f,
                top = 0f,
                right = size.width,
                bottom = size.height,
                topLeftCornerRadius = CornerRadius(tl, tl),
                topRightCornerRadius = CornerRadius(tr, tr),
                bottomRightCornerRadius = CornerRadius(br, br),
                bottomLeftCornerRadius = CornerRadius(bl, bl),
            ),
        )
    }

    override fun copy(
        topStart: CornerSize,
        topEnd: CornerSize,
        bottomEnd: CornerSize,
        bottomStart: CornerSize,
    ): CornerBasedShape = SquirclePillShape(topStart, topEnd, bottomEnd, bottomStart)
}

fun Modifier.optimizedHazeEffect(
    state: HazeState,
    style: HazeStyle = HazeStyle.Unspecified,
    block: (HazeEffectScope.() -> Unit)? = null,
): Modifier = composed {
    if (LocalDisableGlassAndBlur.current) {
        val opaqueFill = style.backgroundColor
            .takeIf { it != Color.Unspecified }
            ?.copy(alpha = 1f)
            ?: Color(0xFF282828)
        background(opaqueFill)
    } else {
        hazeEffect(state = state, style = style, block = block)
    }
}

fun menuFrost(fill: Color, alpha: Float = MENU_FROST_ALPHA): HazeStyle = HazeStyle(
    backgroundColor = fill,
    tint = HazeTint(fill.copy(alpha = alpha)),
    blurRadius = 24.dp,
    noiseFactor = 0.04f,
)

@OptIn(ExperimentalHazeMaterialsApi::class)
fun Modifier.liveMenuFrost(
    hazeState: HazeState,
    fill: Color = MenuFrostDark,
): Modifier = optimizedHazeEffect(
    state = hazeState,
    style = menuFrost(fill),
)

fun Modifier.thumbnailBorder(shape: Shape = RoundedCornerShape(8.dp)): Modifier = composed {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val borderColor = if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f)
    border(0.5.dp, borderColor, shape)
}

fun Modifier.trackArtSize(
    height: Dp,
    isVideo: Boolean,
): Modifier = if (isVideo && !VideoThumbnails.square) {
    this.width(height * (16f / 9f)).height(height)
} else {
    this.size(height)
}

fun trackColumnWidth(maxWidth: Dp): Dp {
    val available = (maxWidth - PAGE_GUTTER * 2).coerceAtLeast(240.dp)
    return if (available > 520.dp) (available * 0.46f).coerceAtMost(360.dp) else (available * 0.86f)
}

@Immutable
data class LibraryGridSpec(
    val columns: Int,
    val itemWidth: Dp,
)

fun libraryGrid(availableWidth: Dp): LibraryGridSpec {
    val minCell = 156.dp
    val cols = floor(((availableWidth + LIBRARY_GRID_SPACING) / (minCell + LIBRARY_GRID_SPACING)).toDouble())
        .toInt()
        .coerceIn(2, 6)
    val itemWidth = ((availableWidth - LIBRARY_GRID_SPACING * (cols - 1)) / cols).coerceAtLeast(100.dp)
    return LibraryGridSpec(columns = cols, itemWidth = itemWidth)
}

@Composable
fun PillTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isPassword: Boolean = false,
    container: Color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f),
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val textColor = MaterialTheme.colorScheme.onSurface
    val hintColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(
            color = if (enabled) textColor else textColor.copy(alpha = 0.5f),
            fontSize = 15.sp,
        ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(container)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        decorationBox = { inner ->
            Box(contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                        color = hintColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                inner()
            }
        },
    )
}

@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit = {},
    focusRequester: FocusRequester? = null,
    placeholder: String = "Search",
    modifier: Modifier = Modifier,
) {
    val fieldModifier = if (focusRequester != null) {
        modifier.focusRequester(focusRequester)
    } else {
        modifier
    }
    PillTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = placeholder,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
        modifier = fieldModifier,
    )
}

@Composable
fun PillSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    disabled: Set<Int> = emptySet(),
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val trackColor = if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.06f)
    val thumbColor = if (isDark) Color.White.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(trackColor)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEachIndexed { index, label ->
            val isSelected = index == selectedIndex
            val itemEnabled = enabled && index !in disabled
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (isSelected) thumbColor else Color.Transparent)
                    .clickable(enabled = itemEnabled) { onSelect(index) }
                    .padding(vertical = 8.dp, horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        fontSize = 13.sp,
                    ),
                    color = when {
                        !itemEnabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                        isSelected -> MaterialTheme.colorScheme.onSurface
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
