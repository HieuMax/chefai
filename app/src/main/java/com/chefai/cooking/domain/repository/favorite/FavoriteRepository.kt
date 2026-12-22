package com.chefai.cooking.domain.repository.favorite

import com.chefai.cooking.domain.model.recipe.Recipe
import kotlinx.coroutines.flow.Flow

/** Favorites of the current account; guests and each signed-in user have separate lists. */
interface FavoriteRepository {
    /** Newest first. */
    fun observeFavorites(): Flow<List<Recipe>>

    fun observeIsFavorite(recipeId: String): Flow<Boolean>

    /** Idempotent. The recipe's details must have been loaded before it is saved. */
    suspend fun setFavorite(recipeId: String, isFavorite: Boolean): Result<Unit>

    /** Moves what was saved as a guest to the account that has just signed in. */
    suspend fun moveGuestFavoritesTo(uid: String)
}
