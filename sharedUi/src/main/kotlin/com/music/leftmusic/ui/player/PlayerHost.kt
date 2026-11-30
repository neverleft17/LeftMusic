package com.music.leftmusic.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.music.leftmusic.data.canvas.CanvasArtwork
import com.music.leftmusic.data.listentogether.PartyMember
import com.music.leftmusic.data.lyrics.LyricLine
import com.music.leftmusic.data.lyrics.LyricsSource
import com.music.leftmusic.data.model.Song
import com.music.leftmusic.data.settings.AudioQuality
import com.music.leftmusic.data.settings.LastPlayerScreen
import com.music.leftmusic.data.settings.MixBlend
import com.music.leftmusic.data.settings.MixTransitionView
import com.music.leftmusic.data.settings.PlayerTheme
import com.music.leftmusic.data.settings.SmartAnalysis
import com.music.leftmusic.data.settings.TransitionWindow
import com.music.leftmusic.playback.AutoMixVisualState
import com.music.leftmusic.ui.components.LocalDisableGlassAndBlur
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

enum class QueueBulkAction {
    PLAYLIST,
    DOWNLOAD,
}

object MixViewRequest {
    var open by mutableStateOf(false)
}

@Immutable
data class AutoMixArtworkPreferences(
    val artTransition: Boolean = false,
    val miniPlayerTransition: Boolean = false,
    val skipArtworkThrough: Long = 0L,
    val skipMiniThrough: Long = 0L,
) {
    fun allows(smartFadeEnabled: Boolean, generation: Long, mini: Boolean = false): Boolean {
        if (!smartFadeEnabled) return false
        return if (mini) {
            miniPlayerTransition && generation > skipMiniThrough
        } else {
            artTransition && generation > skipArtworkThrough
        }
    }
}

enum class CanvasContentMode {
    CROP,
    FIT_PORTRAIT,
}

@Immutable
data class CanvasStillRevealTarget(
    val bounds: IntSize,
    val bottomFade: Float = 0f,
    val presentationAlpha: () -> Float = { 1f },
)

@Immutable
data class CanvasOrganicReveal(
    val generation: Long,
    val progress: () -> Float,
    val allowSpatialMask: Boolean = true,
    val outgoingStill: CanvasStillRevealTarget? = null,
)

@Immutable
data class CanvasVideoSpec(
    val canvas: CanvasArtwork,
    val isPlaying: Boolean,
    val contentMode: CanvasContentMode = CanvasContentMode.CROP,
    val alignPortraitTop: Boolean = false,
    val onAspectRatioChanged: (Float) -> Unit = {},
    val portraitRevealBounds: IntSize = IntSize.Zero,
    val presentationAlpha: () -> Float = { 1f },
    val organicReveal: CanvasOrganicReveal? = null,
    val onRenderedChanged: (Boolean) -> Unit = {},
    val onFrameCaptured: (ImageBitmap) -> Unit = {},
    val refreshFrameEveryMs: Long? = null,
    val frameCapturePx: Int = 96,
    val onCoverChanged: (Float) -> Unit = {},
    val bottomFade: Float = 0f,
    val bottomFadeEndPx: Float? = null,
    val pausedForTransition: Boolean = false,
    val resumeDelayMs: Long = 0L,
    val startPositionMs: Long = 0L,
    val revealInstantly: Boolean = false,
    val captureStill: Boolean = false,
    val onStillCaptured: (ImageBitmap?, Long) -> Unit = { _, _ -> },
    val onResumed: () -> Unit = {},
    val nowPlaying: Boolean = false,
)

@Immutable
data class MusicVideoQualityUi(
    val heights: List<Int> = emptyList(),
    val held: Int? = null,
    val activeHeight: Int? = null,
)

interface SystemVolume {
    val level: StateFlow<Float>
    fun set(level: Float)
    fun refresh()
}

enum class AudioOutputKind {
    PHONE,
    WIRED,
    USB,
    BLUETOOTH,
    HDMI,
    OTHER,
}

