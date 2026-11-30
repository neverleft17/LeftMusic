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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.music.leftmusic.data.model.CARD_ART_PX
import com.music.leftmusic.data.model.HomeShelf
import com.music.leftmusic.data.model.KeyedMix
import com.music.leftmusic.data.model.MoodGenre
import com.music.leftmusic.data.model.MoodGenreSection
import com.music.leftmusic.data.model.ShelfItem
import com.music.leftmusic.data.model.UiState
import com.music.leftmusic.data.model.artworkAt
import com.music.leftmusic.ui.components.LIBRARY_GRID_SPACING
import com.music.leftmusic.ui.components.MessageState
import com.music.leftmusic.ui.components.PAGE_GUTTER
import com.music.leftmusic.ui.components.songListSkeleton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    state: UiState<List<MoodGenreSection>>,
    listState: LazyListState,
    onCategoryClick: (MoodGenre) -> Unit,
    onRetry: () -> Unit,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    pullState: PullToRefreshState,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    PullToRefreshBox(
        isRefreshing = refreshing,
        onRefresh = onRefresh,
        state = pullState,
        modifier = modifier.fillMaxSize(),
    ) {
        LazyColumn(
            state = listState,
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(key = "explore:title") {
                Text(
                    text = "Explore",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = PAGE_GUTTER, vertical = 4.dp),
                )
            }

            when (state) {
                UiState.Loading -> songListSkeleton(count = 6, keyPrefix = "explore:skeleton")
                is UiState.Error -> item(key = "explore:error") {
                    MessageState(
                        message = state.message,
                        actionLabel = "Try again",
                        onAction = onRetry,
                    )
                }
                is UiState.Success -> {
                    state.data.forEachIndexed { secIdx, section ->
                        item(key = "explore:sec:$secIdx:${section.title}") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = PAGE_GUTTER),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = section.title,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                section.items.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        pair.forEach { category ->
                                            MoodGenreCard(
                                                category = category,
                                                onClick = { onCategoryClick(category) },
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MoodGenreCard(
    category: MoodGenre,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val stripe = category.stripeColor?.let { Color(it.toInt()) } ?: MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .height(64.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), shape)
            .clickable(onClick = onClick),
    ) {
        if (!category.thumbnailUrl.isNullOrBlank()) {
            AsyncImage(
                model = category.thumbnailUrl.artworkAt(CARD_ART_PX),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                alpha = 0.25f,
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Black.copy(alpha = 0.55f), Color.Black.copy(alpha = 0.25f)),
                        ),
                    ),
            )
        }
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(64.dp)
                    .background(stripe),
            )
            Text(
                text = category.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (!category.thumbnailUrl.isNullOrBlank()) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 12.dp),
            )
        }
    }
}

@Composable
fun MoodGenrePlaylistsScreen(
    title: String,
    state: UiState<List<HomeShelf>>,
    listState: LazyListState,
    onItemClick: (ShelfItem) -> Unit,
    onRetry: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        state = listState,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        item(key = "mood:title") {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = PAGE_GUTTER, vertical = 4.dp),
            )
        }
        when (state) {
            UiState.Loading -> songListSkeleton(count = 6, keyPrefix = "mood:skeleton")
            is UiState.Error -> item(key = "mood:error") {
                MessageState(
                    message = state.message,
                    actionLabel = "Try again",
                    onAction = onRetry,
                )
            }
            is UiState.Success -> {
                state.data.forEachIndexed { idx, shelf ->
                    item(key = "mood:shelf:$idx:${shelf.title}") {
                        HomeShelfSection(
                            shelf = shelf,
                            currentSong = null,
                            isPlaying = false,
                            onItemClick = onItemClick,
                            onItemLongPress = {},
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MixesScreen(
    title: String,
    state: UiState<List<KeyedMix>>,
    signedIn: Boolean,
    listState: LazyListState,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: (ShelfItem) -> Unit,
    onRetry: () -> Unit,
    onSignIn: () -> Unit,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    pullState: PullToRefreshState,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    PullToRefreshBox(
        isRefreshing = refreshing,
        onRefresh = onRefresh,
        state = pullState,
        modifier = modifier.fillMaxSize(),
    ) {
        LazyColumn(
            state = listState,
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(key = "mixes:title") {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = PAGE_GUTTER, vertical = 4.dp),
                )
            }
            if (!signedIn) {
                item(key = "mixes:signin") {
                    MessageState(
                        message = "Sign in to YouTube Music to see your personalized mixes and radio stations.",
                        actionLabel = "Sign in",
                        onAction = onSignIn,
                    )
                }
            } else {
                when (state) {
                    UiState.Loading -> songListSkeleton(count = 6, keyPrefix = "mixes:skeleton")
                    is UiState.Error -> item(key = "mixes:error") {
                        MessageState(
                            message = state.message,
                            actionLabel = "Try again",
                            onAction = onRetry,
                        )
                    }
                    is UiState.Success -> {
                        if (state.data.isEmpty()) {
                            item(key = "mixes:empty") {
                                MessageState(
                                    message = "No mixes available yet.",
                                    actionLabel = "Refresh",
                                    onAction = onRetry,
                                )
                            }
                        } else {
                            val rows = state.data.chunked(2)
                            items(rows.size, key = { "mixes:row:$it" }) { rowIdx ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = PAGE_GUTTER),
                                    horizontalArrangement = Arrangement.spacedBy(LIBRARY_GRID_SPACING),
                                ) {
                                    rows[rowIdx].forEach { mix ->
                                        ShelfSquareCard(
                                            item = mix.item,
                                            onClick = { onItemClick(mix.item) },
                                            onLongPress = { onItemLongPress(mix.item) },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    if (rows[rowIdx].size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
