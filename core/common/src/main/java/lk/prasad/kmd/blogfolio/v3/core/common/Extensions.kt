package lk.prasad.kmd.blogfolio.v3.core.common

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Format a date string to a more readable format.
 */
fun String?.toReadableDate(): String {
    if (this == null) return ""
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        val outputFormat = SimpleDateFormat("MMM dd, yyyy", Locale.US)
        val date = inputFormat.parse(this)
        date?.let { outputFormat.format(it) } ?: this
    } catch (e: Exception) {
        this
    }
}

/**
 * Estimate reading time from character count.
 * Assumes ~200 words per minute and ~5 chars per word.
 */
fun Int.toReadingTimeMinutes(): String {
    val words = this / 5
    val minutes = (words / 200).coerceAtLeast(1)
    return "${minutes} min read"
}

/**
 * Truncate a string to the given length, appending "…" if truncated.
 */
fun String.truncate(maxLength: Int): String =
    if (length <= maxLength) this else take(maxLength - 1) + "…"
