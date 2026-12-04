package lk.prasad.kmd.blogfolio.v3.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import lk.prasad.kmd.blogfolio.v3.core.database.dao.BookmarkDao
import lk.prasad.kmd.blogfolio.v3.core.database.dao.ContentDao
import lk.prasad.kmd.blogfolio.v3.core.database.entity.BookmarkEntity
import lk.prasad.kmd.blogfolio.v3.core.database.entity.ContentEntity
import lk.prasad.kmd.blogfolio.v3.core.database.converter.Converters

@Database(
    entities = [
        ContentEntity::class,
        BookmarkEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class PMDatabase : RoomDatabase() {
    abstract fun contentDao(): ContentDao
    abstract fun bookmarkDao(): BookmarkDao
}
