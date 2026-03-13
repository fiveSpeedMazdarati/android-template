package com.softwareofnote.templates.data.api

import com.softwareofnote.templates.data.model.Post
import retrofit2.http.GET

interface ApiService {
    @GET("posts")
    suspend fun getPosts(): List<Post>
}
