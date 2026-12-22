package com.chefai.cooking.data.source.local.onboarding

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

/** Raw persisted form of onboarding data: stable string identifiers, as stored. */
data class StoredOnboarding(
    val completed: Boolean = false,
    val dietaryPreferenceIds: Set<String> = emptySet(),
    val cookingGoalIds: Set<String> = emptySet(),
    val cookingExperienceId: String? = null,
)

/** DataStore Preferences access for onboarding (F01 spec §7 keys). */
class OnboardingLocalDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {

    /**
     * A corrupt or unreadable file is treated as "nothing stored" (the documented DataStore pattern),
     * so the user is shown onboarding again rather than being blocked at startup.
     */
    val stored: Flow<StoredOnboarding> = dataStore.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { prefs ->
            StoredOnboarding(
                completed = prefs[Keys.COMPLETED] ?: false,
                dietaryPreferenceIds = prefs[Keys.DIETARY] ?: emptySet(),
                cookingGoalIds = prefs[Keys.GOALS] ?: emptySet(),
                cookingExperienceId = prefs[Keys.EXPERIENCE],
            )
        }

    /** Writes everything in one DataStore transaction. Throws [IOException] if the write fails. */
    suspend fun save(stored: StoredOnboarding) {
        dataStore.edit { prefs ->
            prefs[Keys.DIETARY] = stored.dietaryPreferenceIds
            prefs[Keys.GOALS] = stored.cookingGoalIds
            val experience = stored.cookingExperienceId
            if (experience == null) prefs.remove(Keys.EXPERIENCE) else prefs[Keys.EXPERIENCE] = experience
            prefs[Keys.COMPLETED] = stored.completed
        }
    }


    private object Keys {
        val COMPLETED = booleanPreferencesKey("onboarding_completed")
        val DIETARY = stringSetPreferencesKey("dietary_preferences")
        val GOALS = stringSetPreferencesKey("cooking_goals")
        val EXPERIENCE = stringPreferencesKey("cooking_experience")
    }
}
