package lk.prasad.kmd.blogfolio.v3.feature.home.search

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import lk.prasad.kmd.blogfolio.v3.core.designsystem.components.ContentCard
import lk.prasad.kmd.blogfolio.v3.core.designsystem.components.EmptyState
import lk.prasad.kmd.blogfolio.v3.core.designsystem.components.LoadingState

/**
 * Full-text search screen across all content types.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    onNavigateToContent: (slug: String, type: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    Column(modifier = modifier.fillMaxSize()) {
        // Search Bar
        SearchBar(
            query = searchQuery,
            onQueryChange = { viewModel.updateSearchQuery(it) },
            onSearch = { viewModel.search() },
            active = false,
            onActiveChange = {},
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = { Text("Search all content...") },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = "Search")
            },
            trailingIcon = {
                if (searchQuery.isNotBlank()) {
                    IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            }
        ) { }

        // Search Results
        when (val state = uiState) {
            is SearchUiState.Idle -> {
                EmptyState(
                    message = "Search across blog, articles, tutorials, projects, and more"
                )
            }
            is SearchUiState.Loading -> {
                LoadingState()
            }
            is SearchUiState.Empty -> {
                EmptyState(
                    message = "No results found for \"${state.query}\""
                )
            }
            is SearchUiState.Success -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Text(
                            text = "${state.results.size} result${if (state.results.size != 1) "s" else ""} found",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    
                    items(state.results, key = { it.id }) { item ->
                        ContentCard(
                            title = item.title,
                            description = item.description,
                            metadata = "${item.type.label} · ${item.date ?: "Undated"}",
                            onClick = { onNavigateToContent(item.slug, item.type.name.lowercase()) },
                            imageUrl = item.image
                        )
                    }
                }
            }
        }
    }
}
