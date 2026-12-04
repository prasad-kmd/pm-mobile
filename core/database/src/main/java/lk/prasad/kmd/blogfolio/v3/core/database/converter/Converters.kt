package lk.prasad.kmd.blogfolio.v3.core.database.converter

import androidx.room.TypeConverter

/**
 * Room type converters for complex types.
 */
class Converters {

    @TypeConverter
    fun fromStringList(value: String): List<String> =
        if (value.isBlank()) emptyList()
        else value.split(",").map { it.trim() }

    @TypeConverter
    fun toStringList(list: List<String>): String =
        list.joinToString(",")
}
