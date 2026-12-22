package com.chefai.cooking.presentation.discover.browse

import com.chefai.cooking.domain.model.discover.RecipeBrowseSource
import com.chefai.cooking.domain.model.recipe.Recipe

sealed interface RecipeBrowseContentState {
    data object Loading : RecipeBrowseContentState
    data class Success(val recipes: List<Recipe>) : RecipeBrowseContentState
    data object Empty : RecipeBrowseContentState
    data object Error : RecipeBrowseContentState
}

/** Recipe listing for one category or collection. [source] keeps the destination context (F03 §6). */
data class RecipeBrowseState(
    val source: RecipeBrowseSource,
    val content: RecipeBrowseContentState = RecipeBrowseContentState.Loading,
)
