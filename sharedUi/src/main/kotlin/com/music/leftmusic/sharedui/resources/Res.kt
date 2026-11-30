package com.music.leftmusic.sharedui.resources

import com.music.leftmusic.sharedui.R
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

object Res {
    object drawable
    object string
}

val Res.drawable.spotify_logo: DrawableResource
    get() = DrawableResource(R.drawable.spotify_logo)

val Res.drawable.ic_google_g: DrawableResource
    get() = DrawableResource(R.drawable.ic_google_g)

val Res.drawable.ic_logo: DrawableResource
    get() = DrawableResource(R.drawable.ic_logo)

val Res.drawable.ic_dolby_atmos: DrawableResource
    get() = DrawableResource(R.drawable.ic_dolby_atmos)

val Res.drawable.ic_lossless: DrawableResource
    get() = DrawableResource(R.drawable.ic_lossless)

val Res.drawable.ic_output_buds: DrawableResource
    get() = DrawableResource(R.drawable.ic_output_buds)

val Res.drawable.ic_output_speaker: DrawableResource
    get() = DrawableResource(R.drawable.ic_output_speaker)

val Res.drawable.ic_player_play: DrawableResource
    get() = DrawableResource(R.drawable.ic_player_play)

val Res.drawable.ic_player_pause: DrawableResource
    get() = DrawableResource(R.drawable.ic_player_pause)

val Res.drawable.ic_player_next: DrawableResource
    get() = DrawableResource(R.drawable.ic_player_next)

val Res.drawable.ic_player_previous: DrawableResource
    get() = DrawableResource(R.drawable.ic_player_previous)

val Res.string.search_hint: StringResource
    get() = StringResource(R.string.sharedui_search_hint)

val Res.string.search_addons_hint: StringResource
    get() = StringResource(R.string.sharedui_search_addons_hint)

val Res.string.search_library_hint: StringResource
    get() = StringResource(R.string.sharedui_search_library_hint)
