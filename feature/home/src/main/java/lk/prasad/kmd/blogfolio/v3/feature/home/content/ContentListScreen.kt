package lk.prasad.kmd.blogfolio.v3.feature.home.content

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import lk.prasad.kmd.blogfolio.v3.core.designsystem.components.ContentCard
import lk.prasad.kmd.blogfolio.v3.core.designsystem.components.LoadingState
import lk.prasad.kmd.blogfolio.v3.core.designsystem.components.ErrorState
import lk.prasad.kmd.blogfolio.v3.core.designsystem.components.EmptyState
import lk.prasad.kmd.blogfolio.v3.core.model.ContentType

/**
 * Reusable content list screen for all content types.
 * Used for Blog, Articles, Tutorials, Projects, Glossary, News.
 *
 * @param contentType The type of content to display
 * @param onNavigateToDetail Callback when a content item is clicked
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContentListScreen(
    contentType: ContentType,
    onNavigateToDetail: (slug: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ContentListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(contentType.label) },
            modifier = Modifier.fillMaxWidth()
        )

        when (val state = uiState) {
            is ContentListUiState.Loading -> LoadingState()
            is ContentListUiState.Error -> ErrorState(
                message = state.message,
                onRetry = { viewModel.refresh(contentType) }
            )
            is ContentListUiState.Success -> {
                if (state.items.isEmpty()) {
                    EmptyState(message = "No ${contentType.label.lowercase()} yet")
                } else {
                    PullToRefreshBox(
                        isRefreshing = state.isRefreshing,
                        onRefresh = { viewModel.refresh(contentType) },
                        modifier = Modifier.fillMaxSize()
                    ) {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(state.items, key = { it.id }) { item ->
                                ContentCard(
                                    title = item.title,
                                    description = item.description,
                                    metadata = buildMetadata(item),
                                    onClick = { onNavigateToDetail(item.slug) },
                                    imageUrl = item.image
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun buildMetadata(item: lk.prasad.kmd.blogfolio.v3.core.model.ContentItem): String {
    val parts = mutableListOf<String>()
    item.date?.let { parts.add(it) }
    item.readTime?.let { parts.add("$it min read") }
    if (item.tags.isNotEmpty()) {
        parts.add(item.tags.take(3).joinToString(", "))
    }
    return parts.joinToString(" · ")
}
