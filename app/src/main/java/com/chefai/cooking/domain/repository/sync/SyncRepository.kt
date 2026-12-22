package com.chefai.cooking.domain.repository.sync

/** Cloud copy of favorites and cooking preferences (F14). Does nothing for guests. */
interface SyncRepository {
    /** Schedules a background sync that runs once the device is online. */
    fun requestSync()

    /** Marks local preferences as newer than the cloud copy, then requests a sync. */
    suspend fun onPreferencesChanged()

    /** Before sign-out: drops queued work so it cannot run for the next account. */
    suspend fun stop()
}
