package com.music.leftmusic.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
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
import com.music.leftmusic.ui.components.LIBRARY_GRID_SPACING
import com.music.leftmusic.ui.components.MessageState
import com.music.leftmusic.ui.components.PAGE_GUTTER
import com.music.leftmusic.ui.components.SHELF_CARD_WIDTH
import com.music.leftmusic.ui.components.SearchPlayingBars
import com.music.leftmusic.ui.components.VIDEO_CARD_WIDTH
import com.music.leftmusic.ui.components.VideoShelfCard
import com.music.leftmusic.ui.components.longPressMenuClickable
import com.music.leftmusic.ui.components.songListSkeleton
import com.music.leftmusic.ui.components.thumbnailBorder

@Immutable
data class ReplayYearBadge(
    val year: Int,
    val artworkUrl: String?,
    val contentDescription: String,
    val onOpen: () -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: UiState<List<HomeShelf>>,
    listState: LazyListState,
    currentSong: Song?,
    isPlaying: Boolean,
    title: String,
    signedIn: Boolean,
    onSignIn: () -> Unit,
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
    topPicksLoading: Boolean = false,
    listenerName: String? = null,
    onTopPickClick: ((TopPick, String) -> Unit)? = null,
    onMoodClick: ((TopPickMood, String) -> Unit)? = null,
    onMoodsShowAll: () -> Unit = {},
    artworkMotion: Boolean = true,
    replayYear: ReplayYearBadge? = null,
    onTopPickLongPress: (TopPick) -> Unit = {},
    modifier: Modifier = Modifier,
) {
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

    PullToRefreshBox(
        isRefreshing = refreshing,
        onRefresh = onRefresh,
        state = pullState,
        modifier = modifier.fillMaxSize(),
    ) {
        LazyColumn(
            state = listState,
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(key = "home:header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = PAGE_GUTTER, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 30.sp,
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (replayYear != null) {
                        ReplayYearChip(badge = replayYear)
                    } else if (!signedIn) {
                        TextButton(onClick = onSignIn) {
                            Text("Sign in")
                        }
                    }
                }
            }

            if (onTopPickClick != null && (!topPicks.isNullOrEmpty() || topPicksLoading)) {
                item(key = "home:top_picks") {
                    TopPicksShelf(
                        picks = topPicks.orEmpty(),
                        loading = topPicksLoading,
                        listenerName = listenerName,
                        onPickClick = onTopPickClick,
                        onPickLongPress = onTopPickLongPress,
                    )
                }
            }

            if (onMoodClick != null) {
                item(key = "home:moods") {
                    MoodsRowShelf(
                        onMoodClick = onMoodClick,
                        onShowAll = onMoodsShowAll,
                    )
                }
            }

            when (state) {
                UiState.Loading -> {
                    songListSkeleton(count = 6, keyPrefix = "home:skeleton")
                }
                is UiState.Error -> {
                    item(key = "home:error") {
                        MessageState(
                            message = state.message,
                            actionLabel = "Try again",
                            onAction = onRetry,
                        )
                    }
                }
                is UiState.Success -> {
                    if (state.data.isEmpty() && !recentlyPlayedLoading) {
                        item(key = "home:empty") {
                            MessageState(
                                message = "Nothing on your home feed yet.",
                                actionLabel = "Refresh",
                                onAction = onRetry,
                            )
                        }
                    } else {
                        state.data.forEachIndexed { shelfIdx, shelf ->
                            item(key = "home:shelf:$shelfIdx:${shelf.title}") {
                                HomeShelfSection(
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
                item(key = "home:loading_more") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReplayYearChip(badge: ReplayYearBadge) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .clickable(onClick = badge.onOpen)
            .semantics { contentDescription = badge.contentDescription }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (!badge.artworkUrl.isNullOrBlank()) {
            AsyncImage(
                model = badge.artworkUrl.artworkAt(ROW_ART_PX),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(22.dp)
                    .clip(RoundedCornerShape(6.dp)),
            )
        }
        Text(
            text = "Replay ${badge.year}",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}

@Composable
private fun TopPicksShelf(
    picks: List<TopPick>,
    loading: Boolean,
    listenerName: String?,
    onPickClick: (TopPick, String) -> Unit,
    onPickLongPress: (TopPick) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Top Picks for You",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = PAGE_GUTTER),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = PAGE_GUTTER),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (picks.isEmpty() && loading) {
                items(3) {
                    Box(
                        modifier = Modifier
                            .width(230.dp)
                            .height(260.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    )
                }
            } else {
                items(picks.indices.toList(), key = { idx -> "pick:$idx:${picks[idx].kind}:${picks[idx].title}" }) { idx ->
                    val pick = picks[idx]
                    val label = topPickLabel(pick, listenerName)
                    val shape = RoundedCornerShape(18.dp)
                    Box(
                        modifier = Modifier
                            .width(230.dp)
                            .height(260.dp)
                            .clip(shape)
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF282040), Color(0xFF15192A)),
                                ),
                            )
                            .thumbnailBorder(shape)
                            .longPressMenuClickable(
                                onClick = { onPickClick(pick, label) },
                                onLongClick = { onPickLongPress(pick) },
                            ),
                    ) {
                        val art = pick.images.firstOrNull()
                        if (!art.isNullOrBlank()) {
                            AsyncImage(
                                model = art.artworkAt(CARD_ART_PX),
                                contentDescription = label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            0f to Color.Black.copy(alpha = 0.25f),
                                            0.55f to Color.Transparent,
                                            1f to Color.Black.copy(alpha = 0.85f),
                                        ),
                                    ),
                            )
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp),
                        ) {
                            Text(
                                text = pick.kind.name.replace('_', ' '),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White.copy(alpha = 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (pick.subtitle.isNotBlank()) {
                                Text(
                                    text = pick.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.78f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun topPickLabel(pick: TopPick, listenerName: String?): String {
    if (pick.title.isNotBlank()) return pick.title
    return when (pick.kind) {
        TopPickKind.PERSONAL_STATION -> if (!listenerName.isNullOrBlank()) "$listenerName's Station" else "Personal Station"
        TopPickKind.DISCOVERY_STATION -> "Discovery Station"
        TopPickKind.NEW_RELEASE_MIX -> "New Music Mix"
        TopPickKind.MOOD -> pick.mood?.displayTitle() ?: "Mood Station"
        else -> pick.artistName ?: "Mix"
    }
}

@Composable
private fun MoodsRowShelf(
    onMoodClick: (TopPickMood, String) -> Unit,
    onShowAll: () -> Unit,
) {
    val coreMoods = remember { TopPickMood.entries.filter { it.isCoreMood } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PAGE_GUTTER),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Find Your Mood",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
            )
            TextButton(onClick = onShowAll) {
                Text("See all")
            }
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = PAGE_GUTTER),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(coreMoods, key = { it.name }) { mood ->
                MoodTile(
                    mood = mood,
                    onClick = { onMoodClick(mood, mood.displayTitle()) },
                    modifier = Modifier
                        .width(136.dp)
                        .height(74.dp),
                )
            }
        }
    }
}

@Composable
fun MoodGridPage(
    gridState: LazyGridState,
    onClick: (TopPickMood, String) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val allMoods = remember { TopPickMood.entries }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 152.dp),
        state = gridState,
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(LIBRARY_GRID_SPACING),
        verticalArrangement = Arrangement.spacedBy(LIBRARY_GRID_SPACING),
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = PAGE_GUTTER),
    ) {
        items(allMoods, key = { it.name }) { mood ->
            MoodTile(
                mood = mood,
                onClick = { onClick(mood, mood.displayTitle()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(86.dp),
            )
        }
    }
}

@Composable
private fun MoodTile(
    mood: TopPickMood,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = moodGradient(mood)
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(Brush.linearGradient(colors))
            .border(0.5.dp, Color.White.copy(alpha = 0.14f), shape)
            .clickable(onClick = onClick)
            .padding(14.dp),
        contentAlignment = Alignment.BottomStart,
    ) {
        Text(
            text = mood.displayTitle(),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun TopPickMood.displayTitle(): String =
    name.split('_').joinToString(" ") { part ->
        part.lowercase().replaceFirstChar { it.uppercaseChar() }
    }

private fun moodGradient(mood: TopPickMood): List<Color> {
    val palette = listOf(
        listOf(Color(0xFFE05246), Color(0xFF9E2540)),
        listOf(Color(0xFF2B6CB0), Color(0xFF1A365D)),
        listOf(Color(0xFF6B46C1), Color(0xFF322659)),
        listOf(Color(0xFF2F855A), Color(0xFF1C4532)),
        listOf(Color(0xFFD69E2E), Color(0xFF975A16)),
        listOf(Color(0xFFB83280), Color(0xFF702459)),
        listOf(Color(0xFF319795), Color(0xFF234E52)),
    )
    return palette[mood.ordinal % palette.size]
}

@Composable
internal fun HomeShelfSection(
    shelf: HomeShelf,
    currentSong: Song? = null,
    isPlaying: Boolean = false,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: (ShelfItem) -> Unit,
    onShowAll: (() -> Unit)? = null,
) {
    if (shelf.items.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PAGE_GUTTER),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (shelf.subtitle.isNotBlank()) {
                    Text(
                        text = shelf.subtitle.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = shelf.title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (onShowAll != null) {
                TextButton(onClick = onShowAll) {
                    Text("See all")
                }
            }
        }

        when (shelf.layout) {
            ShelfLayout.LIST -> {
                val columns = remember(shelf.items) { shelf.items.chunked(4) }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = PAGE_GUTTER),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(columns.indices.toList(), key = { "col:${shelf.title}:$it" }) { colIdx ->
                        Column(
                            modifier = Modifier.width(300.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            columns[colIdx].forEach { item ->
                                val isCurrent = item.videoId != null && item.videoId == currentSong?.videoId
                                CompactShelfTrackRow(
                                    item = item,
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
            ShelfLayout.VIDEO -> {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = PAGE_GUTTER),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(shelf.items.indices.toList(), key = { "vid:${shelf.title}:$it:${shelf.items[it].videoId ?: shelf.items[it].browseId}" }) { idx ->
                        val item = shelf.items[idx]
                        VideoShelfCard(
                            item = item,
                            onClick = { onItemClick(item) },
                            onLongPress = { onItemLongPress(item) },
                            modifier = Modifier.width(VIDEO_CARD_WIDTH),
                        )
                    }
                }
            }
            ShelfLayout.CARDS -> {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = PAGE_GUTTER),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(shelf.items.indices.toList(), key = { "card:${shelf.title}:$it:${shelf.items[it].browseId ?: shelf.items[it].videoId}" }) { idx ->
                        val item = shelf.items[idx]
                        ShelfSquareCard(
                            item = item,
                            onClick = { onItemClick(item) },
                            onLongPress = { onItemLongPress(item) },
                            modifier = Modifier.width(SHELF_CARD_WIDTH),
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ShelfSquareCard(
    item: ShelfItem,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.longPressMenuClickable(onClick = onClick, onLongClick = onLongPress),
    ) {
        AsyncImage(
            model = item.thumbnailUrl.artworkAt(CARD_ART_PX),
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(10.dp))
                .thumbnailBorder(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (item.subtitle.isNotBlank()) {
            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CompactShelfTrackRow(
    item: ShelfItem,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .longPressMenuClickable(onClick = onClick, onLongClick = onLongPress)
            .padding(vertical = 4.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .thumbnailBorder(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = item.thumbnailUrl.artworkAt(ROW_ART_PX),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            if (isCurrent && isPlaying) {
                SearchPlayingBars()
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Medium,
                ),
                color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (item.subtitle.isNotBlank()) {
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

val VIDEO_CARD_WIDTH: androidx.compose.ui.unit.Dp = com.music.leftmusic.ui.components.VIDEO_CARD_WIDTH

@Composable
fun VideoShelfCard(
    item: ShelfItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongPress: (() -> Unit)? = null,
    titleColor: Color = MaterialTheme.colorScheme.onBackground,
    subtitleColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    placeholderColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
) {
    com.music.leftmusic.ui.components.VideoShelfCard(
        item = item,
        onClick = onClick,
        modifier = modifier,
        onLongPress = onLongPress,
        titleColor = titleColor,
        subtitleColor = subtitleColor,
        placeholderColor = placeholderColor,
    )
}
