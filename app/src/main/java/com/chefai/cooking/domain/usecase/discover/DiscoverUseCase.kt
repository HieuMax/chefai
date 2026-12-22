package com.chefai.cooking.domain.usecase.discover

import javax.inject.Inject

data class DiscoverUseCase @Inject constructor(
    val getDiscoverCategories: GetDiscoverCategories,
    val getDiscoverCollections: GetDiscoverCollections,
    val getBrowseRecipes: GetBrowseRecipes,
)
