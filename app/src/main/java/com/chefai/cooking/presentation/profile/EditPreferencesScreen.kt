package com.chefai.cooking.presentation.profile

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chefai.cooking.R
import com.chefai.cooking.base.presentation.component.ChoiceChips
import com.chefai.cooking.base.presentation.component.ErrorText
import com.chefai.cooking.base.presentation.component.FormColumn
import com.chefai.cooking.base.presentation.component.PrimaryButton
import com.chefai.cooking.base.presentation.component.ScreenScaffold
import com.chefai.cooking.domain.model.onboarding.CookingExperience
import com.chefai.cooking.domain.model.onboarding.CookingGoal
import com.chefai.cooking.domain.model.onboarding.DietaryPreference
import com.chefai.cooking.domain.model.onboarding.OnboardingPreferences
import com.chefai.cooking.domain.model.onboarding.PreferenceSelectionRules
import com.chefai.cooking.presentation.onboarding.components.resources

/** Edits what onboarding collected, with the same options and rules (F13 §4.3). Back discards changes. */
@Composable
fun EditPreferencesScreen(viewModel: EditPreferencesViewModel, onBack: () -> Unit, onSaved: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ScreenScaffold(title = stringResource(R.string.profile_preferences), onBack = onBack) {
        val preferences = uiState.preferences ?: return@ScreenScaffold
        fun change(new: OnboardingPreferences) = viewModel.onEvent(EditPreferencesEvent.Changed(new))
        FormColumn {
            ChoiceChips(
                title = stringResource(R.string.dietary_title),
                options = DietaryPreference.entries,
                isSelected = { it in preferences.dietaryPreferences },
                onClick = {
                    val diets = PreferenceSelectionRules.toggleDietary(preferences.dietaryPreferences, it)
                    change(preferences.copy(dietaryPreferences = diets))
                },
                label = { stringResource(it.resources.label) },
            )
            ChoiceChips(
                title = stringResource(R.string.goals_title),
                options = CookingGoal.entries,
                isSelected = { it in preferences.cookingGoals },
                onClick = {
                    val goals = PreferenceSelectionRules.toggleGoal(preferences.cookingGoals, it)
                    change(preferences.copy(cookingGoals = goals))
                },
                label = { stringResource(it.resources.label) },
            )
            ChoiceChips(
                title = stringResource(R.string.experience_title),
                options = CookingExperience.entries,
                isSelected = { it == preferences.cookingExperience },
                onClick = {
                    val experience = PreferenceSelectionRules.selectExperience(preferences.cookingExperience, it)
                    change(preferences.copy(cookingExperience = experience))
                },
                label = { stringResource(it.resources.label) },
            )
            if (uiState.saveFailed) ErrorText(stringResource(R.string.completion_error))
            PrimaryButton(
                text = stringResource(R.string.action_save),
                onClick = { viewModel.onEvent(EditPreferencesEvent.Save(onSaved)) },
                isLoading = uiState.isSaving,
                loadingDescription = stringResource(R.string.completion_saving),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
