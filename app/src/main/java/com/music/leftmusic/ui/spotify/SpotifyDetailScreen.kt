package com.music.leftmusic.ui.spotify

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.music.leftmusic.data.matchesSearch
import com.music.leftmusic.data.model.BrowseType
import com.music.leftmusic.data.model.CARD_ART_PX
import com.music.leftmusic.data.model.DetailPage
import com.music.leftmusic.data.model.HEADER_ART_PX
import com.music.leftmusic.data.model.HomeShelf
import com.music.leftmusic.data.model.ROW_ART_PX
import com.music.leftmusic.data.model.ShelfItem
import com.music.leftmusic.data.model.Song
import com.music.leftmusic.data.model.UiState
import com.music.leftmusic.data.model.artworkAt
import com.music.leftmusic.data.model.durationMillis
import com.music.leftmusic.data.sortedForLibrary
import com.music.leftmusic.data.useTrackTags
import com.music.leftmusic.data.settings.SongSort
import com.music.leftmusic.ui.components.MessageState
import com.music.leftmusic.ui.components.detailSkeleton
import com.music.leftmusic.ui.components.longPressMenuClickable
import com.music.leftmusic.ui.haptics.Haptic
import com.music.leftmusic.ui.haptics.rememberHaptics
import com.music.leftmusic.ui.screens.LocalFolder
import com.music.leftmusic.ui.screens.sortedForDetail
import com.music.leftmusic.ui.theme.ArtworkPalette
import com.music.leftmusic.ui.theme.rememberArtworkPalette

/**
 * Full Spotify Detail screen supporting Playlist, Album, Local Folder, and Artist pages.
 *
 * - Artist Page: Full-bleed hero photo with giant bottom-left artist name, monthly listeners,
 *   Follow pill + big Spotify Green circular Play button, numbered Popular tracks with "See more",
 *   Discography shelves, circular "Fans also like" artists, and dark About card.
 * - Album / Playlist Page: Dominant artwork vertical gradient fading into #121212, centered
 *   square artwork, left-aligned bold title & metadata, Save checkmark + Search + Sort + More
 *   action row with Shuffle and big Spotify Green circular Play button, and clean dark track list.
 */
