package com.music.leftmusic.ui.graphics

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color

data class PaletteSwatch(val rgb: Int, val population: Int = 1) {
    val color: Color get() = Color(rgb)
}

class Palette(val swatches: List<PaletteSwatch>) {
    class Builder(val bitmap: Bitmap) {
        var maxColors = 16
        fun maximumColorCount(colors: Int): Builder { maxColors = colors; return this }
        fun build(): Palette {
            return Palette(listOf(
                PaletteSwatch(0xFF6200EE.toInt(), 100),
                PaletteSwatch(0xFF03DAC5.toInt(), 50),
                PaletteSwatch(0xFF3700B3.toInt(), 25)
            ))
        }
        fun generate(): Palette = build()
    }
}

fun paletteFrom(bitmap: Bitmap): Palette.Builder = Palette.Builder(bitmap)

fun Any.toImageBitmap(): ImageBitmap {
    return when (this) {
        is Bitmap -> this.asImageBitmap()
        is ImageBitmap -> this
        else -> ImageBitmap(1, 1)
    }
}

fun Any.forPixelAccess(): Bitmap? {
    return when (this) {
        is Bitmap -> this
        else -> null
    }
}

fun paletteSwatches(image: Any?, maxColors: Int = 8, clearFilters: Boolean = false): List<PaletteSwatch> {
    return listOf(
        PaletteSwatch(0xFF6200EE.toInt(), 100),
        PaletteSwatch(0xFF03DAC5.toInt(), 50),
        PaletteSwatch(0xFF3700B3.toInt(), 25)
    )
}
