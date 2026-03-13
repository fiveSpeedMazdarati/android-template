package com.softwareofnote.templates.data.repository

import com.softwareofnote.templates.data.model.User
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

interface AuthRepository {
    suspend fun login(username: String, password: String): Result<User>
    suspend fun logout()
    fun getCurrentUser(): User?
    fun isLoggedIn(): Boolean
}

@Singleton
class AuthRepositoryImpl @Inject constructor() : AuthRepository {
    private var currentUser: User? = null

    override suspend fun login(username: String, password: String): Result<User> {
        // Simulate network delay
        delay(1000)
        
        // Mock authentication: accept any username/password longer than 3 characters
        return if (username.length > 3 && password.length > 3) {
            val user = User(
                id = "123",
                username = username,
                email = "$username@example.com",
                token = "mock-jwt-token"
            )
            currentUser = user
            Result.success(user)
        } else {
            Result.failure(Exception("Invalid username or password (min 4 characters)"))
        }
    }

    override suspend fun logout() {
        delay(500)
        currentUser = null
    }

    override fun getCurrentUser(): User? = currentUser

    override fun isLoggedIn(): Boolean = currentUser != null
}
