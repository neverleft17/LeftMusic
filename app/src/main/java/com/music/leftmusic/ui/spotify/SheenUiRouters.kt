package com.music.leftmusic.ui.spotify

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.music.leftmusic.data.lyrics.LyricLine
import com.music.leftmusic.data.lyrics.LyricsSource
import com.music.leftmusic.data.model.Account
import com.music.leftmusic.data.model.BrowseItem
import com.music.leftmusic.data.model.DetailPage
import com.music.leftmusic.data.model.HomeShelf
import com.music.leftmusic.data.model.LibraryPage
import com.music.leftmusic.data.model.LibraryState
import com.music.leftmusic.data.model.LikeStatus
import com.music.leftmusic.data.model.MoodGenre
import com.music.leftmusic.data.model.MoodGenreSection
import com.music.leftmusic.data.model.QueueEntryIdentity
import com.music.leftmusic.data.model.SearchFilter
import com.music.leftmusic.data.model.SearchHistoryEntity
import com.music.leftmusic.data.model.SearchResult
import com.music.leftmusic.data.model.ShelfItem
import com.music.leftmusic.data.model.Song
import com.music.leftmusic.data.model.TopPick
import com.music.leftmusic.data.model.TopPickMood
import com.music.leftmusic.data.model.UiState
import com.music.leftmusic.data.settings.SongSort
import com.music.leftmusic.playback.PlaybackPosition
import com.music.leftmusic.ui.LyricsProviderState
import com.music.leftmusic.ui.SearchSource
import com.music.leftmusic.ui.components.BottomTab
import com.music.leftmusic.ui.components.FLOATING_BAR_MAX_WIDTH
import com.music.leftmusic.ui.components.FloatingBottomBar
import com.music.leftmusic.ui.components.GlassNavBar
import com.music.leftmusic.ui.components.MiniPlayer
import com.music.leftmusic.ui.components.MiniPlayerPull
import com.music.leftmusic.ui.components.QueueActionNotice
import com.music.leftmusic.ui.components.QueueActionNoticeHost
import com.music.leftmusic.ui.components.floatingtabbar.FloatingTabBarScrollConnection
import com.music.leftmusic.ui.player.NowPlayingScreen
import com.music.leftmusic.ui.player.PlayerDock
import com.music.leftmusic.ui.player.QueueBulkAction
import com.music.leftmusic.ui.screens.DetailScreen
import com.music.leftmusic.ui.screens.HomeScreen
import com.music.leftmusic.ui.screens.LibraryLink
import com.music.leftmusic.ui.screens.LibraryScreen
import com.music.leftmusic.ui.screens.LocalFolder
import com.music.leftmusic.ui.screens.MoodGenrePlaylistsScreen
import com.music.leftmusic.ui.screens.ReplayYearBadge
import com.music.leftmusic.ui.screens.SearchScreen
import com.music.leftmusic.ui.theme.ArtworkPalette
import dev.chrisbanes.haze.HazeState

