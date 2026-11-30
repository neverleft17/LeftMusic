package com.music.leftmusic.ui.spotify

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.music.leftmusic.data.model.Account
import com.music.leftmusic.data.model.CARD_ART_PX
import com.music.leftmusic.data.model.HomeShelf
import com.music.leftmusic.data.model.ROW_ART_PX
import com.music.leftmusic.data.model.ShelfItem
import com.music.leftmusic.data.model.ShelfLayout
import com.music.leftmusic.data.model.Song
import com.music.leftmusic.data.model.TopPick
import com.music.leftmusic.data.model.TopPickKind
import com.music.leftmusic.data.model.TopPickMood
import com.music.leftmusic.data.model.UiState
import com.music.leftmusic.data.model.artworkAt
import com.music.leftmusic.ui.components.MessageState
import com.music.leftmusic.ui.components.VideoShelfCard
import com.music.leftmusic.ui.components.longPressMenuClickable
import com.music.leftmusic.ui.components.songListSkeleton
import com.music.leftmusic.ui.screens.ReplayYearBadge

private enum class SpotifyHomeFilter(val label: String) {
    ALL("All"),
    MUSIC("Music"),
    MIXES("Mixes"),
}

private data class QuickShortcut(
    val title: String,
    val artworkUrl: String?,
    val isPlayingItem: Boolean,
    val onClick: () -> Unit,
    val onLongPress: () -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpotifyHomeScreen(
    account: Account?,
    state: UiState<List<HomeShelf>>,
    listState: LazyListState,
    currentSong: Song?,
    isPlaying: Boolean,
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
    contentPadding: PaddingValues,
    onLoadMore: () -> Unit = {},
    loadingMore: Boolean = false,
    recentlyPlayedLoading: Boolean = false,
    topPicks: List<TopPick>? = null,
    listenerName: String? = null,
    onTopPickClick: ((TopPick, String) -> Unit)? = null,
    onMoodClick: ((TopPickMood, String) -> Unit)? = null,
    onMoodsShowAll: () -> Unit = {},
    replayYear: ReplayYearBadge? = null,
    onTopPickLongPress: (TopPick) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var activeFilter by rememberSaveable { mutableStateOf(SpotifyHomeFilter.ALL) }

    val shouldLoadMore by remember(listState) {
        derivedStateOf {
            val total = listState.layoutInfo.totalItemsCount
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            total > 0 && lastVisible >= total - 3
        }
    }
    LaunchedEffect(shouldLoadMore, state) {
        if (shouldLoadMore && state is UiState.Success && !loadingMore) {
            onLoadMore()
        }
    }

    val shelves = (state as? UiState.Success)?.data.orEmpty()

    // Build Spotify's signature 2-column quick-access grid from top picks + first shelf items
    val shortcuts = remember(topPicks, shelves, currentSong?.videoId, isPlaying, listenerName) {
        val list = mutableListOf<QuickShortcut>()
        if (onTopPickClick != null && !topPicks.isNullOrEmpty()) {
            topPicks.take(4).forEach { pick ->
                val label = spotifyTopPickLabel(pick, listenerName)
                list += QuickShortcut(
                    title = label,
                    artworkUrl = pick.images.firstOrNull(),
                    isPlayingItem = false,
                    onClick = { onTopPickClick(pick, label) },
                    onLongPress = { onTopPickLongPress(pick) },
                )
            }
        }
        val firstShelf = shelves.firstOrNull()
        if (firstShelf != null) {
            for (item in firstShelf.items) {
                if (list.size >= 8) break
                if (list.any { it.title == item.title }) continue
                val playing = isPlaying && item.videoId != null && item.videoId == currentSong?.videoId
                list += QuickShortcut(
                    title = item.title,
                    artworkUrl = item.thumbnailUrl,
                    isPlayingItem = playing,
                    onClick = { onItemClick(item, firstShelf.title) },
                    onLongPress = { onItemLongPress(item) },
                )
            }
        }
        list.take(8)
    }

    val filteredShelves = remember(shelves, activeFilter) {
        when (activeFilter) {
            SpotifyHomeFilter.ALL -> shelves
            SpotifyHomeFilter.MUSIC -> shelves.filter { it.layout != ShelfLayout.VIDEO }
            SpotifyHomeFilter.MIXES -> shelves.filter {
                it.title.contains("mix", ignoreCase = true) ||
                    it.title.contains("playlist", ignoreCase = true) ||
                    it.title.contains("radio", ignoreCase = true) ||
                    it.layout == ShelfLayout.CARDS
            }.ifEmpty { shelves }
        }
    }

    PullToRefreshBox(
        isRefreshing = refreshing,
        onRefresh = onRefresh,
        state = pullState,
        modifier = modifier
            .fillMaxSize()
            .background(SpotifyColors.Background),
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(
                top = 0.dp,
                bottom = contentPadding.calculateBottomPadding() + 20.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(22.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            // Spotify Top Bar: Avatar + Filter Pills + History/Settings
            item(key = "spotify_home_header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF1F2B24),
                                    SpotifyColors.Background,
                                ),
                            ),
                        )
                        .statusBarsPadding()
                        .padding(top = 12.dp, bottom = 4.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SpotifyProfileAvatar(
                            account = account,
                            onClick = onOpenAccount,
                        )
                        Spacer(Modifier.width(10.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            items(SpotifyHomeFilter.entries, key = { it.name }) { filter ->
                                SpotifyFilterPill(
                                    label = filter.label,
                                    selected = filter == activeFilter,
                                    onClick = { activeFilter = filter },
                                    modifier = Modifier.testTag("spotify_home_filter_${filter.name.lowercase()}"),
                                )
                            }
                        }
                        IconButton(
                            onClick = onOpenHistory,
                            modifier = Modifier.size(40.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = "Listening history",
                                tint = SpotifyColors.TextPrimary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("spotify_home_settings_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Settings",
                                tint = SpotifyColors.TextPrimary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }

                    // 2-Column Spotify Quick-Access Shortcuts Grid
                    if (shortcuts.isNotEmpty() && activeFilter != SpotifyHomeFilter.MIXES) {
                        Spacer(Modifier.height(16.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            shortcuts.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    pair.forEach { card ->
                                        SpotifyQuickAccessCard(
                                            shortcut = card,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    if (pair.size == 1) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Sign-in prompt banner if guest
            if (!signedIn) {
                item(key = "spotify_home_signin") {
                    Surface(
                        onClick = onSignIn,
                        shape = RoundedCornerShape(8.dp),
                        color = SpotifyColors.Card,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Personalize your feed",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SpotifyColors.TextPrimary,
                                )
                                Text(
                                    text = "Sign in to sync mixes, liked tracks, and playlists",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SpotifyColors.TextSecondary,
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Surface(
                                shape = CircleShape,
                                color = SpotifyColors.Green,
                            ) {
                                Text(
                                    text = "Sign in",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.Black,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Wrapped / Replay Year banner
            if (replayYear != null) {
                item(key = "spotify_home_replay") {
                    Surface(
                        onClick = replayYear.onOpen,
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF1E3264), Color(0xFF1DB954)),
                                ),
                            ),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (!replayYear.artworkUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = replayYear.artworkUrl.artworkAt(ROW_ART_PX),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(6.dp)),
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "YOUR ${replayYear.year} IN MUSIC",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp,
                                    ),
                                    color = Color.White.copy(alpha = 0.85f),
                                )
                                Text(
                                    text = "Replay ${replayYear.year}",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }
            }

            // Made For You (Top Picks) horizontal carousel
            if (onTopPickClick != null && !topPicks.isNullOrEmpty()) {
                item(key = "spotify_home_made_for_you") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = if (!listenerName.isNullOrBlank()) "Made For $listenerName" else "Made For You",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                letterSpacing = (-0.4).sp,
                            ),
                            color = SpotifyColors.TextPrimary,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            items(topPicks.indices.toList(), key = { "sp_pick_$it" }) { idx ->
                                val pick = topPicks[idx]
                                val label = spotifyTopPickLabel(pick, listenerName)
                                SpotifyMixCard(
                                    title = label,
                                    subtitle = pick.subtitle.ifBlank { pick.kind.name.replace('_', ' ').lowercase().replaceFirstChar { it.uppercaseChar() } },
                                    artworkUrl = pick.images.firstOrNull(),
                                    onClick = { onTopPickClick(pick, label) },
                                    onLongPress = { onTopPickLongPress(pick) },
                                )
                            }
                        }
                    }
                }
            }

            // Moods quick strip when on Mixes or All
            if (onMoodClick != null && activeFilter == SpotifyHomeFilter.MIXES) {
                item(key = "spotify_home_moods") {
                    val moods = remember { TopPickMood.entries.filter { it.isCoreMood } }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Mood mixes",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                ),
                                color = SpotifyColors.TextPrimary,
                            )
                            Text(
                                text = "Show all",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = SpotifyColors.TextSecondary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .clickable(onClick = onMoodsShowAll)
                                    .padding(4.dp),
                            )
                        }
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(moods, key = { it.name }) { mood ->
                                val title = mood.name.split('_').joinToString(" ") { p ->
                                    p.lowercase().replaceFirstChar { it.uppercaseChar() }
                                }
                                Surface(
                                    onClick = { onMoodClick(mood, title) },
                                    shape = RoundedCornerShape(6.dp),
                                    color = spotifyCategoryColor(mood.ordinal),
                                    modifier = Modifier
                                        .width(142.dp)
                                        .height(82.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(12.dp),
                                        contentAlignment = Alignment.TopStart,
                                    ) {
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Main Home Shelves
            when (state) {
                UiState.Loading -> {
                    songListSkeleton(count = 6, keyPrefix = "sp_home_skel")
                }

                is UiState.Error -> {
                    item(key = "sp_home_error") {
                        MessageState(
                            message = state.message,
                            actionLabel = "Try again",
                            onAction = onRetry,
                        )
                    }
                }

                is UiState.Success -> {
                    if (filteredShelves.isEmpty() && !recentlyPlayedLoading) {
                        item(key = "sp_home_empty") {
                            MessageState(
                                message = "Nothing on your home feed yet.",
                                actionLabel = "Refresh",
                                onAction = onRetry,
                            )
                        }
                    } else {
                        filteredShelves.forEachIndexed { shelfIdx, shelf ->
                            item(key = "sp_shelf_${shelfIdx}_${shelf.title}") {
                                SpotifyHomeShelfSection(
                                    shelf = shelf,
                                    currentSong = currentSong,
                                    isPlaying = isPlaying,
                                    onItemClick = { item -> onItemClick(item, shelf.title) },
                                    onItemLongPress = onItemLongPress,
                                )
                            }
                        }
                    }
                }
            }

            if (loadingMore) {
                item(key = "sp_home_more") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            color = SpotifyColors.Green,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpotifyQuickAccessCard(
    shortcut: QuickShortcut,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(4.dp)
    Row(
        modifier = modifier
            .height(56.dp)
            .clip(shape)
            .background(SpotifyColors.Card)
            .longPressMenuClickable(
                onClick = shortcut.onClick,
                onLongClick = shortcut.onLongPress,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(Color(0xFF333333)),
            contentAlignment = Alignment.Center,
        ) {
            if (!shortcut.artworkUrl.isNullOrBlank()) {
                AsyncImage(
                    model = shortcut.artworkUrl.artworkAt(ROW_ART_PX),
                    contentDescription = shortcut.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = SpotifyColors.TextMuted,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = shortcut.title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    lineHeight = 15.sp,
                ),
                color = if (shortcut.isPlayingItem) SpotifyColors.Green else SpotifyColors.TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (shortcut.isPlayingItem) {
                Spacer(Modifier.width(4.dp))
                SpotifyPlayingBars()
            }
        }
    }
}

@Composable
private fun SpotifyMixCard(
    title: String,
    subtitle: String,
    artworkUrl: String?,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(152.dp)
            .longPressMenuClickable(onClick = onClick, onLongClick = onLongPress),
    ) {
        Box(
            modifier = Modifier
                .size(152.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(SpotifyColors.Card),
            contentAlignment = Alignment.Center,
        ) {
            if (!artworkUrl.isNullOrBlank()) {
                AsyncImage(
                    model = artworkUrl.artworkAt(CARD_ART_PX),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = SpotifyColors.TextMuted,
                    modifier = Modifier.size(38.dp),
                )
            }
            // Subtle Spotify green accent bar at bottom edge of Mix cover
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(SpotifyColors.Green),
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
            ),
            color = SpotifyColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (subtitle.isNotBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = SpotifyColors.TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun SpotifyHomeShelfSection(
    shelf: HomeShelf,
    currentSong: Song? = null,
    isPlaying: Boolean = false,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: (ShelfItem) -> Unit,
) {
    if (shelf.items.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            if (shelf.subtitle.isNotBlank()) {
                Text(
                    text = shelf.subtitle.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        letterSpacing = 1.sp,
                    ),
                    color = SpotifyColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = shelf.title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    letterSpacing = (-0.4).sp,
                ),
                color = SpotifyColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        when (shelf.layout) {
            ShelfLayout.VIDEO -> {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(
                        shelf.items.indices.toList(),
                        key = { "sp_vid_${shelf.title}_$it" },
                    ) { idx ->
                        val item = shelf.items[idx]
                        VideoShelfCard(
                            item = item,
                            onClick = { onItemClick(item) },
                            onLongPress = { onItemLongPress(item) },
                            titleColor = SpotifyColors.TextPrimary,
                            subtitleColor = SpotifyColors.TextSecondary,
                            placeholderColor = SpotifyColors.Card,
                            modifier = Modifier.width(228.dp),
                        )
                    }
                }
            }

            ShelfLayout.CARDS, ShelfLayout.LIST -> {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(
                        shelf.items.indices.toList(),
                        key = { "sp_card_${shelf.title}_$it" },
                    ) { idx ->
                        val item = shelf.items[idx]
                        val isArtistCard = item.browseId?.startsWith("UC") == true
                        val isCurrent = item.videoId != null && item.videoId == currentSong?.videoId
                        SpotifyCarouselCard(
                            item = item,
                            isArtist = isArtistCard,
                            isCurrent = isCurrent,
                            isPlaying = isCurrent && isPlaying,
                            onClick = { onItemClick(item) },
                            onLongPress = { onItemLongPress(item) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SpotifyCarouselCard(
    item: ShelfItem,
    isArtist: Boolean,
    isCurrent: Boolean = false,
    isPlaying: Boolean = false,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val artShape = if (isArtist) CircleShape else RoundedCornerShape(4.dp)
    Column(
        modifier = modifier
            .width(152.dp)
            .longPressMenuClickable(onClick = onClick, onLongClick = onLongPress),
        horizontalAlignment = if (isArtist) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(artShape)
                .background(SpotifyColors.Card),
            contentAlignment = Alignment.Center,
        ) {
            if (!item.thumbnailUrl.isNullOrBlank()) {
                AsyncImage(
                    model = item.thumbnailUrl.artworkAt(CARD_ART_PX),
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = SpotifyColors.TextMuted,
                    modifier = Modifier.size(36.dp),
                )
            }
            if (isCurrent && isPlaying) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center,
                ) {
                    SpotifyPlayingBars()
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp,
            ),
            color = if (isCurrent) SpotifyColors.Green else SpotifyColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (item.subtitle.isNotBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                ),
                color = SpotifyColors.TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun spotifyTopPickLabel(pick: TopPick, listenerName: String?): String {
    if (pick.title.isNotBlank()) return pick.title
    return when (pick.kind) {
        TopPickKind.PERSONAL_STATION -> if (!listenerName.isNullOrBlank()) "Daily Mix • $listenerName" else "Daily Mix"
        TopPickKind.DISCOVERY_STATION -> "Discover Weekly"
        TopPickKind.NEW_RELEASE_MIX -> "Release Radar"
        TopPickKind.MOOD -> pick.mood?.name?.split('_')?.joinToString(" ") {
            it.lowercase().replaceFirstChar { c -> c.uppercaseChar() }
        } ?: "Mood Mix"
        else -> pick.artistName ?: "Mix"
    }
}

internal fun spotifyCategoryColor(index: Int): Color {
    val palette = listOf(
        Color(0xFFDC148C), // Vibrant Magenta
        Color(0xFF006450), // Deep Emerald
        Color(0xFF8400E7), // Vivid Violet
        Color(0xFF1E3264), // Deep Royal Blue
        Color(0xFFE8115B), // Hot Crimson
        Color(0xFFBC5900), // Warm Amber
        Color(0xFF148A08), // Spotify Forest
        Color(0xFF503750), // Plum
        Color(0xFF27856A), // Seafoam
        Color(0xFFAF2896), // Orchid
        Color(0xFF477D95), // Slate Blue
        Color(0xFF8D67AB), // Lavender
    )
    return palette[index.mod(palette.size)]
}