enum class BluetoothForm {
    UNKNOWN,
    BUDS,
    HEADPHONES,
    SPEAKER,
    CAR,
}

@Immutable
data class AudioOutputDevice(
    val id: Int?,
    val name: String,
    val kind: AudioOutputKind,
    val isActive: Boolean,
    val form: BluetoothForm = BluetoothForm.UNKNOWN,
)

@Immutable
data class WatchOutputUi(
    val available: Boolean = false,
    val name: String? = null,
    val active: Boolean = false,
)

@Immutable
data class OutputFormatUi(
    val summary: String = "",
    val bitPerfect: Boolean = false,
    val dacLimited: Boolean = false,
)

@Immutable
data class PartyUi(
    val inParty: Boolean = false,
    val controlsLocked: Boolean = false,
    val members: List<PartyMember> = emptyList(),
    val you: PartyMember? = null,
    val code: String? = null,
)

sealed interface LyricsTranslationResult {
    data class Translated(val lines: List<LyricLine>) : LyricsTranslationResult
    data class SameLanguage(val language: String) : LyricsTranslationResult
    data object Unavailable : LyricsTranslationResult
}

sealed interface LyricsRomanizationResult {
    data class Romanized(val lines: List<LyricLine>) : LyricsRomanizationResult
    data object AlreadyRomanized : LyricsRomanizationResult
    data object Unavailable : LyricsRomanizationResult
}

@Immutable
data class CastUi(
    val supported: Boolean = false,
    val connectedName: String? = null,
    val connecting: Boolean = false,
)

interface PlayerFrost {
    @Composable
    fun Modifier.frostSource(): Modifier
    fun capture()
    fun release()
    fun Modifier.frostPanel(shape: Shape, fill: Color): Modifier
}

val LocalPlayerFrost = compositionLocalOf<PlayerFrost?> { null }

@Immutable
data class LyricsShareLine(
    val text: String,
    val subText: String? = null,
    val isGap: Boolean = false,
    val startMs: Long? = null,
    val endMs: Long? = null,
    val timing: LyricLine? = null,
)

@Immutable
data class LyricsShareRequest(
    val song: Song,
    val artworkUrl: String?,
    val lines: List<LyricsShareLine>,
    val backdrop: ImageBitmap? = null,
)

interface PlayerSettingsSource {
    val animatedCanvas: StateFlow<Boolean>
    val audioQualityCellular: StateFlow<AudioQuality>
    val audioQualityWifi: StateFlow<AudioQuality>
    val canvasOverCellular: StateFlow<Boolean>
    val fullBleedArtwork: StateFlow<Boolean>
    val showTotalDuration: StateFlow<Boolean>
    val hideSongStatus: StateFlow<Boolean>
    val hideLyricsPreview: StateFlow<Boolean>
    val showQueueHistory: StateFlow<Boolean>
    val hideVolumeBar: StateFlow<Boolean>
    val hideStatusBar: StateFlow<Boolean>
    val lastPlayerScreen: StateFlow<LastPlayerScreen>
    val playerTheme: StateFlow<PlayerTheme>
    val lyricsBlur: StateFlow<Boolean>
    val lyricsOffsetMs: StateFlow<Int>
    val lyricsSourceOrder: StateFlow<List<LyricsSource>>
    val meteredConnection: StateFlow<Boolean?>
    val streamCeilingOverride: StateFlow<AudioQuality?>
    val preferUsbDac: StateFlow<Boolean>
    val disableSpotifyCanvas: StateFlow<Boolean>
    val prioritizeSpotifyCanvas: StateFlow<Boolean>
    val reduceAnimation: StateFlow<Boolean>
    val reduceDynamicBlur: StateFlow<Boolean>
    val disableBlendEffects: StateFlow<Boolean>
    val showNerdStats: StateFlow<Boolean>
    val showBestPart: StateFlow<Boolean>
    val showListenTogetherButton: StateFlow<Boolean>
    val smartAnalysis: StateFlow<SmartAnalysis>
    val automixDetail: StateFlow<String?>
    val smartFadeEnabled: StateFlow<Boolean>
    val autoMixArtwork: StateFlow<AutoMixArtworkPreferences>
    val smartMixInProgress: StateFlow<Boolean>
    val smartMixBlend: StateFlow<MixBlend?>
    val smartMixView: StateFlow<MixTransitionView?>
    val smartMixProgress: StateFlow<Float>
    val smartMixPreview: StateFlow<MixTransitionView?>
    val smartTransitionWindow: StateFlow<TransitionWindow?>
    val spotifyCanvasAutoHide: StateFlow<Boolean>
    val syncedLyrics: StateFlow<Boolean>
    val translationLanguage: StateFlow<String>
    val versionAlignmentInProgress: StateFlow<Boolean>

