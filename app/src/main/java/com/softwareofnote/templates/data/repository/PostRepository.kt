package com.softwareofnote.templates.data.repository

import com.softwareofnote.templates.data.api.ApiService
import com.softwareofnote.templates.data.model.Post
import javax.inject.Inject

interface PostRepository {
    suspend fun getPosts(): List<Post>
}

class PostRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : PostRepository {
    override suspend fun getPosts(): List<Post> {
        return apiService.getPosts()
    }
}
