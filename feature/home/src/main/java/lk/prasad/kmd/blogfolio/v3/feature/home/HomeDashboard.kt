package lk.prasad.kmd.blogfolio.v3.feature.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import lk.prasad.kmd.blogfolio.v3.core.designsystem.components.ContentCard
import lk.prasad.kmd.blogfolio.v3.core.designsystem.components.LoadingState
import lk.prasad.kmd.blogfolio.v3.core.designsystem.components.ErrorState
import lk.prasad.kmd.blogfolio.v3.core.model.ContentType

/**
 * Home dashboard — profile card, content type shortcuts, and recent content.
 */
@Composable
fun HomeDashboard(
    onContentTypeClick: (ContentType) -> Unit,
    onContentClick: (slug: String) -> Unit,
    onNavigateToResume: () -> Unit,
    onNavigateToGlossary: () -> Unit,
    onNavigateToTaxonomy: () -> Unit,
    onNavigateToCinema: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        is HomeUiState.Loading -> LoadingState()
        is HomeUiState.Error -> ErrorState(
            message = state.message,
            onRetry = viewModel::refresh
        )
        is HomeUiState.Success -> {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = modifier.fillMaxSize()
            ) {
                // Profile Card
                item { ProfileCard() }

                // Quick Actions
                item {
                    Text(
                        text = "Explore",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            QuickActionChip(
                                icon = Icons.Default.Book,
                                label = "Resume",
                                onClick = onNavigateToResume
                            )
                        }
                        item {
                            QuickActionChip(
                                icon = Icons.Default.MenuBook,
                                label = "Glossary",
                                onClick = onNavigateToGlossary
                            )
                        }
                        item {
                            QuickActionChip(
                                icon = Icons.Default.Category,
                                label = "Browse",
                                onClick = onNavigateToTaxonomy
                            )
                        }
                        item {
                            QuickActionChip(
                                icon = Icons.Default.Movie,
                                label = "Cinema",
                                onClick = onNavigateToCinema
                            )
                        }
                    }
                }

                // Content Type Shortcuts
                item {
                    Text(
                        text = "Content",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(ContentType.entries.toList()) { type ->
                            ContentTypeChip(
                                contentType = type,
                                onClick = { onContentTypeClick(type) }
                            )
                        }
                    }
                }

                // Recent Content Header
                item {
                    Text(
                        text = "Recent",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Recent Content Items
                items(state.recentContent, key = { it.id }) { item ->
                    ContentCard(
                        title = item.title,
                        description = item.description,
                        metadata = "${item.type.label} · ${item.date ?: "Undated"}",
                        onClick = { onContentClick(item.slug) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Prasad Madhuranga",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = "Mechatronics Engineering Undergraduate",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Kandy, Sri Lanka",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
private fun QuickActionChip(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    AssistChip(
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        }
    )
}

@Composable
private fun ContentTypeChip(
    contentType: ContentType,
    onClick: () -> Unit
) {
    FilterChip(
        selected = false,
        onClick = onClick,
        label = { Text(contentType.label) }
    )
}
