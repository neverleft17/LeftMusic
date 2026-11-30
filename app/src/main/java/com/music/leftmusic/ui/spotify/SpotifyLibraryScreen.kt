package com.music.leftmusic.ui.spotify

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.music.leftmusic.data.model.Account
import com.music.leftmusic.data.model.CARD_ART_PX
import com.music.leftmusic.data.model.LibraryPage
import com.music.leftmusic.data.model.ROW_ART_PX
import com.music.leftmusic.data.model.ShelfItem
import com.music.leftmusic.data.model.UiState
import com.music.leftmusic.data.model.artworkAt
import com.music.leftmusic.ui.components.MessageState
import com.music.leftmusic.ui.components.longPressMenuClickable
import com.music.leftmusic.ui.components.songListSkeleton
import com.music.leftmusic.ui.screens.LibraryLink
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

private enum class SpotifyLibraryFilter(val label: String) {
    ALL("All"),
    PLAYLISTS("Playlists"),
    ALBUMS("Albums"),
    ARTISTS("Artists"),
    DOWNLOADED("Downloaded"),
}

private data class SpotifyLibraryEntry(
    val key: String,
    val title: String,
    val subtitle: String,
    val artworkUrl: String?,
    val isArtist: Boolean,
    val isPinned: Boolean = false,
    val isLiked: Boolean = false,
    val isDownload: Boolean = false,
    val icon: ImageVector? = null,
    val logo: DrawableResource? = null,
    val category: SpotifyLibraryFilter,
    val item: ShelfItem,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpotifyYourLibraryScreen(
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
    onSignIn: () -> Unit,
    onRetry: () -> Unit,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    pullState: PullToRefreshState,
    contentPadding: PaddingValues,
    links: List<LibraryLink>,
    deviceItems: List<ShelfItem>,
) {
    var activeFilter by rememberSaveable { mutableStateOf(SpotifyLibraryFilter.ALL) }
    var gridMode by rememberSaveable { mutableStateOf(false) }

    val allEntries = remember(state, links, deviceItems) {
        val list = mutableListOf<SpotifyLibraryEntry>()

        // Pinned quick links (Downloads, Local Music, Spotify Import, etc.)
        links.forEachIndexed { idx, link ->
            val titleLower = link.item.title.lowercase()
            val isDownload = titleLower.contains("download") || titleLower.contains("local")
            list += SpotifyLibraryEntry(
                key = "link_${link.item.browseId ?: idx}",
                title = link.item.title,
                subtitle = link.item.subtitle.ifBlank { if (isDownload) "On device" else "Collection" },
                artworkUrl = link.item.thumbnailUrl,
                isArtist = false,
                isPinned = isDownload,
                isDownload = isDownload,
                icon = link.icon,
                logo = link.logo,
                category = if (isDownload) SpotifyLibraryFilter.DOWNLOADED else SpotifyLibraryFilter.PLAYLISTS,
                item = link.item,
            )
        }

        // Device / Downloaded playlists & releases
        deviceItems.forEachIndexed { idx, item ->
            list += SpotifyLibraryEntry(
                key = "dev_${item.browseId ?: idx}",
                title = item.title,
                subtitle = item.subtitle.ifBlank { "Downloaded" },
                artworkUrl = item.thumbnailUrl,
                isArtist = false,
                isDownload = true,
                category = SpotifyLibraryFilter.DOWNLOADED,
                item = item,
            )
        }

        // YouTube Music Library shelves flattened into Spotify's unified Your Library list
        val shelves = (state as? UiState.Success)?.data?.shelves.orEmpty()
        shelves.forEachIndexed { sIdx, shelf ->
            val shelfTitle = shelf.title.lowercase()
            val shelfCategory = when {
                shelfTitle.contains("artist") || shelfTitle.contains("subscrip") -> SpotifyLibraryFilter.ARTISTS
                shelfTitle.contains("album") -> SpotifyLibraryFilter.ALBUMS
                else -> SpotifyLibraryFilter.PLAYLISTS
            }
            shelf.items.forEachIndexed { iIdx, item ->
                val isLiked = item.browseId == "VLLM" || item.title.equals("Liked Music", ignoreCase = true) ||
                    item.title.equals("Liked Songs", ignoreCase = true)
                val isArtist = shelfCategory == SpotifyLibraryFilter.ARTISTS || item.browseId?.startsWith("UC") == true
                val kindLabel = when {
                    isLiked -> "Playlist"
                    isArtist -> "Artist"
                    shelfCategory == SpotifyLibraryFilter.ALBUMS -> "Album"
                    else -> "Playlist"
                }
                val entry = SpotifyLibraryEntry(
                    key = "shelf_${sIdx}_${iIdx}_${item.browseId ?: item.title}",
                    title = if (isLiked) "Liked Songs" else item.title,
                    subtitle = if (item.subtitle.isNotBlank()) "$kindLabel • ${item.subtitle}" else kindLabel,
                    artworkUrl = item.thumbnailUrl,
                    isArtist = isArtist,
                    isPinned = isLiked,
                    isLiked = isLiked,
                    category = if (isArtist) SpotifyLibraryFilter.ARTISTS else shelfCategory,
                    item = item,
                )
                if (isLiked) {
                    list.add(0, entry)
                } else {
                    list += entry
                }
            }
        }
        list
    }

    val filteredEntries = remember(allEntries, activeFilter) {
        if (activeFilter == SpotifyLibraryFilter.ALL) allEntries
        else allEntries.filter { it.category == activeFilter }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpotifyColors.Background)
            .statusBarsPadding(),
    ) {
        // Sticky Spotify Your Library Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SpotifyProfileAvatar(account = account, onClick = onOpenAccount)
            Spacer(Modifier.width(12.dp))
            Text(
                text = "Your Library",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 23.sp,
                ),
                color = SpotifyColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onOpenHistory, modifier = Modifier.size(42.dp)) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = "Listening history",
                    tint = SpotifyColors.TextPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
            IconButton(onClick = onOpenSearch, modifier = Modifier.size(42.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search library",
                    tint = SpotifyColors.TextPrimary,
                    modifier = Modifier.size(24.dp),
                )
            }
            IconButton(
                onClick = onNewPlaylist,
                modifier = Modifier
                    .size(42.dp)
                    .testTag("spotify_library_new_playlist"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Create playlist",
                    tint = SpotifyColors.TextPrimary,
                    modifier = Modifier.size(26.dp),
                )
            }
        }

        // Filter Pills
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(SpotifyLibraryFilter.entries, key = { it.name }) { filter ->
                SpotifyFilterPill(
                    label = filter.label,
                    selected = filter == activeFilter,
                    onClick = { activeFilter = filter },
                    modifier = Modifier.testTag("spotify_lib_filter_${filter.name.lowercase()}"),
                )
            }
        }

        HorizontalDivider(
            color = Color.Black.copy(alpha = 0.6f),
            thickness = 1.dp,
        )

        PullToRefreshBox(
            isRefreshing = refreshing,
            onRefresh = onRefresh,
            state = pullState,
            modifier = Modifier.fillMaxSize(),
        ) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(
                    top = 4.dp,
                    bottom = contentPadding.calculateBottomPadding() + 20.dp,
                ),
                modifier = Modifier.fillMaxSize(),
            ) {
                // Sort & View Toggle Bar (Recents | Grid/List toggle)
                item(key = "sp_lib_sort_row") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapVert,
                                contentDescription = null,
                                tint = SpotifyColors.TextPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Recents",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                ),
                                color = SpotifyColors.TextPrimary,
                            )
                        }
                        IconButton(
                            onClick = { gridMode = !gridMode },
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("spotify_library_view_toggle"),
                        ) {
                            Icon(
                                imageVector = if (gridMode) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                                contentDescription = if (gridMode) "Switch to list view" else "Switch to grid view",
                                tint = SpotifyColors.TextPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                // Sign-in prompt if not signed in
                if (!signedIn) {
                    item(key = "sp_lib_signin") {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SpotifyColors.CardSubtle,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LibraryMusic,
                                    contentDescription = null,
                                    tint = SpotifyColors.Green,
                                    modifier = Modifier.size(36.dp),
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Sync your playlists and albums",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SpotifyColors.TextPrimary,
                                )
                                Spacer(Modifier.height(10.dp))
                                Button(
                                    onClick = onSignIn,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SpotifyColors.Green,
                                        contentColor = Color.Black,
                                    ),
                                    shape = CircleShape,
                                ) {
                                    Text("Sign in", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                if (signedIn && state is UiState.Loading && filteredEntries.isEmpty()) {
                    songListSkeleton(count = 6)
                } else if (signedIn && state is UiState.Error && filteredEntries.isEmpty()) {
                    item(key = "sp_lib_err") {
                        MessageState(
                            message = state.message,
                            actionLabel = "Retry",
                            onAction = onRetry,
                        )
                    }
                } else if (filteredEntries.isEmpty()) {
                    item(key = "sp_lib_empty") {
                        MessageState(message = "Nothing in this filter yet.")
                    }
                } else if (gridMode) {
                    val rows = filteredEntries.chunked(3)
                    items(rows, key = { "sp_grid_${it.first().key}" }) { row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            row.forEach { entry ->
                                SpotifyLibraryGridTile(
                                    entry = entry,
                                    onClick = { onShelfItemClick(entry.item) },
                                    onLongPress = { onShelfItemLongPress(entry.item) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            repeat(3 - row.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    items(filteredEntries, key = { it.key }) { entry ->
                        SpotifyLibraryListRow(
                            entry = entry,
                            onClick = { onShelfItemClick(entry.item) },
                            onLongPress = { onShelfItemLongPress(entry.item) },
                        )
                    }
                }

                // Bottom quick actions: Create Playlist + Import from Spotify
                item(key = "sp_lib_footer_actions") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                    ) {
                        SpotifyLibraryActionRow(
                            icon = Icons.Rounded.Add,
                            title = "Create playlist",
                            onClick = onNewPlaylist,
                        )
                        SpotifyLibraryActionRow(
                            icon = Icons.Rounded.Download,
                            title = "Import Spotify playlist",
                            onClick = onImportSpotifyPlaylist,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpotifyLibraryListRow(
    entry: SpotifyLibraryEntry,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .longPressMenuClickable(onClick = onClick, onLongClick = onLongPress)
            .padding(horizontal = 16.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SpotifyLibraryArtwork(
            entry = entry,
            modifier = Modifier.size(62.dp),
        )
        Spacer(Modifier.width(14.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = entry.title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.5.sp,
                ),
                color = SpotifyColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                if (entry.isPinned) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = "Pinned",
                        tint = SpotifyColors.Green,
                        modifier = Modifier.size(13.dp),
                    )
                }
                Text(
                    text = entry.subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                    color = SpotifyColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SpotifyLibraryGridTile(
    entry: SpotifyLibraryEntry,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.longPressMenuClickable(onClick = onClick, onLongClick = onLongPress),
        horizontalAlignment = if (entry.isArtist) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        SpotifyLibraryArtwork(
            entry = entry,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = entry.title,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.5.sp,
            ),
            color = SpotifyColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = if (entry.isArtist) TextAlign.Center else TextAlign.Start,
        )
        Text(
            text = entry.subtitle,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = SpotifyColors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = if (entry.isArtist) TextAlign.Center else TextAlign.Start,
        )
    }
}

@Composable
private fun SpotifyLibraryArtwork(
    entry: SpotifyLibraryEntry,
    modifier: Modifier = Modifier,
) {
    val shape = if (entry.isArtist) CircleShape else RoundedCornerShape(4.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .then(
                when {
                    entry.isLiked -> Modifier.background(
                        Brush.linearGradient(
                            listOf(SpotifyColors.LikedGradientStart, SpotifyColors.LikedGradientEnd),
                        ),
                    )
                    entry.isDownload && entry.artworkUrl.isNullOrBlank() -> Modifier.background(
                        Brush.linearGradient(
                            listOf(SpotifyColors.DownloadsGradientStart, SpotifyColors.DownloadsGradientEnd),
                        ),
                    )
                    else -> Modifier.background(SpotifyColors.Card)
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        when {
            entry.isLiked -> {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = "Liked Songs",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp),
                )
            }
            !entry.artworkUrl.isNullOrBlank() -> {
                AsyncImage(
                    model = entry.artworkUrl.artworkAt(CARD_ART_PX),
                    contentDescription = entry.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            entry.logo != null -> {
                Image(
                    painter = painterResource(entry.logo),
                    contentDescription = entry.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(26.dp),
                )
            }
            entry.icon != null -> {
                Icon(
                    imageVector = entry.icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                )
            }
            else -> {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = SpotifyColors.TextMuted,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
    }
}

@Composable
private fun SpotifyLibraryActionRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(62.dp)
                .clip(CircleShape)
                .background(SpotifyColors.Card),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = SpotifyColors.TextSecondary,
                modifier = Modifier.size(28.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 15.5.sp,
            ),
            color = SpotifyColors.TextPrimary,
        )
    }
}
