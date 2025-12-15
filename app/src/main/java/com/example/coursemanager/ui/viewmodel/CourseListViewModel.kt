package com.example.coursemanager.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coursemanager.data.local.entities.CourseEntity
import com.example.coursemanager.domain.usecase.CourseUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CourseListViewModel @Inject constructor(private val useCases: CourseUseCases) : ViewModel() {

    private val _query = MutableStateFlow("")
    private val _categoryFilter = MutableStateFlow<String?>(null)
    val isLoading = MutableStateFlow(true)

    private val coursesFlow = useCases.getCourses()

//    val uiState: StateFlow<List<CourseEntity>> = combine(coursesFlow, _query, _categoryFilter) { list, q, cat ->
//        list.filter { c ->
//            val matchesQuery = q.isBlank() || c.title.contains(q, true) || c.description.contains(q, true)
//            val matchesCat = cat == null || c.categoryId == cat
//            matchesQuery && matchesCat
//        }
//    }
val uiState: StateFlow<List<CourseEntity>> =
    combine(coursesFlow, _query, _categoryFilter) { list, q, cat ->
        android.util.Log.d("COURSE_DEBUG", "DB size=${list.size}, cat=$cat")
        list.forEach {
            android.util.Log.d("COURSE_DEBUG", "course=${it.title}, catId=${it.categoryId}")
        }

        list.filter { c ->
            val matchesQuery =
                q.isBlank() ||
                        c.title.contains(q, true) ||
                        c.description.contains(q, true)

            val matchesCat =
                cat == null || c.categoryId == cat

            matchesQuery && matchesCat
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            isLoading.emit(true)
            kotlinx.coroutines.delay(150)
            isLoading.emit(false)
        }
    }

    fun setQuery(q: String) { _query.value = q }
    fun setCategoryFilter(id: String?) { _categoryFilter.value = id }

    fun deleteCourse(course: CourseEntity, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                useCases.deleteCourse(course)
                onComplete(true)
            } catch (e: Exception) {
                onComplete(false)
            }
        }
    }
}