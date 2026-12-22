package com.chefai.cooking.presentation.discover

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.chefai.cooking.R
import com.chefai.cooking.domain.model.discover.RecipeCollection
import com.chefai.cooking.domain.model.discover.RecipeCollectionRules
import com.chefai.cooking.domain.model.recipe.RecipeCategory

@StringRes
fun RecipeCategory.labelRes(): Int = when (this) {
    RecipeCategory.BREAKFAST -> R.string.category_breakfast
    RecipeCategory.LUNCH -> R.string.category_lunch
    RecipeCategory.DINNER -> R.string.category_dinner
    RecipeCategory.DESSERT -> R.string.category_dessert
    RecipeCategory.SNACK -> R.string.category_snack
    RecipeCategory.DRINK -> R.string.category_drink
}

@StringRes
fun RecipeCollection.titleRes(): Int = when (this) {
    RecipeCollection.QUICK_AND_EASY -> R.string.collection_quick_and_easy_title
    RecipeCollection.HEALTHY -> R.string.collection_healthy_title
    RecipeCollection.HIGH_PROTEIN -> R.string.collection_high_protein_title
}

@Composable
fun RecipeCollection.description(): String = when (this) {
    RecipeCollection.QUICK_AND_EASY ->
        stringResource(R.string.collection_quick_and_easy_description, RecipeCollectionRules.QUICK_MAX_MINUTES)
    RecipeCollection.HEALTHY -> stringResource(R.string.collection_healthy_description)
    RecipeCollection.HIGH_PROTEIN -> stringResource(R.string.collection_high_protein_description)
}
