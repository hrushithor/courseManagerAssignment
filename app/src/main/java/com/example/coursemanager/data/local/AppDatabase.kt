package com.example.coursemanager.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.coursemanager.data.local.dao.CategoryDao
import com.example.coursemanager.data.local.dao.CourseDao
import com.example.coursemanager.data.local.entities.CategoryEntity
import com.example.coursemanager.data.local.entities.CourseEntity

@Database(entities = [CourseEntity::class, CategoryEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun courseDao(): CourseDao
    abstract fun categoryDao(): CategoryDao
}