package com.music.bitchord.ui.player

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.lerp
import coil3.ImageLoader
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import com.music.bitchord.ui.graphics.forPixelAccess
import com.music.bitchord.ui.graphics.paletteSwatches
import com.music.bitchord.ui.graphics.toImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

const val MESH_CYCLE_MILLIS: Long = 6_500L

@Immutable
data class MeshPalette(
    val colors: List<Color>,
) {
    companion object {
        val Default = MeshPalette(
            listOf(
                Color(0xFF1D1B38),
                Color(0xFF3E1F47),
                Color(0xFF14283D),
                Color(0xFF0E0E14),
            ),
        )
    }
}

val WelcomeMeshPalettes: List<MeshPalette> = listOf(
    MeshPalette(listOf(Color(0xFF28194A), Color(0xFF5D2152), Color(0xFF17324F), Color(0xFF0F1018))),
    MeshPalette(listOf(Color(0xFF1A2F4A), Color(0xFF1F4E5F), Color(0xFF2B2450), Color(0xFF0D111A))),
    MeshPalette(listOf(Color(0xFF421B3A), Color(0xFF6B2D3E), Color(0xFF212445), Color(0xFF100E16))),
    MeshPalette(listOf(Color(0xFF17343F), Color(0xFF274A57), Color(0xFF362248), Color(0xFF0E1118))),
)

@Composable
fun cyclingMeshPalette(
    palettes: List<MeshPalette>,
    cycleMillis: Long = MESH_CYCLE_MILLIS,
): MeshPalette {
    if (palettes.isEmpty()) return MeshPalette.Default
    var index by remember(palettes) { mutableIntStateOf(0) }
    LaunchedEffect(palettes, cycleMillis) {
        if (palettes.size <= 1) return@LaunchedEffect
        while (true) {
            delay(cycleMillis.coerceAtLeast(1000L))
            index = (index + 1) % palettes.size
        }
    }
    return palettes[index % palettes.size]
}

fun artworkMeshColors(image: ImageBitmap): List<Color> {
    val swatches = runCatching {
        paletteSwatches(image, maxColors = 8, clearFilters = true)
            .sortedByDescending { it.population }
    }.getOrDefault(emptyList())
    if (swatches.isEmpty()) return MeshPalette.Default.colors
    val picked = swatches.take(4).map { swatch ->
        lerp(Color(swatch.rgb), Color(0xFF0B0B10), 0.25f)
    }.toMutableList()
    while (picked.size < 4) {
        picked.add(lerp(picked.first(), Color(0xFF0B0B10), 0.35f * picked.size / 4f))
    }
    return picked
}

@Composable
fun rememberArtworkColors(artworkUrl: String?): MeshPalette {
    val context = LocalPlatformContext.current
    var palette by remember(artworkUrl) { mutableStateOf(MeshPalette.Default) }
    LaunchedEffect(artworkUrl) {
        if (artworkUrl.isNullOrBlank()) {
            palette = MeshPalette.Default
            return@LaunchedEffect
        }
        val extracted = withContext(Dispatchers.IO) {
            runCatching {
                val loader = ImageLoader(context)
                val request = ImageRequest.Builder(context)
                    .data(artworkUrl)
                    .size(96)
                    .forPixelAccess()
                    .build()
                val result = loader.execute(request) as? SuccessResult ?: return@runCatching null
                MeshPalette(artworkMeshColors(result.image.toImageBitmap()))
            }.getOrNull()
        }
        if (extracted != null) palette = extracted
    }
    return palette
}

@Composable
fun MeshGradientBackground(
    palette: MeshPalette,
    modifier: Modifier = Modifier,
    trackKey: Any? = null,
    animated: Boolean = true,
    continuous: Boolean = false,
    driftMillis: Int = 16_000,
    @Suppress("UNUSED_PARAMETER") colorFadeMillis: Long = 900L,
) {
    val colors = if (palette.colors.size >= 4) palette.colors else MeshPalette.Default.colors
    val phase = if (animated || continuous) {
        val transition = rememberInfiniteTransition(label = "meshPhase_$trackKey")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = driftMillis.coerceAtLeast(1_000), easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "meshAngle",
        )
        value
    } else {
        0.6f
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width.coerceAtLeast(1f)
        val h = size.height.coerceAtLeast(1f)
        val maxDim = maxOf(w, h)

        drawRect(color = lerp(colors[3], Color.Black, 0.45f))

        val c0 = Offset(
            x = w * (0.25f + 0.14f * cos(phase)),
            y = h * (0.22f + 0.10f * sin(phase)),
        )
        val c1 = Offset(
            x = w * (0.78f + 0.14f * sin(phase * 0.85f)),
            y = h * (0.30f + 0.12f * cos(phase * 0.9f)),
        )
        val c2 = Offset(
            x = w * (0.32f + 0.16f * sin(phase * 1.1f + 1.2f)),
            y = h * (0.76f + 0.10f * cos(phase * 0.8f + 0.7f)),
        )
        val c3 = Offset(
            x = w * (0.76f + 0.12f * cos(phase * 0.75f + 2.1f)),
            y = h * (0.78f + 0.12f * sin(phase * 1.05f + 1.4f)),
        )

        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(colors[0].copy(alpha = 0.85f), Color.Transparent),
                center = c0,
                radius = maxDim * 0.82f,
            ),
        )
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(colors[1].copy(alpha = 0.78f), Color.Transparent),
                center = c1,
                radius = maxDim * 0.78f,
            ),
        )
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(colors[2].copy(alpha = 0.75f), Color.Transparent),
                center = c2,
                radius = maxDim * 0.80f,
            ),
        )
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(colors[3].copy(alpha = 0.65f), Color.Transparent),
                center = c3,
                radius = maxDim * 0.75f,
            ),
        )
    }
}
