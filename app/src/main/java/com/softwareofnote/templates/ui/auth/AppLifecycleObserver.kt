package com.softwareofnote.templates.ui.auth

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.softwareofnote.templates.data.manager.SessionManager
import javax.inject.Inject

class AppLifecycleObserver @Inject constructor(
    private val sessionManager: SessionManager,
    private val onSessionInvalidated: () -> Unit
) : DefaultLifecycleObserver {

    override fun onStop(owner: LifecycleOwner) {
        super.onStop(owner)
        // App is going to background, record the time
        sessionManager.updateLastActive()
    }

    override fun onStart(owner: LifecycleOwner) {
        super.onStart(owner)
        // App is coming back from background, validate session
        if (!sessionManager.validateSession()) {
            onSessionInvalidated()
        }
    }
}
