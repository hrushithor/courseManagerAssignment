package com.example.coursemanager.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coursemanager.data.local.entities.CourseEntity
import com.example.coursemanager.domain.usecase.CourseUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailsViewModel @Inject constructor(private val useCases: CourseUseCases) : ViewModel() {
    private val _course = MutableStateFlow<CourseEntity?>(null)
    val course: StateFlow<CourseEntity?> = _course

    fun load(id: Long) {
        viewModelScope.launch {
            _course.value = useCases.getCourseById(id)
        }
    }
}