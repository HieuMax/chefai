package com.chefai.cooking.data.repository.favorite

import com.chefai.cooking.data.source.local.db.FavoriteDao
import com.chefai.cooking.data.source.local.db.FavoriteEntity
import com.chefai.cooking.data.source.local.db.GUEST_OWNER
import com.chefai.cooking.data.source.local.db.SyncState
import com.chefai.cooking.data.source.local.recipe.StoredRecipe
import com.chefai.cooking.domain.model.account.Account
import com.chefai.cooking.domain.model.recipe.Recipe
import com.chefai.cooking.domain.repository.account.AuthRepository
import com.chefai.cooking.domain.repository.favorite.FavoriteRepository
import com.chefai.cooking.domain.repository.sync.SyncRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import java.time.Clock
import javax.inject.Inject

/** Room is the source of truth; the cloud copy follows in the background. */
@OptIn(ExperimentalCoroutinesApi::class)
class FavoriteRepositoryImpl @Inject constructor(
    private val favoriteDao: FavoriteDao,
    private val authRepository: AuthRepository,
    private val syncRepository: SyncRepository,
    private val clock: Clock,
) : FavoriteRepository {

    override fun observeFavorites(): Flow<List<Recipe>> = authRepository.account
        .flatMapLatest { favoriteDao.observePayloads(it.ownerId) }
        .map { payloads -> payloads.mapNotNull { StoredRecipe.fromJson(it)?.toDomain()?.recipe } }

    override fun observeIsFavorite(recipeId: String): Flow<Boolean> = authRepository.account
        .flatMapLatest { favoriteDao.observeIsFavorite(it.ownerId, recipeId) }

    override suspend fun setFavorite(recipeId: String, isFavorite: Boolean): Result<Unit> = try {
        val account = authRepository.account.value
        when {
            isFavorite -> favoriteDao.upsert(
                FavoriteEntity(account.ownerId, recipeId, clock.millis(), SyncState.PENDING_UPLOAD),
            )
            account is Account.SignedIn -> favoriteDao.markDeleted(account.uid, recipeId)
            // Nothing in the cloud to delete for a guest.
            else -> favoriteDao.deleteIf(GUEST_OWNER, recipeId, SyncState.PENDING_UPLOAD)
        }
        syncRepository.requestSync()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun moveGuestFavoritesTo(uid: String) = favoriteDao.moveOwner(GUEST_OWNER, uid)

    private val Account.ownerId: String
        get() = when (this) {
            Account.Guest -> GUEST_OWNER
            is Account.SignedIn -> uid
        }
}
