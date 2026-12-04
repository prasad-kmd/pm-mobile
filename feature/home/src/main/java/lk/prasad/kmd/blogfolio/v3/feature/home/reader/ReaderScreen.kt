package lk.prasad.kmd.blogfolio.v3.feature.home.reader

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import lk.prasad.kmd.blogfolio.v3.core.designsystem.components.AsyncImageContent
import lk.prasad.kmd.blogfolio.v3.core.model.ContentItem
import lk.prasad.kmd.blogfolio.v3.feature.home.notion.NotionBlockRenderer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    content: ContentItem,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var fontSize by remember { mutableFloatStateOf(18f) }
    var darkMode by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    
    val backgroundColor = if (darkMode) {
        MaterialTheme.colorScheme.surface
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    
    val textColor = if (darkMode) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    
    Scaffold(
        modifier = modifier,
        containerColor = backgroundColor,
        topBar = {
            TopAppBar(
                title = { Text("Reader Mode") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                },
                actions = {
                    // Font size controls
                    IconButton(onClick = { fontSize = (fontSize - 2f).coerceAtLeast(14f) }) {
                        Icon(Icons.Default.TextDecrease, contentDescription = "Decrease font size")
                    }
                    IconButton(onClick = { fontSize = (fontSize + 2f).coerceAtMost(28f) }) {
                        Icon(Icons.Default.TextIncrease, contentDescription = "Increase font size")
                    }
                    // Theme toggle
                    IconButton(onClick = { darkMode = !darkMode }) {
                        Icon(
                            if (darkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = if (darkMode) "Light mode" else "Dark mode"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(24.dp)
        ) {
            // Title
            Text(
                text = content.title,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = textColor,
                fontSize = (fontSize + 4f).sp
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Metadata
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = content.date ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = textColor.copy(alpha = 0.7f)
                )
                if (content.readTime != null) {
                    Text(
                        text = "${content.readTime} min read",
                        style = MaterialTheme.typography.bodySmall,
                        color = textColor.copy(alpha = 0.7f)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Hero image
            if (!content.image.isNullOrBlank()) {
                AsyncImageContent(
                    url = content.image,
                    contentDescription = content.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
            
            // Description
            Text(
                text = content.description,
                style = MaterialTheme.typography.bodyLarge,
                color = textColor,
                fontSize = fontSize.sp,
                lineHeight = (fontSize * 1.6f).sp
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Tags
            if (content.tags.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    content.tags.forEach { tag ->
                        SuggestionChip(
                            onClick = { },
                            label = { Text("#$tag") }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
            }
            
            HorizontalDivider()
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Content blocks (placeholder for actual Notion blocks)
            Text(
                text = "Full article content would be rendered here...",
                style = MaterialTheme.typography.bodyLarge,
                color = textColor.copy(alpha = 0.6f),
                fontSize = fontSize.sp,
                lineHeight = (fontSize * 1.6f).sp
            )
        }
    }
}
