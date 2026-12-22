package com.chefai.cooking.domain.usecase.recipe

import javax.inject.Inject

data class RecipeUseCase @Inject constructor(
    val searchRecipes: SearchRecipes,
    val getRecipeDetails: GetRecipeDetails,
    val observeFavorites: ObserveFavorites,
    val observeIsFavorite: ObserveIsFavorite,
    val setFavorite: SetFavorite,
    val trackCookingCompleted: TrackCookingCompleted,
)
