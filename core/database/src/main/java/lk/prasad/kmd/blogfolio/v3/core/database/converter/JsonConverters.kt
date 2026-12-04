package lk.prasad.kmd.blogfolio.v3.core.database.converter

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

/**
 * JSON encoding/decoding for Room type converters.
 */
object JsonConverters {

    fun encodeStringList(list: List<String>): String = json.encodeToString(list)

    fun decodeStringList(value: String): List<String> = try {
        json.decodeFromString(value)
    } catch (e: Exception) {
        if (value.isBlank()) emptyList()
        else value.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }
}
