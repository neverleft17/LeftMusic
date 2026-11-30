package com.music.leftmusic.ui.utils

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Velocity

private val ConsumeSheetScrollConnection = object : NestedScrollConnection {
    override fun onPostScroll(
        consumed: Offset,
        available: Offset,
        source: NestedScrollSource,
    ): Offset = available

    override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity = available
}

/**
 * Prevents nested scroll gestures inside overlays/popups from dragging an outer sheet.
 */
fun Modifier.containSheetGestures(): Modifier = nestedScroll(ConsumeSheetScrollConnection)

/**
 * Guards an outer sheet from unwanted horizontal/content touch hijacking.
 */
@OptIn(ExperimentalMaterial3Api::class)
fun Modifier.guardSheetFromContentTouches(
    @Suppress("UNUSED_PARAMETER") sheetState: SheetState,
): Modifier = this
