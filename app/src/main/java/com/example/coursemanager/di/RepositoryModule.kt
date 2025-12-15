package com.example.coursemanager.di

import com.example.coursemanager.data.repository.CourseRepository
import com.example.coursemanager.data.repository.CourseRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindRepo(impl: CourseRepositoryImpl): CourseRepository
}