    fun setLastPlayerScreen(value: LastPlayerScreen)
    fun setLyricsOffsetMs(value: Int)
    fun setMixViewOpen(open: Boolean)
}

interface PlayerHost {
    val autoMixVisualState: StateFlow<AutoMixVisualState?>
    fun onAutoMixScrubIntent() {}

    @Composable
    fun autoMixIncomingReveal(
        eased: () -> Float,
        reducedMotion: () -> Boolean,
        generation: Long,
        blur: Boolean,
    ): Modifier = Modifier

    val supportsAutoMixCanvas: Boolean get() = false

    val settings: PlayerSettingsSource

    fun cachedCanvas(song: Song): CanvasArtwork? = null
    suspend fun canvasFor(song: Song): CanvasArtwork? = null
    suspend fun bestPartMs(song: Song): Long? = null

    @Composable
    fun CanvasVideo(spec: CanvasVideoSpec, modifier: Modifier) {}

    val musicVideoSupported: Boolean get() = false

    @Composable
    fun MusicVideo(
        videoId: String,
        fit: Boolean,
        onRenderedChanged: (Boolean) -> Unit,
        modifier: Modifier,
    ) {}

    fun showsMusicVideoPicture(videoId: String): Boolean = false
    val musicVideoAspect: StateFlow<Float>
    val musicVideoQuality: StateFlow<MusicVideoQualityUi>
    fun setMusicVideoQuality(height: Int?) {}

    @Composable
    fun rememberRemoteArtworkUrl(song: Song?): String? = song?.thumbnailUrl

    val volume: SystemVolume

    @Composable
    fun rememberAudioOutputs(): List<AudioOutputDevice> = emptyList()

    @Composable
    fun rememberOutputPicker(onOpen: () -> Unit): () -> Unit = onOpen

    fun selectAudioOutput(id: Int?) {}

    val watchOutput: StateFlow<WatchOutputUi>
    fun refreshWatchOutput() {}
    fun selectWatchOutput() {}

    val outputFormat: StateFlow<OutputFormatUi>
    val party: StateFlow<PartyUi>

    suspend fun translateLyrics(
        trackId: String,
        lines: List<LyricLine>,
        targetLanguageTag: String,
    ): LyricsTranslationResult = LyricsTranslationResult.Unavailable

    suspend fun romanizeLyrics(
        trackId: String,
        lines: List<LyricLine>,
        targetLanguageTag: String,
    ): LyricsRomanizationResult = LyricsRomanizationResult.Unavailable

    fun showMessage(message: String) {}

    val castState: StateFlow<CastUi>

    @Composable
    fun CastDialog(hazeState: HazeState, onDismiss: () -> Unit) {}

    @Composable
    fun AudioPipelineDialog(hazeState: HazeState, isPlaying: Boolean, onDismiss: () -> Unit) {}

    @Composable
    fun rememberPlayerFrost(): PlayerFrost? = null

    val lyricsShareAvailable: Boolean get() = false

    @Composable
    fun LyricsShareSheet(
        hazeState: HazeState,
        request: LyricsShareRequest,
        onDismiss: () -> Unit,
    ) {}
}

