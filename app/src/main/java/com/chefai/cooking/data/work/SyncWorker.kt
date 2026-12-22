package com.chefai.cooking.data.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.chefai.cooking.data.repository.sync.CloudSyncer
import com.chefai.cooking.domain.repository.analytics.AnalyticsTracker
import com.google.firebase.firestore.FirebaseFirestoreException
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException

/** Safe to interrupt and repeat: pending changes stay marked in Room until the cloud confirms them. */
@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted parameters: WorkerParameters,
    private val syncer: CloudSyncer,
    private val analytics: AnalyticsTracker,
) : CoroutineWorker(context, parameters) {

    override suspend fun doWork(): Result = try {
        syncer.sync()
        Result.success()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        // Retrying cannot fix missing permission (rules not deployed, or signed out meanwhile).
        val permanent = (e as? FirebaseFirestoreException)?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
        if (permanent || runAttemptCount >= MAX_ATTEMPTS) {
            analytics.recordError(e)
            Result.failure()
        } else {
            Result.retry()
        }
    }

    private companion object {
        const val MAX_ATTEMPTS = 5
    }
}
