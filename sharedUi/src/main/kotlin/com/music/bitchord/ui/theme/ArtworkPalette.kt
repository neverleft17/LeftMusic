package com.music.bitchord.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import coil3.ImageLoader
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import com.music.bitchord.ui.graphics.forPixelAccess
import com.music.bitchord.ui.graphics.paletteSwatches
import com.music.bitchord.ui.graphics.toImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Immutable
data class ArtworkKeyColors(
    val background: Color,
    val accent: Color,
)

@Immutable
data class ArtworkPalette(
    val background: Color,
    val wash: Color,
    val elevated: Color,
    val accent: Color,
    val onBackground: Color,
    val onBackgroundVariant: Color,
    val divider: Color,
)

@Composable
fun rememberArtworkPalette(
    imageUrl: String?,
    keyColors: ArtworkKeyColors? = null,
): ArtworkPalette {
    val scheme = MaterialTheme.colorScheme
    val isDark = scheme.background.luminance() < 0.5f
    val defaultPalette = remember(scheme) {
        ArtworkPalette(
            background = scheme.background,
            wash = scheme.surfaceVariant,
            elevated = scheme.surfaceContainerHigh,
            accent = scheme.primary,
            onBackground = scheme.onBackground,
            onBackgroundVariant = scheme.onSurfaceVariant,
            divider = scheme.outlineVariant.copy(alpha = 0.45f),
        )
    }

    val context = LocalPlatformContext.current
    var extracted by remember(imageUrl, keyColors, isDark) {
        mutableStateOf(
            keyColors?.let { buildPaletteFromKeys(it, defaultPalette, isDark) },
        )
    }

    LaunchedEffect(imageUrl, keyColors, isDark) {
        if (keyColors != null) {
            extracted = buildPaletteFromKeys(keyColors, defaultPalette, isDark)
            return@LaunchedEffect
        }
        if (imageUrl.isNullOrBlank()) {
            extracted = null
            return@LaunchedEffect
        }
        val sampled = withContext(Dispatchers.IO) {
            runCatching {
                val loader = ImageLoader(context)
                val request = ImageRequest.Builder(context)
                    .data(imageUrl)
                    .size(96)
                    .forPixelAccess()
                    .build()
                val result = loader.execute(request) as? SuccessResult ?: return@runCatching null
                val bitmap = result.image.toImageBitmap()
                val swatches = paletteSwatches(bitmap, maxColors = 8, clearFilters = false)
                    .sortedByDescending { it.population }
                val primary = swatches.firstOrNull()?.let { Color(it.rgb) } ?: return@runCatching null
                val accent = swatches.drop(1).firstOrNull()?.let { Color(it.rgb) } ?: primary
                ArtworkKeyColors(background = primary, accent = accent)
            }.getOrNull()
        }
        extracted = sampled?.let { buildPaletteFromKeys(it, defaultPalette, isDark) }
    }

    val target = extracted ?: defaultPalette
    val animSpec = tween<Color>(durationMillis = 360)
    val bg by animateColorAsState(target.background, animSpec, label = "artBg")
    val wash by animateColorAsState(target.wash, animSpec, label = "artWash")
    val elevated by animateColorAsState(target.elevated, animSpec, label = "artElev")
    val accent by animateColorAsState(target.accent, animSpec, label = "artAccent")
    val onBg by animateColorAsState(target.onBackground, animSpec, label = "artOnBg")
    val onBgVar by animateColorAsState(target.onBackgroundVariant, animSpec, label = "artOnBgVar")
    val divider by animateColorAsState(target.divider, animSpec, label = "artDiv")

    return ArtworkPalette(
        background = bg,
        wash = wash,
        elevated = elevated,
        accent = accent,
        onBackground = onBg,
        onBackgroundVariant = onBgVar,
        divider = divider,
    )
}

private fun buildPaletteFromKeys(
    keys: ArtworkKeyColors,
    fallback: ArtworkPalette,
    isDark: Boolean,
): ArtworkPalette {
    val baseBg = if (isDark) {
        lerp(Color(0xFF0E0E11), keys.background, 0.28f)
    } else {
        lerp(Color(0xFFF6F6F9), keys.background, 0.14f)
    }
    val wash = if (isDark) {
        lerp(baseBg, keys.background, 0.42f)
    } else {
        lerp(baseBg, keys.background, 0.28f)
    }
    val elevated = if (isDark) {
        lerp(baseBg, Color.White, 0.08f)
    } else {
        lerp(baseBg, Color.Black, 0.05f)
    }
    val accent = if (isDark) {
        if (keys.accent.luminance() < 0.22f) lerp(keys.accent, Color.White, 0.45f) else keys.accent
    } else {
        if (keys.accent.luminance() > 0.65f) lerp(keys.accent, Color.Black, 0.35f) else keys.accent
    }
    val onBg = if (isDark) Color.White else fallback.onBackground
    val onBgVar = if (isDark) Color.White.copy(alpha = 0.68f) else fallback.onBackgroundVariant
    val divider = if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.10f)
    return ArtworkPalette(
        background = baseBg,
        wash = wash,
        elevated = elevated,
        accent = accent,
        onBackground = onBg,
        onBackgroundVariant = onBgVar,
        divider = divider,
    )
}