private object NoopSystemVolume : SystemVolume {
    override val level: StateFlow<Float> = MutableStateFlow(0.5f)
    override fun set(level: Float) {}
    override fun refresh() {}
}

private object NoopPlayerSettings : PlayerSettingsSource {
    override val animatedCanvas = MutableStateFlow(true)
    override val audioQualityCellular = MutableStateFlow(AudioQuality.HIGH)
    override val audioQualityWifi = MutableStateFlow(AudioQuality.LOSSLESS)
    override val canvasOverCellular = MutableStateFlow(false)
    override val fullBleedArtwork = MutableStateFlow(true)
    override val showTotalDuration = MutableStateFlow(false)
    override val hideSongStatus = MutableStateFlow(false)
    override val hideLyricsPreview = MutableStateFlow(false)
    override val showQueueHistory = MutableStateFlow(false)
    override val hideVolumeBar = MutableStateFlow(false)
    override val hideStatusBar = MutableStateFlow(false)
    override val lastPlayerScreen = MutableStateFlow(LastPlayerScreen.MAIN)
    override val playerTheme = MutableStateFlow(PlayerTheme.DEFAULT)
    override val lyricsBlur = MutableStateFlow(true)
    override val lyricsOffsetMs = MutableStateFlow(0)
    override val lyricsSourceOrder = MutableStateFlow(LyricsSource.offered)
    override val meteredConnection = MutableStateFlow<Boolean?>(null)
    override val streamCeilingOverride = MutableStateFlow<AudioQuality?>(null)
    override val preferUsbDac = MutableStateFlow(false)
    override val disableSpotifyCanvas = MutableStateFlow(false)
    override val prioritizeSpotifyCanvas = MutableStateFlow(false)
    override val reduceAnimation = MutableStateFlow(false)
    override val reduceDynamicBlur = MutableStateFlow(false)
    override val disableBlendEffects = MutableStateFlow(false)
    override val showNerdStats = MutableStateFlow(false)
    override val showBestPart = MutableStateFlow(true)
    override val showListenTogetherButton = MutableStateFlow(false)
    override val smartAnalysis = MutableStateFlow(SmartAnalysis())
    override val automixDetail = MutableStateFlow<String?>(null)
    override val smartFadeEnabled = MutableStateFlow(false)
    override val autoMixArtwork = MutableStateFlow(AutoMixArtworkPreferences())
    override val smartMixInProgress = MutableStateFlow(false)
    override val smartMixBlend = MutableStateFlow<MixBlend?>(null)
    override val smartMixView = MutableStateFlow<MixTransitionView?>(null)
    override val smartMixProgress = MutableStateFlow(0f)
    override val smartMixPreview = MutableStateFlow<MixTransitionView?>(null)
    override val smartTransitionWindow = MutableStateFlow<TransitionWindow?>(null)
    override val spotifyCanvasAutoHide = MutableStateFlow(true)
    override val syncedLyrics = MutableStateFlow(true)
    override val translationLanguage = MutableStateFlow("")
    override val versionAlignmentInProgress = MutableStateFlow(false)
    override fun setLastPlayerScreen(value: LastPlayerScreen) {}
    override fun setLyricsOffsetMs(value: Int) {}
    override fun setMixViewOpen(open: Boolean) {}
}

private object NoopPlayerHost : PlayerHost {
    override val autoMixVisualState = MutableStateFlow<AutoMixVisualState?>(null)
    override val settings: PlayerSettingsSource = NoopPlayerSettings
    override val musicVideoAspect = MutableStateFlow(16f / 9f)
    override val musicVideoQuality = MutableStateFlow(MusicVideoQualityUi())
    override val volume: SystemVolume = NoopSystemVolume
    override val watchOutput = MutableStateFlow(WatchOutputUi())
    override val outputFormat = MutableStateFlow(OutputFormatUi())
    override val party = MutableStateFlow(PartyUi())
    override val castState = MutableStateFlow(CastUi())
}

