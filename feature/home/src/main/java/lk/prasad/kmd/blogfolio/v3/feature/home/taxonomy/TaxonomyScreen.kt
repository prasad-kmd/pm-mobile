package lk.prasad.kmd.blogfolio.v3.feature.home.taxonomy

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import lk.prasad.kmd.blogfolio.v3.core.designsystem.components.ContentCard
import lk.prasad.kmd.blogfolio.v3.core.designsystem.components.LoadingState
import lk.prasad.kmd.blogfolio.v3.core.designsystem.components.ErrorState
import lk.prasad.kmd.blogfolio.v3.core.designsystem.components.EmptyState

/**
 * Taxonomy browser — categories and tags with filtered content.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaxonomyScreen(
    onNavigateToContent: (slug: String, type: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TaxonomyViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Browse") },
            modifier = Modifier.fillMaxWidth()
        )

        // Tab Row
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Categories") },
                icon = { Icon(Icons.Default.Category, contentDescription = null) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Tags") },
                icon = { Icon(Icons.Default.Tag, contentDescription = null) }
            )
        }

        when (val state = uiState) {
            is TaxonomyUiState.Loading -> LoadingState()
            is TaxonomyUiState.Error -> ErrorState(
                message = state.message,
                onRetry = viewModel::refresh
            )
            is TaxonomyUiState.Empty -> EmptyState(message = "No content available")
            is TaxonomyUiState.Success -> {
                when (selectedTab) {
                    0 -> CategoriesTab(
                        categories = state.categories,
                        selectedCategory = state.selectedCategory,
                        filteredContent = state.filteredContent,
                        onCategorySelect = viewModel::selectCategory,
                        onContentClick = onNavigateToContent
                    )
                    1 -> TagsTab(
                        tags = state.tags,
                        selectedTag = state.selectedTag,
                        filteredContent = state.filteredContent,
                        onTagSelect = viewModel::selectTag,
                        onContentClick = onNavigateToContent
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoriesTab(
    categories: List<Pair<String, Int>>,
    selectedCategory: String?,
    filteredContent: List<lk.prasad.kmd.blogfolio.v3.core.model.ContentItem>,
    onCategorySelect: (String?) -> Unit,
    onContentClick: (String, String) -> Unit
) {
    Row(modifier = Modifier.fillMaxSize()) {
        // Categories sidebar
        LazyColumn(
            modifier = Modifier
                .width(180.dp)
                .fillMaxHeight(),
            contentPadding = PaddingValues(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { onCategorySelect(null) },
                    label = { Text("All") },
                    modifier = Modifier.padding(4.dp)
                )
            }
            items(categories, key = { it.first }) { (category, count) ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { onCategorySelect(category) },
                    label = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(category, maxLines = 1)
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "($count)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    modifier = Modifier.padding(4.dp)
                )
            }
        }

        // Content list
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filteredContent.isEmpty()) {
                item {
                    EmptyState(message = "No content in this category")
                }
            } else {
                items(filteredContent, key = { it.id }) { item ->
                    ContentCard(
                        title = item.title,
                        description = item.description,
                        metadata = "${item.type.label} · ${item.date ?: "Undated"}",
                        onClick = { onContentClick(item.slug, item.type.name.lowercase()) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TagsTab(
    tags: List<Pair<String, Int>>,
    selectedTag: String?,
    filteredContent: List<lk.prasad.kmd.blogfolio.v3.core.model.ContentItem>,
    onTagSelect: (String?) -> Unit,
    onContentClick: (String, String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Tags cloud
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedTag == null,
                onClick = { onTagSelect(null) },
                label = { Text("All") }
            )
            tags.take(30).forEach { (tag, count) ->
                FilterChip(
                    selected = selectedTag == tag,
                    onClick = { onTagSelect(tag) },
                    label = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(tag)
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "$count",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                )
            }
        }

        // Content list
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filteredContent.isEmpty()) {
                item {
                    EmptyState(message = "No content with this tag")
                }
            } else {
                items(filteredContent, key = { it.id }) { item ->
                    ContentCard(
                        title = item.title,
                        description = item.description,
                        metadata = "${item.type.label} · ${item.date ?: "Undated"}",
                        onClick = { onContentClick(item.slug, item.type.name.lowercase()) }
                    )
                }
            }
        }
    }
}