@Composable
fun SheenNowPlayingRouter(
    isSpotify: Boolean,
    song: Song,
    playedBy: String?,
    accountName: String?,
    windowWidth: Dp,
    windowHeight: Dp,
    menuOpen: () -> Boolean,
    onLiveCanvasChanged: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    isPlaying: Boolean,
    isLoading: Boolean,
    position: PlaybackPosition,
    durationMs: Long,
    audioVersionSwitching: Boolean,
    qualityUpgraded: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    previousRestarts: () -> Boolean,
    currentPlaybackSong: () -> Song?,
    onBlockedControl: () -> Unit,
    onSeekFraction: (Float) -> Unit,
    onSeek: (Long) -> Unit,
    queue: List<Song>,
    queueIndex: Int,
    hasPrevious: Boolean,
    hasNext: Boolean,
    repeatMode: Int,
    shuffleEnabled: Boolean,
    autoplayEnabled: Boolean,
    signedIn: Boolean,
    likeStatus: LikeStatus?,
    onToggleLike: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleAutoplay: () -> Unit,
    onJumpTo: (Int) -> Unit,
    onRemoveFromQueue: (Int) -> Unit,
    onQueueSwipeToQueue: suspend (Int, Song) -> Boolean,
    onQueueBulkAction: suspend (List<Song>, QueueBulkAction) -> Boolean,
    onQueueRemoveEntries: suspend (List<QueueEntryIdentity>) -> Unit,
    onQueueAddAllToPlaylist: (List<Song>) -> Unit,
    queueUndoNotice: @Composable (HazeState) -> Unit,
    onMoveInQueue: (Int, Int) -> Unit,
    onQueueDragActiveChange: (Boolean) -> Unit,
    onQueueSongMenu: (Int, Song) -> Unit,
    onOpenMenu: () -> Unit,
    onOpenAlbum: (String) -> Unit,
    onOpenArtist: (String?, String) -> Unit,
    onOpenPlaybackSource: () -> Unit,
    lyrics: List<LyricLine>?,
    lyricsSource: LyricsSource?,
    lyricsProviderStates: Map<LyricsSource, LyricsProviderState>,
    onSelectLyricsProvider: (LyricsSource) -> Unit,
    lyricsUnavailable: Boolean,
    lyricsOffsetOpen: Boolean,
    onDismissLyricsOffset: () -> Unit,
    onListenTogether: () -> Unit,
    onClearQueue: () -> Unit,
) {
    if (isSpotify) {
        SpotifyNowPlayingScreen(
            song = song,
            playedBy = playedBy,
            windowWidth = windowWidth,
            windowHeight = windowHeight,
            menuOpen = menuOpen,
            onLiveCanvasChanged = onLiveCanvasChanged,
            onDismiss = onDismiss,
            isPlaying = isPlaying,
            isLoading = isLoading,
            position = position,
            durationMs = durationMs,
            audioVersionSwitching = audioVersionSwitching,
            onPlayPause = onPlayPause,
            onNext = onNext,
            onPrevious = onPrevious,
            previousRestarts = previousRestarts,
            onBlockedControl = onBlockedControl,
            onSeekFraction = onSeekFraction,
            onSeek = onSeek,
            queue = queue,
            queueIndex = queueIndex,
            hasPrevious = hasPrevious,
            hasNext = hasNext,
            repeatMode = repeatMode,
            shuffleEnabled = shuffleEnabled,
            autoplayEnabled = autoplayEnabled,
            signedIn = signedIn,
            likeStatus = likeStatus,
            onToggleLike = onToggleLike,
            onToggleShuffle = onToggleShuffle,
            onCycleRepeat = onCycleRepeat,
            onToggleAutoplay = onToggleAutoplay,
            onJumpTo = onJumpTo,
            queueUndoNotice = queueUndoNotice,
            onQueueSongMenu = onQueueSongMenu,
            onOpenMenu = onOpenMenu,
            onOpenAlbum = onOpenAlbum,
            onOpenArtist = onOpenArtist,
            onOpenPlaybackSource = onOpenPlaybackSource,
            lyrics = lyrics,
            lyricsSource = lyricsSource,
            lyricsProviderStates = lyricsProviderStates,
            onSelectLyricsProvider = onSelectLyricsProvider,
            lyricsUnavailable = lyricsUnavailable,
            lyricsOffsetOpen = lyricsOffsetOpen,
            onDismissLyricsOffset = onDismissLyricsOffset,
            onListenTogether = onListenTogether,
            onClearQueue = onClearQueue,
        )
    } else {
        NowPlayingScreen(
            song = song,
            playedBy = playedBy,
            accountName = accountName,
            windowWidth = windowWidth,
            windowHeight = windowHeight,
            menuOpen = menuOpen,
            onLiveCanvasChanged = onLiveCanvasChanged,
            isPlaying = isPlaying,
            isLoading = isLoading,
            position = position,
            durationMs = durationMs,
            audioVersionSwitching = audioVersionSwitching,
            qualityUpgraded = qualityUpgraded,
            onPlayPause = onPlayPause,
            onNext = onNext,
            onPrevious = onPrevious,
            previousRestarts = previousRestarts,
            currentPlaybackSong = currentPlaybackSong,
            onBlockedControl = onBlockedControl,
            onSeekFraction = onSeekFraction,
            onSeek = onSeek,
            queue = queue,
            queueIndex = queueIndex,
            hasPrevious = hasPrevious,
            hasNext = hasNext,
            repeatMode = repeatMode,
            shuffleEnabled = shuffleEnabled,
            autoplayEnabled = autoplayEnabled,
            signedIn = signedIn,
            likeStatus = likeStatus,
            onToggleLike = onToggleLike,
            onToggleShuffle = onToggleShuffle,
            onCycleRepeat = onCycleRepeat,
            onToggleAutoplay = onToggleAutoplay,
            onJumpTo = onJumpTo,
            onRemoveFromQueue = onRemoveFromQueue,
            onQueueSwipeToQueue = onQueueSwipeToQueue,
            onQueueBulkAction = onQueueBulkAction,
            onQueueRemoveEntries = onQueueRemoveEntries,
            onQueueAddAllToPlaylist = onQueueAddAllToPlaylist,
            queueUndoNotice = queueUndoNotice,
            onMoveInQueue = onMoveInQueue,
            onQueueDragActiveChange = onQueueDragActiveChange,
            onQueueSongMenu = onQueueSongMenu,
            onOpenMenu = onOpenMenu,
            onOpenAlbum = onOpenAlbum,
            onOpenArtist = onOpenArtist,
            onOpenPlaybackSource = onOpenPlaybackSource,
            lyrics = lyrics,
            lyricsSource = lyricsSource,
            lyricsProviderStates = lyricsProviderStates,
            onSelectLyricsProvider = onSelectLyricsProvider,
            lyricsUnavailable = lyricsUnavailable,
            lyricsOffsetOpen = lyricsOffsetOpen,
            onDismissLyricsOffset = onDismissLyricsOffset,
            onListenTogether = onListenTogether,
            onClearQueue = onClearQueue,
        )
    }
}

