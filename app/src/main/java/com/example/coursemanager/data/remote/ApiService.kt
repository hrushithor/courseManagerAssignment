package com.example.coursemanager.data.remote

import retrofit2.http.GET

data class CategoryResponse(val id: String, val name: String)

interface ApiService {
    @GET("categories")
    suspend fun getCategories(): List<CategoryResponse>
}