package org.jetbrains.compose.resources

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter

@JvmInline
value class DrawableResource(@DrawableRes val resId: Int)

@JvmInline
value class StringResource(@StringRes val resId: Int)

@Composable
fun painterResource(resource: DrawableResource): Painter =
    androidx.compose.ui.res.painterResource(id = resource.resId)

@Composable
fun stringResource(resource: StringResource): String =
    androidx.compose.ui.res.stringResource(id = resource.resId)

@Composable
fun stringResource(resource: StringResource, vararg formatArgs: Any): String =
    androidx.compose.ui.res.stringResource(id = resource.resId, formatArgs = formatArgs)
