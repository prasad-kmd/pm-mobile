package lk.prasad.kmd.blogfolio.v3.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage

/**
 * Async image component using Coil 3.
 * Used for content cover images, author avatars, etc.
 *
 * @param url Image URL
 * @param contentDescription Accessibility description
 * @param modifier Composable modifier
 * @param contentScale How to scale the image within bounds
 * @param height Fixed height (null = wrap content)
 * @param placeholder Whether to show a loading indicator
 */
@Composable
fun AsyncImageContent(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    height: Dp? = 200.dp,
    placeholder: Boolean = true
) {
    val resolvedModifier = if (height != null) {
        modifier.fillMaxSize()
    } else {
        modifier
    }

    Box(
        modifier = resolvedModifier,
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = url,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = Modifier.fillMaxSize()
        )

        if (placeholder) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                strokeWidth = 2.dp
            )
        }
    }
}

/**
 * Circular avatar image component.
 */
@Composable
fun AvatarImage(
    url: String?,
    contentDescription: String?,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    AsyncImageContent(
        url = url,
        contentDescription = contentDescription,
        modifier = modifier.size(size),
        contentScale = ContentScale.Crop,
        height = null,
        placeholder = false
    )
}
