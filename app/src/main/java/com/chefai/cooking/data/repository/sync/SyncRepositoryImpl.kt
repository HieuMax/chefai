package com.chefai.cooking.data.repository.sync

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.chefai.cooking.data.work.SyncWorker
import com.chefai.cooking.domain.model.account.Account
import com.chefai.cooking.domain.repository.account.AuthRepository
import com.chefai.cooking.domain.repository.sync.SyncRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject

internal val PREFERENCES_DIRTY = booleanPreferencesKey("preferences_pending_upload")

class SyncRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val authRepository: AuthRepository,
    private val dataStore: DataStore<Preferences>,
) : SyncRepository {

    override fun requestSync() {
        if (authRepository.account.value !is Account.SignedIn) return
        val request = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_SECONDS, TimeUnit.SECONDS)
            .build()
        // Appending makes a change that arrives during a running sync get its own pass.
        WorkManager.getInstance(context)
            .enqueueUniqueWork(WORK_NAME, ExistingWorkPolicy.APPEND_OR_REPLACE, request)
    }

    override suspend fun onPreferencesChanged() {
        // A guest's choices are not marked: signing in should restore the account's preferences.
        if (authRepository.account.value !is Account.SignedIn) return
        dataStore.edit { it[PREFERENCES_DIRTY] = true }
        requestSync()
    }

    override suspend fun stop() {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        dataStore.edit { it.remove(PREFERENCES_DIRTY) }
    }

    private companion object {
        const val WORK_NAME = "cloud_sync"
        const val BACKOFF_SECONDS = 30L
    }
}
