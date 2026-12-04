package lk.prasad.kmd.blogfolio.v3.feature.home.glossary

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import lk.prasad.kmd.blogfolio.v3.core.designsystem.components.LoadingState
import lk.prasad.kmd.blogfolio.v3.core.designsystem.components.ErrorState
import lk.prasad.kmd.blogfolio.v3.core.designsystem.components.EmptyState
import lk.prasad.kmd.blogfolio.v3.core.model.ContentItem

/**
 * Glossary browser screen — A-Z dictionary of engineering terms.
 * Shows terms grouped alphabetically with fast-scroll A-Z sidebar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlossaryScreen(
    onNavigateToTerm: (slug: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GlossaryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Glossary") },
            modifier = Modifier.fillMaxWidth()
        )

        when (val state = uiState) {
            is GlossaryUiState.Loading -> LoadingState()
            is GlossaryUiState.Error -> ErrorState(
                message = state.message,
                onRetry = viewModel::refresh
            )
            is GlossaryUiState.Empty -> EmptyState(message = "Glossary is empty")
            is GlossaryUiState.Success -> {
                GlossaryContent(
                    groupedTerms = state.groupedTerms,
                    onTermClick = onNavigateToTerm,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun GlossaryContent(
    groupedTerms: Map<Char, List<ContentItem>>,
    onTermClick: (slug: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val alphabet = ('A'..'Z').toList()
    
    Column(modifier = modifier) {
        // A-Z letter strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            alphabet.forEach { letter ->
                Text(
                    text = letter.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (groupedTerms.containsKey(letter)) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    },
                    fontWeight = if (groupedTerms.containsKey(letter)) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier
                        .padding(4.dp)
                        .clickable(enabled = groupedTerms.containsKey(letter)) {
                            // Could scroll to section
                        }
                )
            }
        }

        // Grouped terms list
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            groupedTerms.forEach { (letter, terms) ->
                // Letter header
                item(key = "header_$letter") {
                    Text(
                        text = letter.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                
                // Terms in this letter group
                items(terms, key = { it.id }) { term ->
                    GlossaryTermItem(
                        term = term,
                        onClick = { onTermClick(term.slug) }
                    )
                }
            }
        }
    }
}

@Composable
private fun GlossaryTermItem(
    term: ContentItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = term.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            if (term.description.isNotBlank()) {
                Text(
                    text = term.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                    maxLines = 2
                )
            }
        }
    }
}
