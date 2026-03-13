package com.softwareofnote.templates.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.softwareofnote.templates.data.manager.SessionManager
import com.softwareofnote.templates.data.model.User
import com.softwareofnote.templates.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Initial)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        checkAuthStatus()
    }

    fun checkAuthStatus() {
        viewModelScope.launch {
            if (sessionManager.validateSession()) {
                // Session is valid, try to get user info
                val userId = sessionManager.getUserId()
                if (userId != null) {
                    // You might want to fetch fresh user data here
                    _authState.value = AuthState.Authenticated(User(userId, "User", "user@example.com", token = "token_from_api"))
                } else {
                    _authState.value = AuthState.Unauthenticated
                }
            } else {
                _authState.value = AuthState.Unauthenticated
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val result = authRepository.login(email, password)
                result.onSuccess { user ->
                    // Assuming the API returns a token, adjust based on your actual response
                    sessionManager.saveSession(user.id, user.token)
                    _authState.value = AuthState.Authenticated(user)
                }.onFailure { exception ->
                    _authState.value = AuthState.Error(exception.message ?: "Login failed")
                    sessionManager.clearSession()
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Login failed")
                sessionManager.clearSession()
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                authRepository.logout()
            } catch (e: Exception) {
                // Log error but still clear local session
            } finally {
                sessionManager.clearSession()
                _authState.value = AuthState.Unauthenticated
            }
        }
    }

    fun validateSessionOnResume() {
        if (sessionManager.isSessionExpired()) {
            sessionManager.clearSession()
            _authState.value = AuthState.Unauthenticated
        } else {
            sessionManager.updateLastActive()
        }
    }
}

