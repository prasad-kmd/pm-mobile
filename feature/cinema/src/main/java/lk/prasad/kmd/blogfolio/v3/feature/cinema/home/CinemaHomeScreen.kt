package lk.prasad.kmd.blogfolio.v3.feature.cinema.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil3.compose.AsyncImage
import lk.prasad.kmd.blogfolio.v3.core.model.CinemaTitle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CinemaHomeScreen(
    onNavigateToSearch: () -> Unit,
    onNavigateToDetail: (type: String, id: Int) -> Unit,
    onNavigateToPerson: (personId: Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CinemaHomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Movie, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Cinema Studio")
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToSearch) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                }
            )
        }
    ) { paddingValues ->
        when (val state = uiState) {
            is CinemaHomeUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is CinemaHomeUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.message, color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = { viewModel.refresh() }) {
                            Text("Retry")
                        }
                    }
                }
            }
            is CinemaHomeUiState.Success -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // Trending section
                    if (state.data.trending.isNotEmpty()) {
                        item {
                            CinemaSection(
                                title = "Trending Now",
                                titles = state.data.trending,
                                onTitleClick = onNavigateToDetail
                            )
                        }
                    }

                    // Popular section
                    if (state.data.popular.isNotEmpty()) {
                        item {
                            CinemaSection(
                                title = "Popular",
                                titles = state.data.popular,
                                onTitleClick = onNavigateToDetail
                            )
                        }
                    }

                    // Recently Added section
                    if (state.data.recentlyAdded.isNotEmpty()) {
                        item {
                            CinemaSection(
                                title = "Recently Added",
                                titles = state.data.recentlyAdded,
                                onTitleClick = onNavigateToDetail
                            )
                        }
                    }

                    // Watchlist section
                    if (state.data.watchlist.isNotEmpty()) {
                        item {
                            CinemaSection(
                                title = "My Watchlist",
                                titles = state.data.watchlist,
                                onTitleClick = onNavigateToDetail
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CinemaSection(
    title: String,
    titles: List<CinemaTitle>,
    onTitleClick: (type: String, id: Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(titles, key = { it.id }) { title ->
                CinemaTitleCard(
                    title = title,
                    onClick = { onTitleClick(title.type, title.tmdbId) }
                )
            }
        }
    }
}

@Composable
private fun CinemaTitleCard(
    title: CinemaTitle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.width(160.dp)
    ) {
        Column {
            // Poster
            AsyncImage(
                model = title.posterPath?.let { "https://image.tmdb.org/t/p/w342$it" },
                contentDescription = title.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(MaterialTheme.shapes.medium),
                contentScale = ContentScale.Crop
            )

            // Title and info
            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = title.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (title.type == "movie") Icons.Default.Movie else Icons.Default.Tv,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (title.voteAverage > 0) {
                        Text(
                            text = "⭐ ${String.format("%.1f", title.voteAverage)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    title.releaseDate?.let { date ->
                        Text(
                            text = date.take(4), // Year only
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