@Composable
fun SheenDetailRouter(
    isSpotify: Boolean,
    page: DetailPage,
    currentSong: Song?,
    isPlaying: Boolean,
    listState: LazyListState,
    activeShelf: HomeShelf?,
    onActiveShelfChange: (HomeShelf?) -> Unit,
    onBack: () -> Unit,
    onSongClick: (List<Song>, Int) -> Unit,
    onSongLongPress: (Song) -> Unit,
    onSongSwipe: (Song) -> Unit,
    onPlay: (List<Song>) -> Unit,
    onShuffle: (List<Song>) -> Unit,
    onSectionItemClick: (ShelfItem) -> Unit,
    onSectionItemLongPress: ((ShelfItem) -> Unit)?,
    searching: Boolean,
    onSearchingChange: (Boolean) -> Unit,
    onArtistClick: (String, String) -> Unit,
    onAddSuggested: (Song) -> Unit,
    onToggleLibrary: (() -> Unit)?,
    onToggleSubscription: (() -> Unit)?,
    releaseLibrary: Map<String, LibraryState>,
    onLoadReleaseLibrary: ((String) -> Unit)?,
    onToggleReleaseLibrary: ((String) -> Unit)?,
    onOpenSort: (() -> Unit)?,
    onOpenMore: (() -> Unit)?,
    onShareArtist: (() -> Unit)?,
    songSort: SongSort,
    folder: LocalFolder?,
    appleContentPadding: PaddingValues,
    spotifyContentPadding: PaddingValues,
    reorder: (@Composable (ArtworkPalette) -> Unit)?,
) {
    if (isSpotify) {
        SpotifyDetailScreen(
            page = page,
            currentSong = currentSong,
            isPlaying = isPlaying,
            onBack = onBack,
            onSongClick = onSongClick,
            onSongLongPress = onSongLongPress,
            onShuffle = onShuffle,
            onPlay = onPlay,
            onSectionItemClick = onSectionItemClick,
            onSectionItemLongPress = onSectionItemLongPress,
            onArtistClick = onArtistClick,
            onAddSuggested = onAddSuggested,
            onToggleLibrary = onToggleLibrary,
            onToggleSubscription = onToggleSubscription,
            onOpenSort = onOpenSort,
            onOpenMore = onOpenMore,
            onShareArtist = onShareArtist,
            contentPadding = spotifyContentPadding,
            listState = listState,
            activeShelf = activeShelf,
            onActiveShelfChange = onActiveShelfChange,
            songSort = songSort,
            folder = folder,
            reorder = reorder,
        )
    } else {
        DetailScreen(
            page = page,
            currentSong = currentSong,
            isPlaying = isPlaying,
            listState = listState,
            activeShelf = activeShelf,
            onActiveShelfChange = onActiveShelfChange,
            onSongClick = onSongClick,
            onSongLongPress = onSongLongPress,
            onSongSwipe = onSongSwipe,
            onPlay = onPlay,
            onShuffle = onShuffle,
            onSectionItemClick = onSectionItemClick,
            onSectionItemLongPress = onSectionItemLongPress,
            searching = searching,
            onSearchingChange = onSearchingChange,
            onArtistClick = onArtistClick,
            onAddSuggested = onAddSuggested,
            onToggleLibrary = onToggleLibrary,
            onToggleSubscription = onToggleSubscription,
            releaseLibrary = releaseLibrary,
            onLoadReleaseLibrary = onLoadReleaseLibrary,
            onToggleReleaseLibrary = onToggleReleaseLibrary,
            songSort = songSort,
            folder = folder,
            contentPadding = appleContentPadding,
            reorder = reorder,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SheenHomeRouter(
    isSpotify: Boolean,
    account: Account?,
    state: UiState<List<HomeShelf>>,
    listState: LazyListState,
    currentSong: Song?,
    isPlaying: Boolean,
    appleTitle: String,
    signedIn: Boolean,
    onSignIn: () -> Unit,
    onOpenAccount: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHistory: () -> Unit,
    onItemClick: (ShelfItem, String) -> Unit,
    onItemLongPress: (ShelfItem) -> Unit,
    onRetry: () -> Unit,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    pullState: PullToRefreshState,
    appleContentPadding: PaddingValues,
    spotifyContentPadding: PaddingValues,
    onLoadMore: () -> Unit,
    loadingMore: Boolean,
    recentlyPlayedLoading: Boolean,
    topPicks: List<TopPick>?,
    topPicksLoading: Boolean,
    listenerName: String?,
    onTopPickClick: ((TopPick, String) -> Unit)?,
    onMoodClick: ((TopPickMood, String) -> Unit)?,
    onMoodsShowAll: () -> Unit,
    artworkMotion: Boolean,
    replayYear: ReplayYearBadge?,
    onTopPickLongPress: (TopPick) -> Unit,
) {
    if (isSpotify) {
        SpotifyHomeScreen(
            account = account,
            state = state,
            listState = listState,
            currentSong = currentSong,
            isPlaying = isPlaying,
            signedIn = signedIn,
            onSignIn = onSignIn,
            onOpenAccount = onOpenAccount,
            onOpenSettings = onOpenSettings,
            onOpenHistory = onOpenHistory,
            onItemClick = onItemClick,
            onItemLongPress = onItemLongPress,
            onRetry = onRetry,
            refreshing = refreshing,
            onRefresh = onRefresh,
            pullState = pullState,
            contentPadding = spotifyContentPadding,
            onLoadMore = onLoadMore,
            loadingMore = loadingMore,
            recentlyPlayedLoading = recentlyPlayedLoading,
            topPicks = topPicks,
            listenerName = listenerName,
            onTopPickClick = onTopPickClick,
            onMoodClick = onMoodClick,
            onMoodsShowAll = onMoodsShowAll,
            replayYear = replayYear,
            onTopPickLongPress = onTopPickLongPress,
        )
    } else {
        HomeScreen(
            state = state,
            listState = listState,
            currentSong = currentSong,
            isPlaying = isPlaying,
            title = appleTitle,
            signedIn = signedIn,
            onSignIn = onSignIn,
            onItemClick = onItemClick,
            onItemLongPress = onItemLongPress,
            onRetry = onRetry,
            refreshing = refreshing,
            onRefresh = onRefresh,
            pullState = pullState,
            contentPadding = appleContentPadding,
            onLoadMore = onLoadMore,
            loadingMore = loadingMore,
            recentlyPlayedLoading = recentlyPlayedLoading,
            topPicks = topPicks,
            topPicksLoading = topPicksLoading,
            listenerName = listenerName,
            onTopPickClick = onTopPickClick,
            onMoodClick = onMoodClick,
            onMoodsShowAll = onMoodsShowAll,
            artworkMotion = artworkMotion,
            replayYear = replayYear,
            onTopPickLongPress = onTopPickLongPress,
        )
    }
}

@Composable
fun SheenSearchRouter(
    isSpotify: Boolean,
    account: Account?,
    onOpenAccount: () -> Unit,
    selectedMoodGenre: MoodGenre?,
    moodGenreShelves: UiState<List<HomeShelf>>,
    moodGenreListState: LazyListState,
    onMoodGenreItemClick: (MoodGenre, ShelfItem) -> Unit,
    onMoodGenreRetry: (MoodGenre) -> Unit,
    query: String,
    onQueryChange: (String) -> Unit,
    filter: SearchFilter,
    onFilterChange: (SearchFilter) -> Unit,
    searchSource: SearchSource,
    onSearchSourceChange: (SearchSource) -> Unit,
    currentSong: Song?,
    isPlaying: Boolean,
    results: UiState<List<SearchResult>>?,
    loadingMore: Boolean,
    onLoadMore: () -> Unit,
    listState: LazyListState,
    scrollResetTrigger: Int,
    focusRequested: Boolean,
    onFocusHandled: () -> Unit,
    onSongClick: (List<Song>, Int) -> Unit,
    onSongLongPress: (Song) -> Unit,
    onSongSwipe: (Song) -> Unit,
    onTopResultPlay: (Song) -> Unit,
    onTopResultPlaylist: (Song) -> Unit,
    onBrowseClick: (BrowseItem) -> Unit,
    onBrowseLongPress: (BrowseItem) -> Unit,
    history: List<SearchHistoryEntity>,
    suggestions: List<String>,
    typeaheadResults: List<SearchResult>,
    onSubmit: () -> Unit,
    onSuggestionClick: (String) -> Unit,
    onHistoryClick: (SearchHistoryEntity) -> Unit,
    onHistoryRemove: (String) -> Unit,
    onHistoryClear: () -> Unit,
    onTypeaheadLongPress: (Song) -> Unit,
    exploreState: UiState<List<MoodGenreSection>>,
    onCategoryClick: (MoodGenre) -> Unit,
    onMoodClick: (TopPickMood, String) -> Unit,
    appleContentPadding: PaddingValues,
    spotifyContentPadding: PaddingValues,
    appleTopPadding: Dp,
    appleSourceSwitcher: @Composable () -> Unit,
    libraryResults: UiState<List<Song>>?,
    addonResults: UiState<List<Song>>?,
    isBlocked: (Song) -> Boolean,
    onBlockedSongClick: (Song) -> Unit,
    addonHistory: List<String>,
    onAddonHistoryClick: (String) -> Unit,
    onAddonHistoryRemove: (String) -> Unit,
    onAddonHistoryClear: () -> Unit,
    onLibrarySongClick: (List<Song>, Int) -> Unit,
) {
    if (isSpotify) {
        if (selectedMoodGenre != null) {
            MoodGenrePlaylistsScreen(
                title = selectedMoodGenre.title,
                state = moodGenreShelves,
                listState = moodGenreListState,
                onItemClick = { item -> onMoodGenreItemClick(selectedMoodGenre, item) },
                onRetry = { onMoodGenreRetry(selectedMoodGenre) },
                contentPadding = appleContentPadding,
            )
        } else {
            SpotifySearchScreen(
                account = account,
                onOpenAccount = onOpenAccount,
                query = query,
                onQueryChange = onQueryChange,
                filter = filter,
                onFilterChange = onFilterChange,
                searchSource = searchSource,
                onSearchSourceChange = onSearchSourceChange,
                currentSong = currentSong,
                isPlaying = isPlaying,
                results = results,
                loadingMore = loadingMore,
                onLoadMore = onLoadMore,
                listState = listState,
                scrollResetTrigger = scrollResetTrigger,
                focusRequested = focusRequested,
                onFocusHandled = onFocusHandled,
                onSongClick = onSongClick,
                onSongLongPress = onSongLongPress,
                onTopResultPlay = onTopResultPlay,
                onBrowseClick = onBrowseClick,
                onBrowseLongPress = onBrowseLongPress,
                history = history,
                suggestions = suggestions,
                typeaheadResults = typeaheadResults,
                onSubmit = onSubmit,
                onSuggestionClick = onSuggestionClick,
                onHistoryClick = onHistoryClick,
                onHistoryRemove = onHistoryRemove,
                onHistoryClear = onHistoryClear,
                onTypeaheadLongPress = onTypeaheadLongPress,
                exploreState = exploreState,
                onCategoryClick = onCategoryClick,
                onMoodClick = onMoodClick,
                contentPadding = spotifyContentPadding,
                libraryResults = libraryResults,
                addonResults = addonResults,
                isBlocked = isBlocked,
                onBlockedSongClick = onBlockedSongClick,
                addonHistory = addonHistory,
                onAddonHistoryClick = onAddonHistoryClick,
                onAddonHistoryRemove = onAddonHistoryRemove,
                onAddonHistoryClear = onAddonHistoryClear,
                onLibrarySongClick = onLibrarySongClick,
            )
        }
    } else {
        SearchScreen(
            query = query,
            onQueryChange = onQueryChange,
            filter = filter,
            currentSong = currentSong,
            isPlaying = isPlaying,
            onFilterChange = onFilterChange,
            results = results,
            loadingMore = loadingMore,
            onLoadMore = onLoadMore,
            listState = listState,
            scrollResetTrigger = scrollResetTrigger,
            focusRequested = focusRequested,
            onFocusHandled = onFocusHandled,
            onSongClick = onSongClick,
            onSongLongPress = onSongLongPress,
            onSongSwipe = onSongSwipe,
            onTopResultPlay = onTopResultPlay,
            onTopResultPlaylist = onTopResultPlaylist,
            onBrowseClick = onBrowseClick,
            onBrowseLongPress = onBrowseLongPress,
            history = history,
            suggestions = suggestions,
            typeaheadResults = typeaheadResults,
            onSubmit = onSubmit,
            onSuggestionClick = onSuggestionClick,
            onHistoryClick = onHistoryClick,
            onHistoryRemove = onHistoryRemove,
            onHistoryClear = onHistoryClear,
            onTypeaheadLongPress = onTypeaheadLongPress,
            contentPadding = appleContentPadding,
            topPadding = appleTopPadding,
            showField = false,
            sourceSwitcher = appleSourceSwitcher,
            searchingLibrary = searchSource == SearchSource.LIBRARY,
            libraryResults = libraryResults,
            searchingAddons = searchSource == SearchSource.ADDONS,
            addonResults = addonResults,
            isBlocked = isBlocked,
            onBlockedSongClick = onBlockedSongClick,
            addonHistory = addonHistory,
            onAddonHistoryClick = onAddonHistoryClick,
            onAddonHistoryRemove = onAddonHistoryRemove,
            onAddonHistoryClear = onAddonHistoryClear,
            onLibrarySongClick = onLibrarySongClick,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SheenLibraryRouter(
    isSpotify: Boolean,
    account: Account?,
    signedIn: Boolean,
    state: UiState<LibraryPage>,
    listState: LazyListState,
    onOpenAccount: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenHistory: () -> Unit,
    onShelfItemClick: (ShelfItem) -> Unit,
    onShelfItemLongPress: (ShelfItem) -> Unit,
    onNewPlaylist: () -> Unit,
    onImportSpotifyPlaylist: () -> Unit,
    onShowAll: (HomeShelf) -> Unit,
    replay: @Composable () -> Unit,
    onSignIn: () -> Unit,
    onRetry: () -> Unit,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    pullState: PullToRefreshState,
    appleContentPadding: PaddingValues,
    spotifyContentPadding: PaddingValues,
    links: List<LibraryLink>,
    deviceItems: List<ShelfItem>,
) {
    if (isSpotify) {
        SpotifyYourLibraryScreen(
            account = account,
            signedIn = signedIn,
            state = state,
            listState = listState,
            onOpenAccount = onOpenAccount,
            onOpenSearch = onOpenSearch,
            onOpenHistory = onOpenHistory,
            onShelfItemClick = onShelfItemClick,
            onShelfItemLongPress = onShelfItemLongPress,
            onNewPlaylist = onNewPlaylist,
            onImportSpotifyPlaylist = onImportSpotifyPlaylist,
            onSignIn = onSignIn,
            onRetry = onRetry,
            refreshing = refreshing,
            onRefresh = onRefresh,
            pullState = pullState,
            contentPadding = spotifyContentPadding,
            links = links,
            deviceItems = deviceItems,
        )
    } else {
        LibraryScreen(
            signedIn = signedIn,
            state = state,
            listState = listState,
            onShelfItemClick = onShelfItemClick,
            onShelfItemLongPress = onShelfItemLongPress,
            onNewPlaylist = onNewPlaylist,
            onImportSpotifyPlaylist = onImportSpotifyPlaylist,
            onShowAll = onShowAll,
            replay = replay,
            onSignIn = onSignIn,
            onRetry = onRetry,
            refreshing = refreshing,
            onRefresh = onRefresh,
            pullState = pullState,
            contentPadding = appleContentPadding,
            links = links,
            deviceItems = deviceItems,
        )
    }
}

@Composable
fun SheenBottomChrome(
    isSpotify: Boolean,
    glassActive: Boolean,
    tabs: List<BottomTab>,
    selectedTab: Int,
    homeTabIndex: Int,
    searchTabIndex: Int,
    libraryTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    onActiveTabTap: () -> Unit,
    navBarScroll: FloatingTabBarScrollConnection,
    hazeState: HazeState,
    queueNotice: QueueActionNotice?,
    song: Song?,
    isPlaying: Boolean,
    isLoading: Boolean,
    position: PlaybackPosition,
    durationMs: Long,
    signedIn: Boolean,
    likeStatus: LikeStatus?,
    onToggleLike: (Song) -> Unit,
    animationsActive: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onExpand: () -> Unit,
    controlsLocked: Boolean,
    onBlockedControl: () -> Unit,
    dock: PlayerDock?,
    pull: MiniPlayerPull?,
    autoMixArtwork: (@Composable (String?, Modifier) -> Unit)?,
    onHeightChanged: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (isSpotify) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .onSizeChanged { onHeightChanged(it.height) },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            QueueActionNoticeHost(queueNotice)
            song?.let { activeSong ->
                SpotifyMiniPlayer(
                    song = activeSong,
                    isPlaying = isPlaying,
                    isLoading = isLoading,
                    position = position,
                    durationMs = durationMs,
                    signedIn = signedIn,
                    likeStatus = likeStatus,
                    onToggleLike = { onToggleLike(activeSong) },
                    onPlayPause = onPlayPause,
                    onNext = onNext,
                    onPrevious = onPrevious,
                    onExpand = onExpand,
                    controlsLocked = controlsLocked,
                    onBlockedControl = onBlockedControl,
                    dock = dock,
                    pull = pull,
                    modifier = Modifier.fillMaxWidth(),
                    autoMixArtwork = autoMixArtwork,
                )
                Spacer(Modifier.height(4.dp))
            }
            SpotifyBottomNavBar(
                selectedTab = selectedTab,
                homeTabIndex = homeTabIndex,
                searchTabIndex = searchTabIndex,
                libraryTabIndex = libraryTabIndex,
                onTabSelected = onTabSelected,
                onActiveTabTap = onActiveTabTap,
            )
        }
    } else if (glassActive) {
        Column(
            modifier = modifier
                .widthIn(max = FLOATING_BAR_MAX_WIDTH)
                .fillMaxWidth()
                .onSizeChanged { onHeightChanged(it.height) },
        ) {
            QueueActionNoticeHost(queueNotice)
            GlassNavBar(
                tabs = tabs,
                selectedIndex = selectedTab,
                onTabSelected = onTabSelected,
                scrollConnection = navBarScroll,
                song = song,
                isPlaying = isPlaying,
                isLoading = isLoading,
                animationsActive = animationsActive,
                onPlayPause = onPlayPause,
                onNext = onNext,
                onPrevious = onPrevious,
                onExpand = onExpand,
                controlsLocked = controlsLocked,
                onBlockedControl = onBlockedControl,
                dock = dock,
                pull = pull,
                modifier = Modifier.fillMaxWidth(),
                onActiveTabTap = onActiveTabTap,
                autoMixArtwork = autoMixArtwork,
            )
        }
    } else {
        Column(
            modifier = modifier
                .widthIn(max = FLOATING_BAR_MAX_WIDTH)
                .fillMaxWidth()
                .onSizeChanged { onHeightChanged(it.height) },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            QueueActionNoticeHost(queueNotice)
            song?.let { activeSong ->
                MiniPlayer(
                    song = activeSong,
                    isPlaying = isPlaying,
                    isLoading = isLoading,
                    animationsActive = animationsActive,
                    hazeState = hazeState,
                    onPlayPause = onPlayPause,
                    onNext = onNext,
                    onPrevious = onPrevious,
                    onExpand = onExpand,
                    controlsLocked = controlsLocked,
                    onBlockedControl = onBlockedControl,
                    dock = dock,
                    pull = pull,
                    modifier = Modifier.fillMaxWidth(),
                    autoMixArtwork = autoMixArtwork,
                )
                Spacer(Modifier.height(8.dp))
            }
            FloatingBottomBar(
                tabs = tabs,
                selectedIndex = selectedTab,
                hazeState = hazeState,
                onTabSelected = onTabSelected,
                onActiveTabTap = onActiveTabTap,
            )
        }
    }
}
