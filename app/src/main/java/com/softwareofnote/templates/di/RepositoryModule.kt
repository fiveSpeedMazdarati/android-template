package com.softwareofnote.templates.di

import com.softwareofnote.templates.data.repository.AuthRepository
import com.softwareofnote.templates.data.repository.AuthRepositoryImpl
import com.softwareofnote.templates.data.repository.PostRepository
import com.softwareofnote.templates.data.repository.PostRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindPostRepository(
        postRepositoryImpl: PostRepositoryImpl
    ): PostRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository
}
