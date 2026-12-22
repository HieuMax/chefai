package com.chefai.cooking.data.source.remote.backend

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.chefai.cooking.BuildConfig
import com.chefai.cooking.data.source.remote.firebase.FirebaseServices
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Proves who the user is to the backend: a Firebase ID token, with an anonymous user created on
 * first use (F12 §6.1). Debug builds without Firebase use a random install id, which the backend
 * accepts only in demo mode.
 */
@Singleton
class BackendIdentity @Inject constructor(
    private val firebase: FirebaseServices,
    private val dataStore: DataStore<Preferences>,
) {
    private val signInLock = Mutex()

    suspend fun authorization(): String = "Bearer ${token()}"

    private suspend fun token(): String {
        val auth = firebase.auth
        if (auth == null) {
            check(BuildConfig.DEBUG) { "Release builds need google-services.json" }
            return "dev:${installId()}"
        }
        // Locked so parallel first requests do not create two anonymous users.
        val user = signInLock.withLock { auth.currentUser ?: auth.signInAnonymously().await().user }
        return checkNotNull(user?.getIdToken(false)?.await()?.token) { "Firebase returned no ID token" }
    }

    private suspend fun installId(): String {
        val key = stringPreferencesKey("dev_install_id")
        return dataStore.edit { it[key] = it[key] ?: UUID.randomUUID().toString() }[key]!!
    }
}
