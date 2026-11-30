package com.music.leftmusic.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.music.leftmusic.data.model.BrowseItem
import com.music.leftmusic.data.model.BrowseType
import com.music.leftmusic.data.model.EntityType
import com.music.leftmusic.data.model.SearchFilter
import com.music.leftmusic.data.model.SearchHistoryEntity
import com.music.leftmusic.data.model.SearchResult
import com.music.leftmusic.data.model.Song
import com.music.leftmusic.data.model.UiState
import com.music.leftmusic.ui.components.MessageState
import com.music.leftmusic.ui.components.PAGE_GUTTER
import com.music.leftmusic.ui.components.PillTextField
import com.music.leftmusic.ui.components.ROW_DIVIDER_INSET
import com.music.leftmusic.ui.components.RowMoreButton
import com.music.leftmusic.ui.components.SongRow
import com.music.leftmusic.ui.components.longPressMenuClickable
import com.music.leftmusic.ui.components.songListSkeleton
import com.music.leftmusic.ui.components.thumbnailBorder

@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit = {},
    focusRequester: FocusRequester? = null,
    placeholder: String = "Search",
    modifier: Modifier = Modifier,
) {
    val fieldModifier = if (focusRequester != null) {
        modifier.focusRequester(focusRequester)
    } else {
        modifier
    }
    PillTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = placeholder,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
        modifier = fieldModifier,
    )
}

