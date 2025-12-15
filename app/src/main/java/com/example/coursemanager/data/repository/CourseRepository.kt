package com.example.coursemanager.data.repository

import com.example.coursemanager.data.local.entities.CategoryEntity
import com.example.coursemanager.data.local.entities.CourseEntity
import kotlinx.coroutines.flow.Flow

interface CourseRepository {
    fun getAllCourses(): Flow<List<CourseEntity>>
    suspend fun addCourse(course: CourseEntity): Long
    suspend fun updateCourse(course: CourseEntity)
    suspend fun deleteCourse(course: CourseEntity)
    suspend fun getCourseById(id: Long): CourseEntity?
    suspend fun fetchCategories(): List<CategoryEntity>

    suspend fun countCourses(): Int

}