package com.chefai.cooking.application

import com.chefai.cooking.data.repository.config.FirebaseRemoteSettings
import com.chefai.cooking.domain.repository.monetization.SubscriptionRepository
import com.chefai.cooking.domain.repository.monetization.UsageRepository
import com.chefai.cooking.domain.repository.sync.SyncRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Background work at app start. Nothing here blocks the UI, and every part tolerates being offline. */
class SessionStarter @Inject constructor(
    private val appScope: CoroutineScope,
    private val remoteSettings: FirebaseRemoteSettings,
    private val subscriptionRepository: SubscriptionRepository,
    private val usageRepository: UsageRepository,
    private val syncRepository: SyncRepository,
) {
    fun start() {
        appScope.launch { remoteSettings.fetch() }
        appScope.launch {
            // Picks up renewals and purchases that completed while the app was closed (F15 §11.3).
            val restored = subscriptionRepository.restore().getOrDefault(false)
            if (!restored) usageRepository.refresh()
        }
        syncRepository.requestSync()
    }
}