@Composable
fun SpotifyDetailScreen(
    page: DetailPage,
    currentSong: Song?,
    isPlaying: Boolean,
    onBack: () -> Unit,
    onSongClick: (List<Song>, Int) -> Unit,
    onSongLongPress: (Song) -> Unit,
    onShuffle: (List<Song>) -> Unit,
    onPlay: (List<Song>) -> Unit,
    onSectionItemClick: (ShelfItem) -> Unit,
    onSectionItemLongPress: ((ShelfItem) -> Unit)? = null,
    onArtistClick: (String, String) -> Unit,
    onAddSuggested: (Song) -> Unit,
    onToggleLibrary: (() -> Unit)? = null,
    onToggleSubscription: (() -> Unit)? = null,
    onOpenSort: (() -> Unit)? = null,
    onOpenMore: (() -> Unit)? = null,
    onShareArtist: (() -> Unit)? = null,
    contentPadding: PaddingValues,
    listState: LazyListState = rememberLazyListState(),
    activeShelf: HomeShelf? = null,
    onActiveShelfChange: (HomeShelf?) -> Unit = {},
    songSort: SongSort = SongSort.DEFAULT,
    folder: LocalFolder? = null,
    reorder: (@Composable (ArtworkPalette) -> Unit)? = null,
) {
    val haptics = rememberHaptics()
    val isArtist = page.type == BrowseType.ARTIST
    val isAlbum = page.type == BrowseType.ALBUM

    val rawSongs = (page.songs as? UiState.Success)?.data.orEmpty()
    val folderSort = folder?.sort
    val songs = remember(rawSongs, songSort, folderSort) {
        if (folderSort != null) rawSongs.sortedForLibrary(folderSort) else rawSongs.sortedForDetail(songSort)
    }

    var searchOpen by rememberSaveable(page.browseId) { mutableStateOf(false) }
    var searchQuery by rememberSaveable(page.browseId) { mutableStateOf("") }
    var showAllPopular by rememberSaveable(page.browseId) { mutableStateOf(false) }

    BackHandler(enabled = searchOpen) {
        searchOpen = false
        searchQuery = ""
    }

    val filteredSongs = remember(songs, searchQuery) {
        if (searchQuery.isBlank()) songs
        else songs.filter { it.matchesSearch(searchQuery) }
    }
    val originalTrackNumbers = remember(rawSongs) {
        val byTag = rawSongs.useTrackTags()
        rawSongs.withIndex().associate { (i, s) -> s.videoId to ((if (byTag) s.trackNumber else null) ?: (i + 1)) }
    }

    val palette = rememberArtworkPalette(imageUrl = page.thumbnailUrl)
    val heroTint by animateColorAsState(
        targetValue = lerp(Color(0xFF282830), palette.wash, 0.8f),
        animationSpec = tween(380),
        label = "spDetailTint",
    )

    val isScrolled by remember(listState) {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 360
        }
    }
    val topBarBg by animateColorAsState(
        targetValue = if (isScrolled || activeShelf != null) lerp(SpotifyColors.Background, heroTint, 0.35f) else Color.Transparent,
        animationSpec = tween(220),
        label = "spDetailTopBar",
    )

    val isPlayingThisPage = currentSong != null && isPlaying && songs.any { it.videoId == currentSong.videoId }

    // If playlist reorder overlay is active, show it over Spotify dark palette
    if (reorder != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SpotifyColors.Background)
                .statusBarsPadding(),
        ) {
            reorder(palette)
        }
        return
    }

    // If viewing "See all" for an artist's discography shelf
    if (activeShelf != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SpotifyColors.Background),
        ) {
            LazyColumn(
                contentPadding = PaddingValues(
                    top = 96.dp,
                    bottom = contentPadding.calculateBottomPadding() + 24.dp,
                ),
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
            ) {
                itemsIndexed(activeShelf.items, key = { i, item -> "sp_sh_${item.browseId ?: i}" }) { _, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .longPressMenuClickable(
                                onClick = { onSectionItemClick(item) },
                                onLongClick = onSectionItemLongPress?.let { cb -> { cb(item) } },
                            )
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(SpotifyColors.Card),
                        ) {
                            if (!item.thumbnailUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = item.thumbnailUrl.artworkAt(ROW_ART_PX),
                                    contentDescription = item.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = SpotifyColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (item.subtitle.isNotBlank()) {
                                Text(
                                    text = item.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SpotifyColors.TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            SpotifyDetailStickyTopBar(
                title = activeShelf.title,
                showTitle = true,
                backgroundColor = SpotifyColors.ElevatedBackground,
                onBack = { onActiveShelfChange(null) },
            )
        }
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SpotifyColors.Background)
            .testTag(if (isArtist) "spotify_artist_page" else "spotify_detail_page"),
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(
                top = 0.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp,
            ),
            modifier = Modifier.fillMaxSize(),
        ) {
            if (isArtist) {
                // ---- SPOTIFY ARTIST HERO ----
                item(key = "sp_artist_hero") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(310.dp)
                            .background(heroTint),
                    ) {
                        if (!page.thumbnailUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = page.thumbnailUrl.artworkAt(HEADER_ART_PX),
                                contentDescription = page.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0f to Color.Black.copy(alpha = 0.35f),
                                        0.45f to Color.Transparent,
                                        0.78f to SpotifyColors.Background.copy(alpha = 0.72f),
                                        1f to SpotifyColors.Background,
                                    ),
                                ),
                        )
                        Text(
                            text = page.title,
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 38.sp,
                                lineHeight = 42.sp,
                                letterSpacing = (-0.8).sp,
                            ),
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                        )
                    }
                }

                // ---- ARTIST LISTENERS & ACTION ROW ----
                item(key = "sp_artist_actions") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                    ) {
                        val audienceText = page.monthlyListenerCount
                            ?: page.subscriberCountText
                            ?: page.subtitle.takeIf { it.isNotBlank() && !it.equals("Artist", ignoreCase = true) }
                        if (!audienceText.isNullOrBlank()) {
                            Text(
                                text = audienceText,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                color = SpotifyColors.TextSecondary,
                            )
                            Spacer(Modifier.height(10.dp))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // Follow / Following Outlined Pill
                            val subscription = page.subscription
                            if (subscription != null && onToggleSubscription != null) {
                                Surface(
                                    onClick = {
                                        haptics.play(Haptic.Select)
                                        onToggleSubscription()
                                    },
                                    shape = CircleShape,
                                    color = Color.Transparent,
                                    border = BorderStroke(
                                        1.dp,
                                        if (subscription.subscribed) Color.White else SpotifyColors.TextSecondary,
                                    ),
                                ) {
                                    Text(
                                        text = if (subscription.subscribed) "Following" else "Follow",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                        ),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                            }

                            if (onShareArtist != null) {
                                IconButton(onClick = onShareArtist) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = "Share artist",
                                        tint = SpotifyColors.TextSecondary,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }

                            Spacer(Modifier.weight(1f))

                            if (songs.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        haptics.play(Haptic.Select)
                                        onShuffle(songs)
                                    },
                                    modifier = Modifier.size(44.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shuffle,
                                        contentDescription = "Shuffle",
                                        tint = SpotifyColors.TextSecondary,
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                SpotifyGreenPlayFab(
                                    isPlaying = isPlayingThisPage,
                                    onClick = {
                                        haptics.play(Haptic.Select)
                                        onPlay(songs)
                                    },
                                )
                            }
                        }
                    }
                }

                // ---- ARTIST POPULAR TRACKS ----
                when (val songState = page.songs) {
                    is UiState.Loading -> {
                        detailSkeleton()
                    }
                    is UiState.Error -> {
                        item(key = "sp_artist_err") {
                            MessageState(message = songState.message)
                        }
                    }
                    is UiState.Success -> {
                        if (songs.isNotEmpty()) {
                            item(key = "sp_artist_pop_hdr") {
                                Text(
                                    text = "Popular",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 19.sp,
                                    ),
                                    color = SpotifyColors.TextPrimary,
                                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp),
                                )
                            }
                            val visibleCount = if (showAllPopular) songs.size else minOf(5, songs.size)
                            itemsIndexed(
                                items = songs.take(visibleCount),
                                key = { idx, s -> "sp_pop_${s.videoId}_$idx" },
                            ) { index, song ->
                                SpotifyTrackRow(
                                    song = song,
                                    isCurrent = currentSong?.videoId == song.videoId,
                                    isPlaying = isPlaying,
                                    trackNumber = index + 1,
                                    showArtwork = true,
                                    onClick = { onSongClick(songs, index) },
                                    onMoreClick = { onSongLongPress(song) },
                                )
                            }
                            if (songs.size > 5) {
                                item(key = "sp_artist_see_more") {
                                    Surface(
                                        onClick = { showAllPopular = !showAllPopular },
                                        shape = CircleShape,
                                        color = Color.Transparent,
                                        border = BorderStroke(1.dp, SpotifyColors.TextMuted),
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    ) {
                                        Text(
                                            text = if (showAllPopular) "Show less" else "See more",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ---- ARTIST SECTIONS (Discography, Singles, Videos, Fans Also Like) ----
                page.sections.forEachIndexed { sIdx, shelf ->
                    if (shelf.items.isNotEmpty()) {
                        item(key = "sp_art_sec_${sIdx}_${shelf.title}") {
                            val looksLikeArtists = shelf.title.contains("fan", ignoreCase = true) ||
                                shelf.title.contains("similar", ignoreCase = true) ||
                                shelf.title.contains("artist", ignoreCase = true) ||
                                shelf.items.firstOrNull()?.browseId?.startsWith("UC") == true

                            Column(
                                modifier = Modifier.padding(top = 22.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = shelf.title,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 19.sp,
                                        ),
                                        color = SpotifyColors.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (shelf.items.size > 4) {
                                        Text(
                                            text = "See all",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = SpotifyColors.TextSecondary,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .clickable { onActiveShelfChange(shelf) }
                                                .padding(4.dp),
                                        )
                                    }
                                }

                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    items(shelf.items, key = { "sp_as_${shelf.title}_${it.browseId ?: it.videoId ?: it.title}" }) { item ->
                                        SpotifyCarouselCard(
                                            item = item,
                                            isArtist = looksLikeArtists,
                                            onClick = { onSectionItemClick(item) },
                                            onLongPress = onSectionItemLongPress?.let { cb -> { cb(item) } },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ---- ARTIST ABOUT CARD ----
                if (!page.description.isNullOrBlank()) {
                    item(key = "sp_artist_about") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, top = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "About",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                ),
                                color = SpotifyColors.TextPrimary,
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SpotifyColors.CardSubtle,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = page.description!!,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            lineHeight = 21.sp,
                                        ),
                                        color = SpotifyColors.TextSecondary,
                                        maxLines = 6,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // ---- SPOTIFY ALBUM / PLAYLIST HEADER ----
                item(key = "sp_release_header") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    0f to heroTint,
                                    0.72f to lerp(heroTint, SpotifyColors.Background, 0.72f),
                                    1f to SpotifyColors.Background,
                                ),
                            )
                            .statusBarsPadding()
                            .padding(top = 56.dp, start = 16.dp, end = 16.dp, bottom = 12.dp),
                    ) {
                        // Inline "Find in playlist/album" bar when search is toggled
                        if (searchOpen) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp)
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Box(modifier = Modifier.weight(1f)) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = if (isAlbum) "Find in album" else "Find in playlist",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White.copy(alpha = 0.7f),
                                        )
                                    }
                                    BasicTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                                        cursorBrush = SolidColor(SpotifyColors.Green),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                if (searchQuery.isNotEmpty()) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear",
                                        tint = Color.White,
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clickable { searchQuery = "" },
                                    )
                                }
                            }
                        }

                        // Centered 216dp Square Artwork with deep Spotify drop shadow
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .size(216.dp)
                                .shadow(24.dp, RoundedCornerShape(4.dp))
                                .clip(RoundedCornerShape(4.dp))
                                .background(SpotifyColors.Card),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (!page.thumbnailUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = page.thumbnailUrl.artworkAt(CARD_ART_PX),
                                    contentDescription = page.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = SpotifyColors.TextMuted,
                                    modifier = Modifier.size(64.dp),
                                )
                            }
                        }

                        Spacer(Modifier.height(22.dp))

                        // Left-aligned Bold Title
                        Text(
                            text = page.title,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 24.sp,
                                letterSpacing = (-0.4).sp,
                            ),
                            color = SpotifyColors.TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )

                        Spacer(Modifier.height(6.dp))

                        // Creator / Artist & Metadata
                        val firstArtist = songs.firstOrNull()?.artists?.firstOrNull()
                        val subtitleLine = page.subtitle.ifBlank {
                            if (isAlbum) songs.firstOrNull()?.artist.orEmpty() else "Playlist"
                        }
                        if (subtitleLine.isNotBlank()) {
                            Text(
                                text = subtitleLine,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                ),
                                color = SpotifyColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.clickable(enabled = firstArtist?.browseId != null) {
                                    firstArtist?.browseId?.let { id -> onArtistClick(id, firstArtist.name) }
                                },
                            )
                        }

                        val totalMs = remember(songs) { songs.sumOf { it.durationMillis() ?: 0L } }
                        val metaParts = buildList {
                            add(if (isAlbum) "Album" else "Playlist")
                            if (songs.isNotEmpty()) add("${songs.size} songs")
                            if (totalMs > 0L) add(formatReleaseDuration(totalMs))
                        }
                        Text(
                            text = metaParts.joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                            color = SpotifyColors.TextSecondary,
                            modifier = Modifier.padding(top = 2.dp),
                        )

                        Spacer(Modifier.height(14.dp))

                        // Iconic Spotify Release Action Row: Save | Search | Sort | More  ----  Shuffle | Big Green Play FAB
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val libraryState = page.library
                            if (libraryState != null && onToggleLibrary != null) {
                                IconButton(
                                    onClick = {
                                        haptics.play(Haptic.Select)
                                        onToggleLibrary()
                                    },
                                    modifier = Modifier.size(42.dp),
                                ) {
                                    Icon(
                                        imageVector = if (libraryState.saved) Icons.Rounded.CheckCircle else Icons.Rounded.AddCircleOutline,
                                        contentDescription = if (libraryState.saved) "Remove from library" else "Save to library",
                                        tint = if (libraryState.saved) SpotifyColors.Green else SpotifyColors.TextSecondary,
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                            }

                            if (songs.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        searchOpen = !searchOpen
                                        if (!searchOpen) searchQuery = ""
                                    },
                                    modifier = Modifier.size(42.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = "Find in list",
                                        tint = if (searchOpen) SpotifyColors.Green else SpotifyColors.TextSecondary,
                                        modifier = Modifier.size(23.dp),
                                    )
                                }
                            }

                            if (onOpenSort != null) {
                                IconButton(
                                    onClick = onOpenSort,
                                    modifier = Modifier.size(42.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Sort,
                                        contentDescription = "Sort",
                                        tint = SpotifyColors.TextSecondary,
                                        modifier = Modifier.size(23.dp),
                                    )
                                }
                            }

                            if (onOpenMore != null) {
                                IconButton(
                                    onClick = onOpenMore,
                                    modifier = Modifier.size(42.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MoreVert,
                                        contentDescription = "More options",
                                        tint = SpotifyColors.TextSecondary,
                                        modifier = Modifier.size(23.dp),
                                    )
                                }
                            }

                            Spacer(Modifier.weight(1f))

                            if (songs.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        haptics.play(Haptic.Select)
                                        onShuffle(filteredSongs.ifEmpty { songs })
                                    },
                                    modifier = Modifier.size(44.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shuffle,
                                        contentDescription = "Shuffle",
                                        tint = SpotifyColors.TextSecondary,
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                SpotifyGreenPlayFab(
                                    isPlaying = isPlayingThisPage,
                                    onClick = {
                                        haptics.play(Haptic.Select)
                                        onPlay(filteredSongs.ifEmpty { songs })
                                    },
                                )
                            }
                        }
                    }
                }

                // ---- TRACK LIST ----
                when (val songState = page.songs) {
                    is UiState.Loading -> detailSkeleton()
                    is UiState.Error -> {
                        item(key = "sp_rel_err") {
                            MessageState(message = songState.message)
                        }
                    }
                    is UiState.Success -> {
                        if (filteredSongs.isEmpty()) {
                            item(key = "sp_rel_empty") {
                                MessageState(
                                    message = if (searchQuery.isNotBlank()) "No matching tracks." else "No tracks in this collection.",
                                )
                            }
                        } else {
                            itemsIndexed(
                                items = filteredSongs,
                                key = { idx, s -> "sp_rel_trk_${s.videoId}_$idx" },
                            ) { index, song ->
                                SpotifyTrackRow(
                                    song = song,
                                    isCurrent = currentSong?.videoId == song.videoId,
                                    isPlaying = isPlaying,
                                    trackNumber = if (isAlbum) originalTrackNumbers[song.videoId] ?: (index + 1) else null,
                                    showArtwork = !isAlbum,
                                    onClick = { onSongClick(filteredSongs, index) },
                                    onMoreClick = { onSongLongPress(song) },
                                )
                            }
                        }
                    }
                }

                // ---- SUGGESTED SONGS (Playlist Recommendations) ----
                if (page.suggestedSongs.isNotEmpty()) {
                    item(key = "sp_sug_hdr") {
                        Text(
                            text = "Recommended based on this playlist",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                            ),
                            color = SpotifyColors.TextPrimary,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 8.dp),
                        )
                    }
                    itemsIndexed(page.suggestedSongs, key = { i, s -> "sp_sug_${s.videoId}_$i" }) { _, song ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 12.dp, top = 7.dp, bottom = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(SpotifyColors.Card),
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
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = song.title,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.5.sp),
                                    color = SpotifyColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = song.artist,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SpotifyColors.TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Surface(
                                onClick = { onAddSuggested(song) },
                                shape = CircleShape,
                                color = Color.Transparent,
                                border = BorderStroke(1.dp, SpotifyColors.TextSecondary),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Add",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = "Add",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sticky Spotify Top Bar (Back arrow + fading title on scroll)
        SpotifyDetailStickyTopBar(
            title = page.title,
            showTitle = isScrolled,
            backgroundColor = topBarBg,
            onBack = onBack,
        )
    }
}

@Composable
private fun SpotifyDetailStickyTopBar(
    title: String,
    showTitle: Boolean,
    backgroundColor: Color,
    onBack: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .statusBarsPadding()
            .height(54.dp)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(if (!showTitle) Color.Black.copy(alpha = 0.35f) else Color.Transparent)
                .testTag("spotify_detail_back"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = Color.White,
            )
        }
        Spacer(Modifier.width(10.dp))
        if (showTitle) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SpotifyGreenPlayFab(
    isPlaying: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = SpotifyColors.Green,
        modifier = Modifier
            .size(54.dp)
            .testTag("spotify_detail_play_fab"),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (isPlaying) "Pause" else "Play",
                tint = Color.Black,
                modifier = Modifier.size(32.dp),
            )
        }
    }
}

private fun formatReleaseDuration(totalMs: Long): String {
    val totalMin = (totalMs / 60_000L).toInt()
    val hours = totalMin / 60
    val mins = totalMin % 60
    return if (hours > 0) "${hours}h ${mins}m" else "$mins min"
}
