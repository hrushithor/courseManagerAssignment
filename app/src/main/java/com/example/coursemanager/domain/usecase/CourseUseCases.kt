package com.example.coursemanager.domain.usecase

import com.example.coursemanager.data.local.entities.CourseEntity
import com.example.coursemanager.data.repository.CourseRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CourseUseCases @Inject constructor(private val repo: CourseRepository) {
    fun getCourses(): Flow<List<CourseEntity>> = repo.getAllCourses()
    suspend fun addCourse(course: CourseEntity) = repo.addCourse(course)
    suspend fun updateCourse(course: CourseEntity) = repo.updateCourse(course)
    suspend fun deleteCourse(course: CourseEntity) = repo.deleteCourse(course)
    suspend fun getCourseById(id: Long) = repo.getCourseById(id)
    suspend fun fetchCategories() = repo.fetchCategories()

    suspend fun countCourses(): Int = repo.countCourses()
}