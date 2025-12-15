package com.example.coursemanager.data.repository

import com.example.coursemanager.data.local.dao.CategoryDao
import com.example.coursemanager.data.local.dao.CourseDao
import com.example.coursemanager.data.local.entities.CategoryEntity
import com.example.coursemanager.data.local.entities.CourseEntity
import com.example.coursemanager.data.remote.ApiService
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import javax.inject.Singleton

@Singleton
class CourseRepositoryImpl @Inject constructor(
    private val courseDao: CourseDao,
    private val categoryDao: CategoryDao,
    private val apiService: ApiService
) : CourseRepository {

    override fun getAllCourses(): Flow<List<CourseEntity>> = courseDao.getAllCourses()

    override suspend fun addCourse(course: CourseEntity): Long = courseDao.insert(course)

    override suspend fun updateCourse(course: CourseEntity) = courseDao.update(course)

    override suspend fun deleteCourse(course: CourseEntity) = courseDao.delete(course)

    override suspend fun getCourseById(id: Long): CourseEntity? = courseDao.getCourseById(id)

    override suspend fun fetchCategories(): List<CategoryEntity> {
        return try {
            val remote = apiService.getCategories().map { CategoryEntity(it.id, it.name) }
            categoryDao.insertAll(remote)
            remote
        } catch (e: Exception) {
            categoryDao.getAll()
        }
    }

    override suspend fun countCourses(): Int {
        return courseDao.countCourses()
    }

}