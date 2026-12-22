package com.chefai.cooking.presentation.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chefai.cooking.domain.model.recipe.Recipe
import com.chefai.cooking.domain.usecase.recipe.RecipeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** Read-only list: recipes are saved and removed on Recipe Detail, and Room pushes every change here. */
@HiltViewModel
class SavedViewModel @Inject constructor(recipeUseCase: RecipeUseCase) : ViewModel() {

    /** Null while the database is being read. */
    val recipes: StateFlow<List<Recipe>?> = recipeUseCase.observeFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
