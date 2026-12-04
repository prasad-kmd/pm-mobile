package lk.prasad.kmd.blogfolio.v3.core.database.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import lk.prasad.kmd.blogfolio.v3.core.database.PMDatabase
import lk.prasad.kmd.blogfolio.v3.core.database.dao.BookmarkDao
import lk.prasad.kmd.blogfolio.v3.core.database.dao.ContentDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): PMDatabase = Room.databaseBuilder(
        context,
        PMDatabase::class.java,
        "pm_mobile.db"
    ).fallbackToDestructiveMigration()
        .build()

    @Provides
    fun provideContentDao(database: PMDatabase): ContentDao =
        database.contentDao()

    @Provides
    fun provideBookmarkDao(database: PMDatabase): BookmarkDao =
        database.bookmarkDao()
}
