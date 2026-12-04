package lk.prasad.kmd.blogfolio.v3.core.repository.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import lk.prasad.kmd.blogfolio.v3.core.model.repository.AdminRepository
import lk.prasad.kmd.blogfolio.v3.core.model.repository.BookmarkRepository
import lk.prasad.kmd.blogfolio.v3.core.model.repository.CinemaRepository
import lk.prasad.kmd.blogfolio.v3.core.model.repository.CommentRepository
import lk.prasad.kmd.blogfolio.v3.core.model.repository.ContactRepository
import lk.prasad.kmd.blogfolio.v3.core.model.repository.ContentRepository
import lk.prasad.kmd.blogfolio.v3.core.repository.AdminRepositoryImpl
import lk.prasad.kmd.blogfolio.v3.core.repository.BookmarkRepositoryImpl
import lk.prasad.kmd.blogfolio.v3.core.repository.CinemaRepositoryImpl
import lk.prasad.kmd.blogfolio.v3.core.repository.CommentRepositoryImpl
import lk.prasad.kmd.blogfolio.v3.core.repository.ContactRepositoryImpl
import lk.prasad.kmd.blogfolio.v3.core.repository.ContentRepositoryImpl
import javax.inject.Singleton

/**
 * Hilt module that binds repository interfaces to their implementations.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindContentRepository(impl: ContentRepositoryImpl): ContentRepository

    @Binds
    @Singleton
    abstract fun bindBookmarkRepository(impl: BookmarkRepositoryImpl): BookmarkRepository

    @Binds
    @Singleton
    abstract fun bindAdminRepository(impl: AdminRepositoryImpl): AdminRepository

    @Binds
    @Singleton
    abstract fun bindCinemaRepository(impl: CinemaRepositoryImpl): CinemaRepository

    @Binds
    @Singleton
    abstract fun bindContactRepository(impl: ContactRepositoryImpl): ContactRepository

    @Binds
    @Singleton
    abstract fun bindCommentRepository(impl: CommentRepositoryImpl): CommentRepository
}
