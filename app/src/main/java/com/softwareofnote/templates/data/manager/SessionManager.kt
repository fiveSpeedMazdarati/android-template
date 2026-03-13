package com.softwareofnote.templates.data.manager

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val encryptedPrefs: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        "secure_session_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private var sessionToken: String? = null
    private var lastActiveTime: Long = 0L

    companion object {
        private const val KEY_SESSION_TOKEN = "session_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_LAST_ACTIVE = "last_active_time"
        private const val SESSION_TIMEOUT_MS = 5 * 60 * 1000L // 5 minutes
    }

    init {
        // Check if there's a valid session on initialization
        validateSession()
    }

    fun saveSession(userId: String, token: String) {
        sessionToken = token
        lastActiveTime = System.currentTimeMillis()

        encryptedPrefs.edit().apply {
            putString(KEY_SESSION_TOKEN, token)
            putString(KEY_USER_ID, userId)
            putLong(KEY_LAST_ACTIVE, lastActiveTime)
            apply()
        }

        _isLoggedIn.value = true
    }

    fun validateSession(): Boolean {
        val token = encryptedPrefs.getString(KEY_SESSION_TOKEN, null)
        val lastActive = encryptedPrefs.getLong(KEY_LAST_ACTIVE, 0L)
        val currentTime = System.currentTimeMillis()

        val isValid = token != null && 
                     (currentTime - lastActive) < SESSION_TIMEOUT_MS

        if (isValid) {
            sessionToken = token
            lastActiveTime = lastActive
            updateLastActive()
            _isLoggedIn.value = true
        } else {
            clearSession()
        }

        return isValid
    }

    fun updateLastActive() {
        lastActiveTime = System.currentTimeMillis()
        encryptedPrefs.edit()
            .putLong(KEY_LAST_ACTIVE, lastActiveTime)
            .apply()
    }

    fun getSessionToken(): String? = sessionToken

    fun getUserId(): String? = encryptedPrefs.getString(KEY_USER_ID, null)

    fun clearSession() {
        sessionToken = null
        lastActiveTime = 0L

        encryptedPrefs.edit().clear().apply()

        _isLoggedIn.value = false
    }

    fun isSessionExpired(): Boolean {
        val lastActive = encryptedPrefs.getLong(KEY_LAST_ACTIVE, 0L)
        return (System.currentTimeMillis() - lastActive) >= SESSION_TIMEOUT_MS
    }
}
