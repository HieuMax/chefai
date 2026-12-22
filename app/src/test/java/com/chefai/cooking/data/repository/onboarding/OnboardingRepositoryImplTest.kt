package com.chefai.cooking.data.repository.onboarding

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.chefai.cooking.data.source.local.onboarding.OnboardingLocalDataSource
import com.chefai.cooking.domain.model.onboarding.CookingExperience
import com.chefai.cooking.domain.model.onboarding.CookingGoal
import com.chefai.cooking.domain.model.onboarding.DietaryPreference
import com.chefai.cooking.domain.model.onboarding.OnboardingPreferences
import com.chefai.cooking.domain.model.onboarding.OnboardingState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** Uses a real file-backed DataStore so persistence and key mapping are exercised end to end. */
class OnboardingRepositoryImplTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private val testScope = TestScope(StandardTestDispatcher())
    private val scopes = mutableListOf<CoroutineScope>()

    private fun dataStoreAt(file: File) = PreferenceDataStoreFactory.create(
        scope = CoroutineScope(testScope.coroutineContext + SupervisorJob()).also { scopes += it },
        produceFile = { file },
    )

    @After
    fun tearDown() = scopes.forEach { it.cancel() }

    @Test
    fun defaults_whenNothingStored() = testScope.runTest {
        val repository = OnboardingRepositoryImpl(OnboardingLocalDataSource(dataStoreAt(File(tmp.root, "a.preferences_pb"))))
        assertEquals(OnboardingState(), repository.observeOnboardingState().first())
    }

    @Test
    fun completeOnboarding_persistsPreferencesAndCompletion_acrossInstances() = testScope.runTest {
        val file = File(tmp.root, "b.preferences_pb")
        val preferences = OnboardingPreferences(
            dietaryPreferences = setOf(DietaryPreference.VEGAN, DietaryPreference.GLUTEN_FREE),
            cookingGoals = setOf(CookingGoal.QUICK_AND_EASY),
            cookingExperience = CookingExperience.ADVANCED,
        )

        val first = OnboardingRepositoryImpl(OnboardingLocalDataSource(dataStoreAt(file)))
        assertTrue(first.completeOnboarding(preferences).isSuccess)
        scopes.forEach { it.cancel() } // close the first DataStore, as an app restart would

        val restarted = OnboardingRepositoryImpl(OnboardingLocalDataSource(dataStoreAt(file)))
        assertEquals(OnboardingState(isCompleted = true, preferences = preferences), restarted.observeOnboardingState().first())
    }

    @Test
    fun completeOnboarding_withEmptyPreferences_isValid() = testScope.runTest {
        val repository = OnboardingRepositoryImpl(OnboardingLocalDataSource(dataStoreAt(File(tmp.root, "c.preferences_pb"))))
        assertTrue(repository.completeOnboarding(OnboardingPreferences()).isSuccess)
        assertEquals(OnboardingState(isCompleted = true), repository.observeOnboardingState().first())
    }

    @Test
    fun storedValues_useStableIdentifiers_andUnknownIdsAreIgnored() = testScope.runTest {
        val dataStore = dataStoreAt(File(tmp.root, "d.preferences_pb"))
        dataStore.edit {
            it[stringSetPreferencesKey("dietary_preferences")] = setOf("vegan", "removed_option")
            it[stringPreferencesKey("cooking_experience")] = "unknown_level"
        }
        val repository = OnboardingRepositoryImpl(OnboardingLocalDataSource(dataStore))

        val state = repository.observeOnboardingState().first()

        assertEquals(setOf(DietaryPreference.VEGAN), state.preferences.dietaryPreferences)
        assertEquals(null, state.preferences.cookingExperience)
    }
}
