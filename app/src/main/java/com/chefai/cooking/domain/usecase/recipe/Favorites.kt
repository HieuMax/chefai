package com.chefai.cooking.domain.usecase.recipe

import com.chefai.cooking.domain.model.analytics.AnalyticsEvent
import com.chefai.cooking.domain.model.recipe.Recipe
import com.chefai.cooking.domain.repository.analytics.AnalyticsTracker
import com.chefai.cooking.domain.repository.favorite.FavoriteRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveFavorites @Inject constructor(
    private val favoriteRepository: FavoriteRepository,
) {
    operator fun invoke(): Flow<List<Recipe>> = favoriteRepository.observeFavorites()
}

class ObserveIsFavorite @Inject constructor(
    private val favoriteRepository: FavoriteRepository,
) {
    operator fun invoke(recipeId: String): Flow<Boolean> = favoriteRepository.observeIsFavorite(recipeId)
}

class SetFavorite @Inject constructor(
    private val favoriteRepository: FavoriteRepository,
    private val analytics: AnalyticsTracker,
) {
    suspend operator fun invoke(recipeId: String, isFavorite: Boolean): Result<Unit> =
        favoriteRepository.setFavorite(recipeId, isFavorite)
            .onSuccess { analytics.log(AnalyticsEvent.FavoriteChanged(isFavorite)) }
            .onFailure(analytics::recordError)
}
