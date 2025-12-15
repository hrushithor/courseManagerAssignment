package com.example.coursemanager.di

import android.content.Context
import androidx.room.Room
import com.example.coursemanager.data.local.AppDatabase
import com.example.coursemanager.data.local.dao.CategoryDao
import com.example.coursemanager.data.local.dao.CourseDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        val db = Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "course_db"
        ).build()

        android.util.Log.e(
            "DB_INSTANCE",
            "DB hash=${System.identityHashCode(db)}"
        )

        return db
    }

//    @Provides
//    fun provideCourseDao(db: AppDatabase): CourseDao {
//        return db.courseDao()
//    }
@Provides
@Singleton
fun provideCourseDao(db: AppDatabase): CourseDao = db.courseDao()


    /*@Provides
    fun provideCategoryDao(db: AppDatabase): CategoryDao {
        return db.categoryDao()
    }*/
    @Provides
    @Singleton
    fun provideCategoryDao(db: AppDatabase): CategoryDao = db.categoryDao()
}
