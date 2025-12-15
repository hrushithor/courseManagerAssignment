package com.example.coursemanager.ui.viewmodel

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coursemanager.data.local.entities.CategoryEntity
import com.example.coursemanager.data.local.entities.CourseEntity
import com.example.coursemanager.domain.usecase.CourseUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddEditViewModel @Inject constructor(
    private val useCases: CourseUseCases,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val title = MutableStateFlow("")
    val description = MutableStateFlow("")
    val lessons = MutableStateFlow(1)
    val selectedCategory = MutableStateFlow<CategoryEntity?>(null)
    private val _categories = MutableStateFlow<List<CategoryEntity>>(emptyList())
    val categories: StateFlow<List<CategoryEntity>> = _categories
    val isLoading = MutableStateFlow(false)

    init {
        viewModelScope.launch { loadCategories() }
    }

    private suspend fun loadCategories() {
        isLoading.emit(true)
        val cats = useCases.fetchCategories()
        _categories.emit(cats)
        isLoading.emit(false)
    }

    fun setCategory(cat: CategoryEntity?) { selectedCategory.value = cat }

    fun saveCourse(existingId: Long? = null, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val t = title.value.trim()
                val desc = description.value.trim()
                val ls = lessons.value.coerceAtLeast(1)
                val cat = selectedCategory.value

                android.util.Log.d("COURSE_DEBUG", "Save clicked: title=$t cat=$cat")

                if (t.isEmpty() || cat == null) {
                    android.util.Log.d("COURSE_DEBUG", "Validation failed")
                    onComplete(false)
                    return@launch
                }




                val entity = CourseEntity(
                    //id = existingId ?: 0, // IMPORTANT
                    title = t,
                    description = desc,
                    categoryId = cat.id,
                    categoryName = cat.name,
                    lessons = ls,
                    score = t.length * ls
                )

                android.util.Log.d("COURSE_DEBUG", "Inserting entity: $entity")

                if (existingId == null) {
                    useCases.addCourse(entity)
                } else {
                    useCases.updateCourse(entity)
                }

                val count = useCases.countCourses()
                Log.d("COURSE_DEBUG", "DB count AFTER insert = $count")

                val rowId = useCases.addCourse(entity)
                Log.d("COURSE_DEBUG", "Inserted rowId=$rowId")


                android.util.Log.d("COURSE_DEBUG", "Insert finished")
                onComplete(true)

            } catch (e: Exception) {
                android.util.Log.e("COURSE_DEBUG", "Insert failed", e)
                onComplete(false)
            }
        }
    }


}