package com.music.leftmusic.ui.spotify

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.music.leftmusic.data.model.Account
import com.music.leftmusic.data.model.BrowseItem
import com.music.leftmusic.data.model.BrowseType
import com.music.leftmusic.data.model.EntityType
import com.music.leftmusic.data.model.MoodGenre
import com.music.leftmusic.data.model.MoodGenreSection
import com.music.leftmusic.data.model.ROW_ART_PX
import com.music.leftmusic.data.model.SearchFilter
import com.music.leftmusic.data.model.SearchHistoryEntity
import com.music.leftmusic.data.model.SearchResult
import com.music.leftmusic.data.model.Song
import com.music.leftmusic.data.model.TopPickMood
import com.music.leftmusic.data.model.UiState
import com.music.leftmusic.data.model.artworkAt
import com.music.leftmusic.ui.SearchSource
import com.music.leftmusic.ui.components.MessageState
import com.music.leftmusic.ui.components.longPressMenuClickable
import com.music.leftmusic.ui.components.songListSkeleton

@Composable
fun SpotifySearchScreen(
    account: Account?,
    onOpenAccount: () -> Unit,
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
    onTopResultPlay: (Song) -> Unit,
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
    contentPadding: PaddingValues,
    libraryResults: UiState<List<Song>>? = null,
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
    var searchActive by remember { mutableStateOf(false) }

    val isSearchingMode = searchActive || query.isNotBlank() || results != null ||
        searchSource != SearchSource.YOUTUBE

    LaunchedEffect(scrollResetTrigger) {
        if (scrollResetTrigger > 0) listState.scrollToItem(0)
    }

    LaunchedEffect(focusRequested) {
        if (focusRequested) {
            onFocusHandled()
        }
    }

    LaunchedEffect(searchActive) {
        if (searchActive) {
            runCatching { focusRequester.requestFocus() }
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
        if (nearEnd && !loadingMore && searchSource == SearchSource.YOUTUBE && results is UiState.Success) {
            onLoadMore()
        }
    }

    val exploreCategories = remember(exploreState) {
        (exploreState as? UiState.Success)?.data?.flatMap { it.items }.orEmpty()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpotifyColors.Background)
            .statusBarsPadding(),
    ) {
        if (!isSearchingMode) {
            // Spotify Idle Search Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SpotifyProfileAvatar(account = account, onClick = onOpenAccount)
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "Search",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                    ),
                    color = SpotifyColors.TextPrimary,
                )
            }

            // Iconic Spotify Bright White Search Box
            Surface(
                onClick = { searchActive = true },
                shape = RoundedCornerShape(6.dp),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(48.dp)
                    .testTag("spotify_search_box"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = Color(0xFF121212),
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "What do you want to listen to?",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                        ),
                        color = Color(0xFF535353),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        } else {
            // Active Search Input Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E1E1E))
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = {
                        onQueryChange("")
                        onSearchSourceChange(SearchSource.YOUTUBE)
                        searchActive = false
                    },
                    modifier = Modifier.testTag("spotify_search_back"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(SpotifyColors.Card)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (query.isEmpty()) {
                        Text(
                            text = when (searchSource) {
                                SearchSource.LIBRARY -> "Search your library"
                                SearchSource.ADDONS -> "Search addons"
                                SearchSource.YOUTUBE -> "What do you want to listen to?"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = SpotifyColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = Color.White,
                            fontSize = 15.sp,
                        ),
                        cursorBrush = SolidColor(SpotifyColors.Green),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                            .testTag("spotify_search_input"),
                    )
                }
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear",
                            tint = Color.White,
                        )
                    }
                }
            }

            // Source switcher pills (YouTube Music / Library / Addons)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val sources = listOf(
                    SearchSource.YOUTUBE to "Catalog",
                    SearchSource.LIBRARY to "Your Library",
                    SearchSource.ADDONS to "Addons",
                )
                items(sources, key = { it.first.name }) { (src, label) ->
                    SpotifyFilterPill(
                        label = label,
                        selected = src == searchSource,
                        onClick = { onSearchSourceChange(src) },
                    )
                }
            }
        }

        // Filter chips when showing YouTube search results
        if (searchSource == SearchSource.YOUTUBE && results != null) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(SearchFilter.entries, key = { it.name }) { item ->
                    SpotifyFilterPill(
                        label = item.label,
                        selected = item == filter,
                        onClick = { onFilterChange(item) },
                    )
                }
            }
        }

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(
                top = 6.dp,
                bottom = contentPadding.calculateBottomPadding() + 20.dp,
            ),
            modifier = Modifier.fillMaxSize(),
        ) {
            when {
                !isSearchingMode -> {
                    // Recent Searches snippet if present
                    if (history.isNotEmpty()) {
                        item(key = "sp_idle_history_hdr") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Recent searches",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                    ),
                                    color = SpotifyColors.TextPrimary,
                                )
                                TextButton(onClick = onHistoryClear) {
                                    Text("Clear", color = SpotifyColors.TextSecondary)
                                }
                            }
                        }
                        items(history.take(3), key = { "sp_idle_h_${it.id}" }) { entry ->
                            SpotifyHistoryRow(
                                entry = entry,
                                onClick = { onHistoryClick(entry) },
                                onRemove = { onHistoryRemove(entry.id) },
                            )
                        }
                    }

                    // Spotify "Browse all" Colorful 2-Column Category Grid
                    item(key = "sp_browse_all_hdr") {
                        Text(
                            text = "Browse all",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                            ),
                            color = SpotifyColors.TextPrimary,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 10.dp),
                        )
                    }

                    if (exploreCategories.isNotEmpty()) {
                        val pairs = exploreCategories.take(24).chunked(2)
                        itemsIndexed(pairs, key = { idx, _ -> "sp_cat_row_$idx" }) { rowIdx, pair ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                pair.forEachIndexed { colIdx, cat ->
                                    val colorIdx = rowIdx * 2 + colIdx
                                    val tileColor = cat.stripeColor?.let { Color(it.toInt()) }
                                        ?: spotifyCategoryColor(colorIdx)
                                    SpotifyBrowseCategoryCard(
                                        title = cat.title,
                                        artworkUrl = cat.thumbnailUrl,
                                        backgroundColor = tileColor,
                                        onClick = { onCategoryClick(cat) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    } else {
                        // Immediate vibrant fallback backed by real TopPickMood stations!
                        val moods = TopPickMood.entries.chunked(2)
                        itemsIndexed(moods, key = { idx, _ -> "sp_mood_row_$idx" }) { rowIdx, pair ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                pair.forEachIndexed { colIdx, mood ->
                                    val title = mood.name.split('_').joinToString(" ") { p ->
                                        p.lowercase().replaceFirstChar { it.uppercaseChar() }
                                    }
                                    SpotifyBrowseCategoryCard(
                                        title = title,
                                        artworkUrl = null,
                                        backgroundColor = spotifyCategoryColor(rowIdx * 2 + colIdx),
                                        onClick = { onMoodClick(mood, title) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                searchSource == SearchSource.LIBRARY -> {
                    when (libraryResults) {
                        null -> item(key = "sp_lib_hint") {
                            MessageState(message = "Type to search songs in your library.")
                        }
                        is UiState.Loading -> songListSkeleton(count = 8)
                        is UiState.Error -> item(key = "sp_lib_err") {
                            MessageState(message = libraryResults.message)
                        }
                        is UiState.Success -> {
                            val songs = libraryResults.data
                            if (songs.isEmpty()) {
                                item(key = "sp_lib_empty") {
                                    MessageState(message = "No matching songs in your library.")
                                }
                            } else {
                                itemsIndexed(songs, key = { i, s -> "sp_lib_${s.videoId}_$i" }) { index, song ->
                                    val blocked = isBlocked(song)
                                    SpotifyTrackRow(
                                        song = song,
                                        isCurrent = currentSong?.videoId == song.videoId,
                                        isPlaying = isPlaying,
                                        onClick = {
                                            if (blocked) onBlockedSongClick(song)
                                            else onLibrarySongClick(songs, index)
                                        },
                                        onMoreClick = { onSongLongPress(song) },
                                        modifier = Modifier.alpha(if (blocked) 0.45f else 1f),
                                    )
                                }
                            }
                        }
                    }
                }

                searchSource == SearchSource.ADDONS -> {
                    when (addonResults) {
                        null -> {
                            if (addonHistory.isNotEmpty()) {
                                item(key = "sp_addon_hdr") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "Recent searches",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = SpotifyColors.TextPrimary,
                                        )
                                        TextButton(onClick = onAddonHistoryClear) {
                                            Text("Clear", color = SpotifyColors.TextSecondary)
                                        }
                                    }
                                }
                                items(addonHistory, key = { "sp_ah_$it" }) { term ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onAddonHistoryClick(term) }
                                            .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.History,
                                            contentDescription = null,
                                            tint = SpotifyColors.TextSecondary,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Text(
                                            text = term,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = SpotifyColors.TextPrimary,
                                            modifier = Modifier.weight(1f),
                                        )
                                        IconButton(onClick = { onAddonHistoryRemove(term) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Remove",
                                                tint = SpotifyColors.TextSecondary,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            } else {
                                item(key = "sp_addon_hint") {
                                    MessageState(message = "Search configured music addons.")
                                }
                            }
                        }
                        is UiState.Loading -> songListSkeleton(count = 8)
                        is UiState.Error -> item(key = "sp_addon_err") {
                            MessageState(message = addonResults.message)
                        }
                        is UiState.Success -> {
                            val songs = addonResults.data
                            if (songs.isEmpty()) {
                                item(key = "sp_addon_empty") {
                                    MessageState(message = "No matching addon tracks.")
                                }
                            } else {
                                itemsIndexed(songs, key = { i, s -> "sp_add_${s.videoId}_$i" }) { index, song ->
                                    val blocked = isBlocked(song)
                                    SpotifyTrackRow(
                                        song = song,
                                        isCurrent = currentSong?.videoId == song.videoId,
                                        isPlaying = isPlaying,
                                        onClick = {
                                            if (blocked) onBlockedSongClick(song)
                                            else onSongClick(songs, index)
                                        },
                                        onMoreClick = { onSongLongPress(song) },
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
                        is UiState.Error -> item(key = "sp_res_err") {
                            MessageState(
                                message = results.message,
                                actionLabel = "Retry",
                                onAction = onSubmit,
                            )
                        }
                        is UiState.Success -> {
                            val items = results.data
                            if (items.isEmpty()) {
                                item(key = "sp_res_empty") {
                                    MessageState(message = "No results found for \"$query\".")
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
                                    key = { index, r ->
                                        when (r) {
                                            is SearchResult.TopTrack -> "sp_top_${r.song.videoId}_$index"
                                            is SearchResult.Track -> "sp_trk_${r.song.videoId}_$index"
                                            is SearchResult.Browse -> "sp_brw_${r.item.browseId}_$index"
                                        }
                                    },
                                ) { _, result ->
                                    when (result) {
                                        is SearchResult.TopTrack -> {
                                            val blocked = isBlocked(result.song)
                                            SpotifyTopResultCard(
                                                song = result.song,
                                                isCurrent = currentSong?.videoId == result.song.videoId,
                                                onPlay = {
                                                    if (blocked) onBlockedSongClick(result.song)
                                                    else onTopResultPlay(result.song)
                                                },
                                                onMoreClick = { onSongLongPress(result.song) },
                                            )
                                        }
                                        is SearchResult.Track -> {
                                            val blocked = isBlocked(result.song)
                                            val songIdx = trackSongs.indexOfFirst { it.videoId == result.song.videoId }
                                                .coerceAtLeast(0)
                                            SpotifyTrackRow(
                                                song = result.song,
                                                isCurrent = currentSong?.videoId == result.song.videoId,
                                                isPlaying = isPlaying,
                                                onClick = {
                                                    if (blocked) onBlockedSongClick(result.song)
                                                    else onSongClick(trackSongs, songIdx)
                                                },
                                                onMoreClick = { onSongLongPress(result.song) },
                                                modifier = Modifier.alpha(if (blocked) 0.45f else 1f),
                                            )
                                        }
                                        is SearchResult.Browse -> {
                                            SpotifyBrowseResultRow(
                                                item = result.item,
                                                onClick = { onBrowseClick(result.item) },
                                                onLongPress = { onBrowseLongPress(result.item) },
                                            )
                                        }
                                    }
                                }
                                if (loadingMore) {
                                    item(key = "sp_search_loading_more") {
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
                }

                query.isNotBlank() -> {
                    if (suggestions.isNotEmpty()) {
                        items(suggestions, key = { "sp_sug_$it" }) { suggestion ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSuggestionClick(suggestion) }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = SpotifyColors.TextSecondary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(14.dp))
                                Text(
                                    text = suggestion,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = SpotifyColors.TextPrimary,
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
                        itemsIndexed(typeaheadResults, key = { idx, it -> "sp_ta_${idx}_${it.hashCode()}" }) { _, item ->
                            when (item) {
                                is SearchResult.Track -> {
                                    val idx = songs.indexOfFirst { it.videoId == item.song.videoId }.coerceAtLeast(0)
                                    SpotifyTrackRow(
                                        song = item.song,
                                        isCurrent = currentSong?.videoId == item.song.videoId,
                                        isPlaying = isPlaying,
                                        onClick = { onSongClick(songs, idx) },
                                        onMoreClick = { onTypeaheadLongPress(item.song) },
                                    )
                                }
                                is SearchResult.TopTrack -> {
                                    SpotifyTrackRow(
                                        song = item.song,
                                        isCurrent = currentSong?.videoId == item.song.videoId,
                                        isPlaying = isPlaying,
                                        onClick = { onTopResultPlay(item.song) },
                                        onMoreClick = { onTypeaheadLongPress(item.song) },
                                    )
                                }
                                is SearchResult.Browse -> {
                                    SpotifyBrowseResultRow(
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
                        item(key = "sp_hist_hdr") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Recent searches",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SpotifyColors.TextPrimary,
                                )
                                TextButton(onClick = onHistoryClear) {
                                    Text("Clear", color = SpotifyColors.TextSecondary)
                                }
                            }
                        }
                        items(history, key = { "sp_h_${it.id}" }) { entry ->
                            SpotifyHistoryRow(
                                entry = entry,
                                onClick = { onHistoryClick(entry) },
                                onRemove = { onHistoryRemove(entry.id) },
                            )
                        }
                    } else {
                        item(key = "sp_search_empty_active") {
                            MessageState(message = "Play what you love. Search for artists, songs, albums, and playlists.")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpotifyBrowseCategoryCard(
    title: String,
    artworkUrl: String?,
    backgroundColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(98.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick),
    ) {
        // Signature Spotify tilted artwork peeking out at bottom-right
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 14.dp, y = 8.dp)
                .size(68.dp)
                .rotate(24f)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.Black.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center,
        ) {
            if (!artworkUrl.isNullOrBlank()) {
                AsyncImage(
                    model = artworkUrl.artworkAt(ROW_ART_PX),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.45f),
                    modifier = Modifier.size(30.dp),
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 15.5.sp,
                lineHeight = 19.sp,
            ),
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 12.dp, top = 12.dp, end = 44.dp),
        )
    }
}

@Composable
private fun SpotifyTopResultCard(
    song: Song,
    isCurrent: Boolean,
    onPlay: () -> Unit,
    onMoreClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = SpotifyColors.CardSubtle,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .longPressMenuClickable(onClick = onPlay, onLongClick = onMoreClick),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(SpotifyColors.Card),
                contentAlignment = Alignment.Center,
            ) {
                if (!song.thumbnailUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = song.thumbnailUrl.artworkAt(ROW_ART_PX),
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
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                    ),
                    color = SpotifyColors.Green,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (isCurrent) SpotifyColors.Green else SpotifyColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Song • ${song.artist}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SpotifyColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(
                onClick = onPlay,
                shape = CircleShape,
                color = SpotifyColors.Green,
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Play",
                        tint = Color.Black,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SpotifyBrowseResultRow(
    item: BrowseItem,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
) {
    val shape = if (item.type == BrowseType.ARTIST) CircleShape else RoundedCornerShape(4.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .longPressMenuClickable(onClick = onClick, onLongClick = onLongPress)
            .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(shape)
                .background(SpotifyColors.Card),
            contentAlignment = Alignment.Center,
        ) {
            if (!item.thumbnailUrl.isNullOrBlank()) {
                AsyncImage(
                    model = item.thumbnailUrl.artworkAt(ROW_ART_PX),
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = SpotifyColors.TextMuted,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                ),
                color = SpotifyColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val sub = item.subtitle.ifBlank {
                item.type.name.lowercase().replaceFirstChar { it.uppercaseChar() }
            }
            Text(
                text = sub,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                color = SpotifyColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(onClick = onLongPress, modifier = Modifier.size(48.dp)) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = "More",
                tint = SpotifyColors.TextSecondary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun SpotifyHistoryRow(
    entry: SearchHistoryEntity,
    onClick: () -> Unit,
    onRemove: () -> Unit,
) {
    val artShape = if (entry.entityType == EntityType.ARTIST) CircleShape else RoundedCornerShape(4.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 16.dp, end = 4.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(artShape)
                .background(SpotifyColors.Card),
            contentAlignment = Alignment.Center,
        ) {
            if (!entry.artworkUrl.isNullOrBlank()) {
                AsyncImage(
                    model = entry.artworkUrl.artworkAt(ROW_ART_PX),
                    contentDescription = entry.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = SpotifyColors.TextSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.title,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                color = SpotifyColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (entry.subtitle.isNotBlank()) {
                Text(
                    text = entry.subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    color = SpotifyColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        IconButton(onClick = onRemove, modifier = Modifier.size(44.dp)) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Remove",
                tint = SpotifyColors.TextSecondary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
