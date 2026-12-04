package lk.prasad.kmd.blogfolio.v3.feature.home.notion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import android.webkit.WebView
import android.webkit.WebViewClient
import lk.prasad.kmd.blogfolio.v3.core.designsystem.components.AsyncImageContent
import lk.prasad.kmd.blogfolio.v3.core.model.NotionBlock

/**
 * Renders a list of Notion blocks as Compose UI.
 * Handles paragraphs, headings, lists, code blocks, images, quotes, callouts, etc.
 */
@Composable
fun NotionBlockRenderer(
    blocks: List<NotionBlock>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        blocks.forEach { block ->
            NotionBlock(block)
            if (block.type != "divider") {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun NotionBlock(block: NotionBlock) {
    when (block.type) {
        "paragraph" -> ParagraphBlock(block)
        "heading_1" -> Heading1Block(block)
        "heading_2" -> Heading2Block(block)
        "heading_3" -> Heading3Block(block)
        "bulleted_list_item" -> BulletListItemBlock(block)
        "numbered_list_item" -> NumberedListItemBlock(block)
        "to_do" -> ToDoBlock(block)
        "quote" -> QuoteBlock(block)
        "callout" -> CalloutBlock(block)
        "code" -> CodeBlock(block)
        "image" -> ImageBlock(block)
        "divider" -> DividerBlock()
        "table" -> TableBlock(block)
        "toggle" -> ToggleBlock(block)
        "bookmark" -> BookmarkBlock(block)
        "equation" -> EquationBlock(block)
        else -> {
            // Unknown block type - render as paragraph fallback
            if (block.content.isNotBlank()) {
                ParagraphBlock(block)
            }
        }
    }
}

@Composable
private fun ParagraphBlock(block: NotionBlock) {
    val annotatedText = buildAnnotatedString {
        withStyle(SpanStyle(fontSize = 16.sp, lineHeight = 24.sp)) {
            append(block.content)
        }
    }
    Text(
        text = annotatedText,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun Heading1Block(block: NotionBlock) {
    Text(
        text = block.content,
        style = MaterialTheme.typography.headlineLarge,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
private fun Heading2Block(block: NotionBlock) {
    Text(
        text = block.content,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
    )
}

@Composable
private fun Heading3Block(block: NotionBlock) {
    Text(
        text = block.content,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)
    )
}

@Composable
private fun BulletListItemBlock(block: NotionBlock) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp)
    ) {
        Text(
            text = "•",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(end = 8.dp)
        )
        Text(
            text = block.content,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun NumberedListItemBlock(block: NotionBlock) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp)
    ) {
        Text(
            text = block.content.substringBefore(".").ifBlank { "1" } + ".",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(end = 8.dp)
        )
        Text(
            text = block.content.substringAfter(".").trim(),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ToDoBlock(block: NotionBlock) {
    val isChecked = block.content.startsWith("[x]", ignoreCase = true)
    val text = block.content.removePrefix("[x]").removePrefix("[ ]").trim()
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Checkbox(
            checked = isChecked,
            onCheckedChange = null, // Read-only
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun QuoteBlock(block: NotionBlock) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(4.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(IntrinsicSize.Min)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = block.content,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                ),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun CalloutBlock(block: NotionBlock) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = block.content,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun CodeBlock(block: NotionBlock) {
    val language = block.language ?: "plaintext"
    
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFF1E1E1E),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Language label
            Text(
                text = language.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF9E9E9E),
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            // Code content
            Text(
                text = block.content,
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = Color(0xFFE0E0E0),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ImageBlock(block: NotionBlock) {
    val imageUrl = block.url ?: return
    
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImageContent(
            url = imageUrl,
            contentDescription = block.caption,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp)),
            height = null
        )
        
        if (!block.caption.isNullOrBlank()) {
            Text(
                text = block.caption,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun DividerBlock() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 16.dp),
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant
    )
}

@Composable
private fun TableBlock(block: NotionBlock) {
    if (block.children.isEmpty()) return
    
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(8.dp),
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            block.children.forEachIndexed { index, row ->
                if (row.type == "table_row") {
                    TableRow(row.children, isHeader = index == 0)
                    if (index < block.children.size - 1) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TableRow(cells: List<NotionBlock>, isHeader: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        cells.forEach { cell ->
            Text(
                text = cell.content,
                style = if (isHeader) {
                    MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                } else {
                    MaterialTheme.typography.bodyMedium
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun ToggleBlock(block: NotionBlock) {
    var isExpanded by remember { mutableStateOf(false) }
    
    Column(modifier = Modifier.fillMaxWidth()) {
        Surface(
            onClick = { isExpanded = !isExpanded },
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(8.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = block.content,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        
        if (isExpanded && block.children.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 8.dp)
            ) {
                block.children.forEach { child ->
                    NotionBlock(child)
                }
            }
        }
    }
}

@Composable
private fun BookmarkBlock(block: NotionBlock) {
    val url = block.url ?: block.content
    if (url.isBlank()) return
    
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(8.dp),
        onClick = { /* Open URL in browser */ }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Link,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = block.caption ?: url,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = url,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun EquationBlock(block: NotionBlock) {
    // Render KaTeX math using WebView
    val latex = block.content
    val html = buildString {
        append("<!DOCTYPE html><html><head>")
        append("<meta charset='UTF-8'>")
        append("<link rel='stylesheet' href='https://cdn.jsdelivr.net/npm/katex@0.16.9/dist/katex.min.css'>")
        append("<script src='https://cdn.jsdelivr.net/npm/katex@0.16.9/dist/katex.min.js'></script>")
        append("<style>body{margin:0;padding:8px;background:transparent;}</style>")
        append("</head><body>")
        append("<div id='math'></div>")
        append("<script>")
        append("katex.render(`$latex`, document.getElementById('math'), {displayMode: true, throwOnError: false});")
        append("</script>")
        append("</body></html>")
    }
    
    AndroidView(
        factory = { context ->
            WebView(context).apply {
                webViewClient = WebViewClient()
                settings.javaScriptEnabled = true
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    )
}
