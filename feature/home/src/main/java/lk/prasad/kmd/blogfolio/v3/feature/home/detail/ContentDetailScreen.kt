package lk.prasad.kmd.blogfolio.v3.feature.home.detail

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import lk.prasad.kmd.blogfolio.v3.core.designsystem.components.AsyncImageContent
import lk.prasad.kmd.blogfolio.v3.core.designsystem.components.LoadingState
import lk.prasad.kmd.blogfolio.v3.core.designsystem.components.ErrorState
import lk.prasad.kmd.blogfolio.v3.core.model.ContentItem
import lk.prasad.kmd.blogfolio.v3.core.model.ContentType
import lk.prasad.kmd.blogfolio.v3.core.model.NotionBlock
import lk.prasad.kmd.blogfolio.v3.feature.home.notion.NotionBlockRenderer
import lk.prasad.kmd.blogfolio.v3.feature.home.comments.DiscussionSheet

/**
 * Content detail screen showing full article/post content with Notion block rendering.
 * Supports Blog, Articles, Tutorials, Projects, News, and Glossary content.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContentDetailScreen(
    slug: String,
    contentType: ContentType,
    onBack: () -> Unit,
    onOpenReader: (ContentItem) -> Unit = {},
    onOpenDiscussion: (String, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
    viewModel: ContentDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val context = LocalContext.current
    var showDiscussionSheet by remember { mutableStateOf(false) }

    LaunchedEffect(slug, contentType) {
        viewModel.loadContent(slug, contentType)
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = {
                    when (val state = uiState) {
                        is ContentDetailUiState.Success -> Text(state.item.title)
                        else -> Text(contentType.singular)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Reader mode button
                    if (uiState is ContentDetailUiState.Success) {
                        IconButton(onClick = { onOpenReader((uiState as ContentDetailUiState.Success).item) }) {
                            Icon(Icons.Default.MenuBook, contentDescription = "Reader Mode")
                        }
                    }
                    // Discussion button
                    IconButton(onClick = { showDiscussionSheet = true }) {
                        Icon(Icons.Default.Forum, contentDescription = "Discussion")
                    }
                    // Bookmark button
                    IconButton(onClick = { /* TODO: Bookmark */ }) {
                        Icon(Icons.Default.BookmarkBorder, contentDescription = "Bookmark")
                    }
                    // Share button
                    if (uiState is ContentDetailUiState.Success) {
                        IconButton(onClick = {
                            val item = (uiState as ContentDetailUiState.Success).item
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, item.title)
                                putExtra(Intent.EXTRA_TEXT, "${item.title}\n\n${item.description}\n\nRead more: https://prasad-kmd.github.io/PM-Web_V3/${contentType.name.lowercase()}/${item.slug}")
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share via"))
                        }) {
                            Icon(Icons.Default.Share, contentDescription = "Share")
                        }
                    }
                },
                scrollBehavior = scrollBehavior
            )
        }
    ) { paddingValues ->
        when (val state = uiState) {
            is ContentDetailUiState.Loading -> {
                LoadingState(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                )
            }
            is ContentDetailUiState.Error -> {
                ErrorState(
                    message = state.message,
                    onRetry = { viewModel.loadContent(slug, contentType) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                )
            }
            is ContentDetailUiState.Success -> {
                ContentDetailContent(
                    item = state.item,
                    blocks = state.blocks,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                )
            }
        }
    }
    
    // Discussion bottom sheet
    if (showDiscussionSheet && uiState is ContentDetailUiState.Success) {
        val item = (uiState as ContentDetailUiState.Success).item
        DiscussionSheet(
            contentSlug = item.slug,
            contentType = contentType.name.lowercase(),
            onDismiss = { showDiscussionSheet = false }
        )
    }
}

@Composable
private fun ContentDetailContent(
    item: ContentItem,
    blocks: List<NotionBlock>,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        // Hero Image
        if (!item.image.isNullOrBlank()) {
            AsyncImageContent(
                url = item.image,
                contentDescription = item.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp),
                contentScale = ContentScale.Crop
            )
        }

        // Content Body
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Title
            Text(
                text = item.title,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Metadata
            ContentMetadata(item)

            Spacer(modifier = Modifier.height(24.dp))

            // Notion Blocks
            if (blocks.isNotEmpty()) {
                NotionBlockRenderer(blocks = blocks)
            } else {
                // Fallback to description if no blocks
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Tags
            if (item.tags.isNotEmpty()) {
                TagsSection(tags = item.tags)
            }
        }
    }
}

@Composable
private fun ContentMetadata(item: ContentItem) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Date
        if (!item.date.isNullOrBlank()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.CalendarToday,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = item.date,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Read time
        if (item.readTime != null && item.readTime > 0) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Timer,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${item.readTime} min read",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Author
        if (!item.author?.name.isNullOrBlank()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = item.author?.name ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun TagsSection(tags: List<String>) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Tags",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tags.forEach { tag ->
                SuggestionChip(
                    onClick = { /* TODO: Navigate to tag */ },
                    label = { Text(tag) },
                    modifier = Modifier.height(32.dp)
                )
            }
        }
    }
}