@Composable
fun SearchScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    filter: SearchFilter,
    currentSong: Song?,
    isPlaying: Boolean,
    onFilterChange: (SearchFilter) -> Unit,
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
    contentPadding: PaddingValues,
    topPadding: Dp,
    showField: Boolean = true,
    sourceSwitcher: (@Composable () -> Unit)? = null,
    searchingLibrary: Boolean = false,
    libraryResults: UiState<List<Song>>? = null,
    searchingAddons: Boolean = false,
    addonResults: UiState<List<Song>>? = null,
    isBlocked: (Song) -> Boolean = { false },
    onBlockedSongClick: (Song) -> Unit = {},
    addonHistory: List<String> = emptyList(),
    onAddonHistoryClick: (String) -> Unit = {},
    onAddonHistoryRemove: (String) -> Unit = {},
    onAddonHistoryClear: () -> Unit = {},
    onLibrarySongClick: (List<Song>, Int) -> Unit = onSongClick,
) {
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(scrollResetTrigger) {
        if (scrollResetTrigger > 0) {
            listState.scrollToItem(0)
        }
    }

    LaunchedEffect(focusRequested) {
        if (focusRequested) {
            runCatching { focusRequester.requestFocus() }
            onFocusHandled()
        }
    }

    val nearEnd by remember {
        derivedStateOf {
            val total = listState.layoutInfo.totalItemsCount
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            total > 0 && lastVisible >= total - 4
        }
    }

    LaunchedEffect(nearEnd, loadingMore, results) {
        if (nearEnd && !loadingMore && !searchingLibrary && !searchingAddons && results is UiState.Success) {
            onLoadMore()
        }
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(
            top = topPadding + contentPadding.calculateTopPadding(),
            bottom = contentPadding.calculateBottomPadding() + 16.dp,
        ),
        modifier = Modifier.fillMaxSize(),
    ) {
        if (showField) {
            item(key = "search_field") {
                Box(modifier = Modifier.padding(horizontal = PAGE_GUTTER, vertical = 8.dp)) {
                    PillTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        placeholder = when {
                            searchingLibrary -> "Search your library"
                            searchingAddons -> "Search addons"
                            else -> "Artists, songs, albums, playlists"
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
                        modifier = Modifier.focusRequester(focusRequester),
                    )
                }
            }
        }

        if (sourceSwitcher != null) {
            item(key = "search_source_switcher") {
                Box(modifier = Modifier.padding(horizontal = PAGE_GUTTER, vertical = 4.dp)) {
                    sourceSwitcher()
                }
            }
        }

        if (!searchingLibrary && !searchingAddons && results != null) {
            item(key = "search_filters") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = PAGE_GUTTER, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(SearchFilter.entries, key = { it.name }) { item ->
                        FilterChip(
                            selected = item == filter,
                            onClick = { onFilterChange(item) },
                            label = { Text(item.label) },
                        )
                    }
                }
            }
        }

        when {
            searchingLibrary -> {
                when (libraryResults) {
                    null -> {
                        if (query.isBlank()) {
                            item(key = "library_search_hint") {
                                MessageState(message = "Type to search songs in your library.")
                            }
                        }
                    }

                    is UiState.Loading -> songListSkeleton(count = 8)
                    is UiState.Error -> item(key = "lib_search_error") {
                        MessageState(message = libraryResults.message)
                    }

                    is UiState.Success -> {
                        val songs = libraryResults.data
                        if (songs.isEmpty()) {
                            item(key = "lib_search_empty") {
                                MessageState(message = "No matching tracks in your library.")
                            }
                        } else {
                            itemsIndexed(
                                items = songs,
                                key = { index, song -> "lib_${song.videoId}_$index" },
                            ) { index, song ->
                                val blocked = isBlocked(song)
                                SongRow(
                                    song = song,
                                    isCurrent = currentSong?.videoId == song.videoId,
                                    isPlaying = isPlaying,
                                    onClick = {
                                        if (blocked) onBlockedSongClick(song)
                                        else onLibrarySongClick(songs, index)
                                    },
                                    onLongPress = { onSongLongPress(song) },
                                    onMore = { onSongLongPress(song) },
                                    onSwipeToQueue = { onSongSwipe(song) },
                                    searchPlayingStyle = true,
                                    modifier = Modifier.alpha(if (blocked) 0.45f else 1f),
                                )
                            }
                        }
                    }
                }
            }

            searchingAddons -> {
                when (addonResults) {
                    null -> {
                        if (addonHistory.isNotEmpty()) {
                            item(key = "addon_history_header") {
                                HistoryHeader(onClear = onAddonHistoryClear)
                            }
                            items(addonHistory, key = { "addon_hist_$it" }) { entry ->
                                QueryHistoryRow(
                                    text = entry,
                                    onClick = { onAddonHistoryClick(entry) },
                                    onRemove = { onAddonHistoryRemove(entry) },
                                )
                            }
                        } else {
                            item(key = "addon_search_hint") {
                                MessageState(message = "Search configured music addons.")
                            }
                        }
                    }

                    is UiState.Loading -> songListSkeleton(count = 8)
                    is UiState.Error -> item(key = "addon_search_error") {
                        MessageState(message = addonResults.message)
                    }

                    is UiState.Success -> {
                        val songs = addonResults.data
                        if (songs.isEmpty()) {
                            item(key = "addon_search_empty") {
                                MessageState(message = "No matching addon tracks.")
                            }
                        } else {
                            itemsIndexed(
                                items = songs,
                                key = { index, song -> "addon_${song.videoId}_$index" },
                            ) { index, song ->
                                val blocked = isBlocked(song)
                                SongRow(
                                    song = song,
                                    isCurrent = currentSong?.videoId == song.videoId,
                                    isPlaying = isPlaying,
                                    onClick = {
                                        if (blocked) onBlockedSongClick(song)
                                        else onSongClick(songs, index)
                                    },
                                    onLongPress = { onSongLongPress(song) },
                                    onMore = { onSongLongPress(song) },
                                    onSwipeToQueue = { onSongSwipe(song) },
                                    searchPlayingStyle = true,
                                    modifier = Modifier.alpha(if (blocked) 0.45f else 1f),
                                )
                            }
                        }
                    }
                }
            }

            results != null -> {
                when (results) {
                    is UiState.Loading -> songListSkeleton(count = 8)
                    is UiState.Error -> item(key = "yt_search_error") {
                        MessageState(
                            message = results.message,
                            actionLabel = "Retry",
                            onAction = onSubmit,
                        )
                    }

                    is UiState.Success -> {
                        val items = results.data
                        if (items.isEmpty()) {
                            item(key = "yt_search_empty") {
                                MessageState(message = "No results found.")
                            }
                        } else {
                            val trackSongs = items.mapNotNull {
                                when (it) {
                                    is SearchResult.Track -> it.song
                                    is SearchResult.TopTrack -> it.song
                                    is SearchResult.Browse -> null
                                }
                            }
                            itemsIndexed(
                                items = items,
                                key = { index, result ->
                                    when (result) {
                                        is SearchResult.TopTrack -> "top_${result.song.videoId}_$index"
                                        is SearchResult.Track -> "track_${result.song.videoId}_$index"
                                        is SearchResult.Browse -> "browse_${result.item.browseId}_$index"
                                    }
                                },
                            ) { _, result ->
                                when (result) {
                                    is SearchResult.TopTrack -> {
                                        val blocked = isBlocked(result.song)
                                        TopTrackResultCard(
                                            song = result.song,
                                            onPlay = {
                                                if (blocked) onBlockedSongClick(result.song)
                                                else onTopResultPlay(result.song)
                                            },
                                            onPlaylist = { onTopResultPlaylist(result.song) },
                                            onLongPress = { onSongLongPress(result.song) },
                                        )
                                    }

                                    is SearchResult.Track -> {
                                        val blocked = isBlocked(result.song)
                                        val songIdx = trackSongs.indexOfFirst { it.videoId == result.song.videoId }
                                            .coerceAtLeast(0)
                                        SongRow(
                                            song = result.song,
                                            isCurrent = currentSong?.videoId == result.song.videoId,
                                            isPlaying = isPlaying,
                                            onClick = {
                                                if (blocked) onBlockedSongClick(result.song)
                                                else onSongClick(trackSongs, songIdx)
                                            },
                                            onLongPress = { onSongLongPress(result.song) },
                                            onMore = { onSongLongPress(result.song) },
                                            onSwipeToQueue = { onSongSwipe(result.song) },
                                            searchPlayingStyle = true,
                                            modifier = Modifier.alpha(if (blocked) 0.45f else 1f),
                                        )
                                    }

                                    is SearchResult.Browse -> {
                                        BrowseResultRow(
                                            item = result.item,
                                            onClick = { onBrowseClick(result.item) },
                                            onLongPress = { onBrowseLongPress(result.item) },
                                        )
                                    }
                                }
                            }
                            if (loadingMore) {
                                item(key = "search_loading_more") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 16.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            query.isNotBlank() -> {
                if (suggestions.isNotEmpty()) {
                    items(suggestions, key = { "sug_$it" }) { suggestion ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSuggestionClick(suggestion) }
                                .padding(horizontal = PAGE_GUTTER, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(14.dp))
                            Text(
                                text = suggestion,
                                style = MaterialTheme.typography.bodyLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                if (typeaheadResults.isNotEmpty()) {
                    val songs = typeaheadResults.mapNotNull {
                        when (it) {
                            is SearchResult.Track -> it.song
                            is SearchResult.TopTrack -> it.song
                            is SearchResult.Browse -> null
                        }
                    }
                    itemsIndexed(
                        items = typeaheadResults,
                        key = { index, item -> "ta_${index}_${item.hashCode()}" },
                    ) { _, item ->
                        when (item) {
                            is SearchResult.Track -> {
                                val songIdx = songs.indexOfFirst { it.videoId == item.song.videoId }.coerceAtLeast(0)
                                SongRow(
                                    song = item.song,
                                    isCurrent = currentSong?.videoId == item.song.videoId,
                                    isPlaying = isPlaying,
                                    onClick = { onSongClick(songs, songIdx) },
                                    onLongPress = { onTypeaheadLongPress(item.song) },
                                    onMore = { onTypeaheadLongPress(item.song) },
                                )
                            }

                            is SearchResult.TopTrack -> {
                                SongRow(
                                    song = item.song,
                                    isCurrent = currentSong?.videoId == item.song.videoId,
                                    isPlaying = isPlaying,
                                    onClick = { onTopResultPlay(item.song) },
                                    onLongPress = { onTypeaheadLongPress(item.song) },
                                    onMore = { onTypeaheadLongPress(item.song) },
                                )
                            }

                            is SearchResult.Browse -> {
                                BrowseResultRow(
                                    item = item.item,
                                    onClick = { onBrowseClick(item.item) },
                                    onLongPress = { onBrowseLongPress(item.item) },
                                )
                            }
                        }
                    }
                }
            }

            else -> {
                if (history.isNotEmpty()) {
                    item(key = "history_header") {
                        HistoryHeader(onClear = onHistoryClear)
                    }
                    itemsIndexed(
                        items = history,
                        key = { index, entry -> "hist_${entry.id}_$index" },
                    ) { index, entry ->
                        SearchHistoryRow(
                            entry = entry,
                            onClick = { onHistoryClick(entry) },
                            onRemove = { onHistoryRemove(entry.id) },
                        )
                        if (index < history.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = ROW_DIVIDER_INSET, end = PAGE_GUTTER),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                            )
                        }
                    }
                } else {
                    item(key = "search_empty_prompt") {
                        MessageState(message = "Search for songs, artists, albums, or playlists.")
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryHeader(onClear: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = PAGE_GUTTER, end = 8.dp, top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Recent Searches",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onClear) {
            Text("Clear")
        }
    }
}

@Composable
private fun QueryHistoryRow(
    text: String,
    onClick: () -> Unit,
    onRemove: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = PAGE_GUTTER, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.History,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onRemove) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Remove",
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun SearchHistoryRow(
    entry: SearchHistoryEntity,
    onClick: () -> Unit,
    onRemove: () -> Unit,
) {
    val artShape = if (entry.entityType == EntityType.ARTIST) CircleShape else RoundedCornerShape(8.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = PAGE_GUTTER, end = 6.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(artShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            if (!entry.artworkUrl.isNullOrBlank()) {
                AsyncImage(
                    model = entry.artworkUrl,
                    contentDescription = entry.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.title,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (entry.subtitle.isNotBlank()) {
                Text(
                    text = entry.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        IconButton(onClick = onRemove) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Remove",
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun TopTrackResultCard(
    song: Song,
    onPlay: () -> Unit,
    onPlaylist: () -> Unit,
    onLongPress: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PAGE_GUTTER, vertical = 8.dp)
            .longPressMenuClickable(onClick = onPlay, onLongClick = onLongPress),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    .thumbnailBorder(RoundedCornerShape(10.dp)),
            ) {
                if (!song.thumbnailUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = song.thumbnailUrl,
                        contentDescription = song.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "TOP RESULT",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onPlay) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Play",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            RowMoreButton(onClick = onPlaylist)
        }
    }
}

@Composable
private fun BrowseResultRow(
    item: BrowseItem,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
) {
    val shape = if (item.type == BrowseType.ARTIST) CircleShape else RoundedCornerShape(8.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .longPressMenuClickable(onClick = onClick, onLongClick = onLongPress)
            .padding(start = PAGE_GUTTER, end = 6.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .thumbnailBorder(shape),
        ) {
            if (!item.thumbnailUrl.isNullOrBlank()) {
                AsyncImage(
                    model = item.thumbnailUrl,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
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
        RowMoreButton(onClick = onLongPress)
    }
}