object PlayerPlatform {
    @Volatile
    var host: PlayerHost = NoopPlayerHost
        private set

    fun install(host: PlayerHost) {
        this.host = host
    }
}

@Composable
fun CanvasArtworkPlayer(
    canvas: CanvasArtwork,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    contentMode: CanvasContentMode = CanvasContentMode.CROP,
    alignPortraitTop: Boolean = false,
    onAspectRatioChanged: (Float) -> Unit = {},
    portraitRevealBounds: IntSize = IntSize.Zero,
    presentationAlpha: () -> Float = { 1f },
    organicReveal: CanvasOrganicReveal? = null,
    onRenderedChanged: (Boolean) -> Unit = {},
    onFrameCaptured: (ImageBitmap) -> Unit = {},
    refreshFrameEveryMs: Long? = null,
    frameCapturePx: Int = 96,
    onCoverChanged: (Float) -> Unit = {},
    bottomFade: Float = 0f,
    bottomFadeEndPx: Float? = null,
    pausedForTransition: Boolean = false,
    resumeDelayMs: Long = 0L,
    startPositionMs: Long = 0L,
    revealInstantly: Boolean = false,
    captureStill: Boolean = false,
    onStillCaptured: (ImageBitmap?, Long) -> Unit = { _, _ -> },
    onResumed: () -> Unit = {},
    nowPlaying: Boolean = false,
) {
    val spec = CanvasVideoSpec(
        canvas = canvas,
        isPlaying = isPlaying,
        contentMode = contentMode,
        alignPortraitTop = alignPortraitTop,
        onAspectRatioChanged = onAspectRatioChanged,
        portraitRevealBounds = portraitRevealBounds,
        presentationAlpha = presentationAlpha,
        organicReveal = organicReveal,
        onRenderedChanged = onRenderedChanged,
        onFrameCaptured = onFrameCaptured,
        refreshFrameEveryMs = refreshFrameEveryMs,
        frameCapturePx = frameCapturePx,
        onCoverChanged = onCoverChanged,
        bottomFade = bottomFade,
        bottomFadeEndPx = bottomFadeEndPx,
        pausedForTransition = pausedForTransition,
        resumeDelayMs = resumeDelayMs,
        startPositionMs = startPositionMs,
        revealInstantly = revealInstantly,
        captureStill = captureStill,
        onStillCaptured = onStillCaptured,
        onResumed = onResumed,
        nowPlaying = nowPlaying,
    )
    PlayerPlatform.host.CanvasVideo(spec, modifier)
}

fun fullBleedArtworkAvailable(windowWidth: Dp): Boolean = windowWidth < 600.dp

fun edgeScrollSpeed(
    top: Float,
    bottom: Float,
    viewportStart: Int,
    viewportEnd: Int,
    zone: Float,
    speed: Float,
): Float {
    if (zone <= 0f || speed <= 0f) return 0f
    val topDist = top - viewportStart
    if (topDist < zone) {
        val frac = ((zone - topDist) / zone).coerceIn(0f, 1f)
        return -speed * frac
    }
    val bottomDist = viewportEnd - bottom
    if (bottomDist < zone) {
        val frac = ((zone - bottomDist) / zone).coerceIn(0f, 1f)
        return speed * frac
    }
    return 0f
}

fun Modifier.additiveChrome(enabled: Boolean): Modifier =
    if (enabled) {
        graphicsLayer {
            compositingStrategy = CompositingStrategy.Offscreen
            blendMode = BlendMode.Plus
        }
    } else {
        this
    }

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
fun Modifier.playerBarSurface(
    shape: Shape = RoundedCornerShape(16.dp),
    hazeState: HazeState,
): Modifier = if (LocalDisableGlassAndBlur.current) {
    clip(shape).background(Color(0xFF282828))
} else {
    clip(shape)
        .hazeEffect(
            state = hazeState,
            style = HazeMaterials.thin(Color(0xFF1C1C1E)),
        )
        .background(Color(0xFF1C1C1E).copy(alpha = 0.72f))
}
