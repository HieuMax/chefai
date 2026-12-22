package com.chefai.cooking.data.repository.sync

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.chefai.cooking.data.repository.onboarding.toDomain
import com.chefai.cooking.data.repository.onboarding.toStored
import com.chefai.cooking.data.source.local.db.FavoriteDao
import com.chefai.cooking.data.source.local.db.FavoriteEntity
import com.chefai.cooking.data.source.local.db.RecipeDao
import com.chefai.cooking.data.source.local.db.RecipeEntity
import com.chefai.cooking.data.source.local.db.SyncState
import com.chefai.cooking.data.source.local.onboarding.OnboardingLocalDataSource
import com.chefai.cooking.data.source.local.onboarding.StoredOnboarding
import com.chefai.cooking.data.source.local.recipe.StoredRecipe
import com.chefai.cooking.data.source.remote.firebase.FirebaseServices
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * Two-way sync with `users/{uid}` in Firestore. Local pending changes win over the cloud copy;
 * everything else follows the cloud. Device clocks are never compared.
 */
class CloudSyncer @Inject constructor(
    private val firebase: FirebaseServices,
    private val favoriteDao: FavoriteDao,
    private val recipeDao: RecipeDao,
    private val onboardingDataSource: OnboardingLocalDataSource,
    private val dataStore: DataStore<Preferences>,
) {
    suspend fun sync() {
        // Read here, not passed in: queued work must never write one user's data under another account.
        val uid = firebase.auth?.currentUser?.takeUnless { it.isAnonymous }?.uid ?: return
        val userDocument = checkNotNull(firebase.firestore).collection("users").document(uid)
        syncPreferences(userDocument)
        syncFavorites(uid, userDocument)
    }

    private suspend fun syncFavorites(uid: String, userDocument: DocumentReference) {
        val cloud = userDocument.collection("favorites")
        val before = favoriteDao.getAll(uid)

        before.forEach { favorite ->
            when (favorite.syncState) {
                SyncState.PENDING_UPLOAD -> {
                    val payload = recipeDao.getPayload(favorite.recipeId) ?: return@forEach
                    cloud.document(favorite.recipeId)
                        .set(mapOf("recipe" to payload, "savedAt" to favorite.savedAt)).await()
                    favoriteDao.markUploaded(uid, favorite.recipeId)
                }
                SyncState.PENDING_DELETE -> {
                    cloud.document(favorite.recipeId).delete().await()
                    favoriteDao.deleteIf(uid, favorite.recipeId, SyncState.PENDING_DELETE)
                }
                SyncState.SYNCED -> Unit
            }
        }

        val remote = cloud.get(Source.SERVER).await().documents
        remote.forEach { document ->
            // Payloads from the cloud are validated like any other external data.
            val recipe = document.getString("recipe")?.let(StoredRecipe::fromJson)
                ?.takeIf { it.id == document.id && it.name.isNotBlank() && it.steps.isNotEmpty() } ?: return@forEach
            if (recipeDao.getPayload(recipe.id) == null) recipeDao.upsert(RecipeEntity(recipe.id, recipe.toJson()))
            favoriteDao.insertIfAbsent(
                FavoriteEntity(uid, recipe.id, document.getLong("savedAt") ?: 0L, SyncState.SYNCED),
            )
        }

        // Synced earlier but no longer in the cloud: removed on another device.
        val remoteIds = remote.mapTo(mutableSetOf()) { it.id }
        before.filter { it.syncState == SyncState.SYNCED && it.recipeId !in remoteIds }
            .forEach { favoriteDao.deleteIf(uid, it.recipeId, SyncState.SYNCED) }
    }

    private suspend fun syncPreferences(userDocument: DocumentReference) {
        val hasLocalChanges = dataStore.data.first()[PREFERENCES_DIRTY] == true
        val remote = userDocument.get(Source.SERVER).await()
        if (hasLocalChanges || !remote.contains(DIETS)) {
            val local = onboardingDataSource.stored.first()
            userDocument.set(
                mapOf(
                    DIETS to local.dietaryPreferenceIds.toList(),
                    GOALS to local.cookingGoalIds.toList(),
                    EXPERIENCE to local.cookingExperienceId,
                ),
                SetOptions.merge(),
            ).await()
            // Cleared only if nothing changed during the upload; otherwise the next sync sends it.
            if (onboardingDataSource.stored.first() == local) dataStore.edit { it.remove(PREFERENCES_DIRTY) }
        } else {
            // Through the domain model, which drops ids this app version does not know.
            onboardingDataSource.save(remote.toStoredOnboarding().toDomain().preferences.toStored(completed = true))
        }
    }

    private fun DocumentSnapshot.toStoredOnboarding() = StoredOnboarding(
        completed = true,
        dietaryPreferenceIds = strings(DIETS),
        cookingGoalIds = strings(GOALS),
        cookingExperienceId = get(EXPERIENCE) as? String,
    )

    private fun DocumentSnapshot.strings(field: String): Set<String> =
        (get(field) as? List<*>).orEmpty().filterIsInstance<String>().toSet()

    private companion object {
        const val DIETS = "dietaryPreferences"
        const val GOALS = "cookingGoals"
        const val EXPERIENCE = "cookingExperience"
    }
}
