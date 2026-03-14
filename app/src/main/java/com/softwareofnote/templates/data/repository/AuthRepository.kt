package com.softwareofnote.templates.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.softwareofnote.templates.data.model.User
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<User>
    suspend fun signup(email: String, password: String): Result<User>
    suspend fun logout()
    fun getCurrentUser(): User?
    fun isLoggedIn(): Boolean
}

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) : AuthRepository {

    override suspend fun login(email: String, password: String): Result<User> {
        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user
            if (firebaseUser != null) {
                val user = User(
                    id = firebaseUser.uid,
                    username = firebaseUser.displayName ?: email.split("@")[0],
                    email = firebaseUser.email ?: email,
                    token = "" // Token can be fetched via firebaseUser.getIdToken(false).await().token if needed
                )
                Result.success(user)
            } else {
                Result.failure(Exception("Login failed: User is null"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signup(email: String, password: String): Result<User> {
        return try {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user
            if (firebaseUser != null) {
                val user = User(
                    id = firebaseUser.uid,
                    username = email.split("@")[0],
                    email = firebaseUser.email ?: email,
                    token = ""
                )
                Result.success(user)
            } else {
                Result.failure(Exception("Signup failed: User is null"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout() {
        firebaseAuth.signOut()
    }

    override fun getCurrentUser(): User? {
        val firebaseUser = firebaseAuth.currentUser
        return firebaseUser?.let {
            User(
                id = it.uid,
                username = it.displayName ?: it.email?.split("@")?.get(0) ?: "User",
                email = it.email ?: "",
                token = ""
            )
        }
    }

    override fun isLoggedIn(): Boolean = firebaseAuth.currentUser != null
}
