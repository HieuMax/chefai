package com.chefai.cooking.base.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoute

/** Nested graph holding the onboarding destinations; scopes the shared OnboardingViewModel. */
@Serializable
data object OnboardingGraph : AppRoute

/** F01-01 Welcome. */
@Serializable
data object Welcome : AppRoute

/** F01-02..05 Feature Introduction and preference steps (one pager). */
@Serializable
data object OnboardingSteps : AppRoute

/** F01-06 Completion. */
@Serializable
data object OnboardingCompletion : AppRoute

/** F02 Home: root of the main app and first top-level destination. */
@Serializable
data object Home : AppRoute

/** F03 Discover: top-level tab. */
@Serializable
data object Discover : AppRoute

/** Top-level tab; placeholder until F08. */
@Serializable
data object Saved : AppRoute

/** Top-level tab; placeholder until F14. */
@Serializable
data object Profile : AppRoute

/** Opened from the Home and Discover search entries; placeholder until F04. */
@Serializable
data object Search : AppRoute

/** Opened from the Home and Discover AI CTAs; placeholder until F06. */
@Serializable
data object RecipeGenerator : AppRoute

/** Recipe Detail for [recipeId] (the Recipe Detail navigation contract); placeholder until F05. */
@Serializable
data class RecipeDetail(val recipeId: String) : AppRoute

/** F03 recipe listing for one category; [categoryId] is a RecipeCategory id. */
@Serializable
data class CategoryRecipes(val categoryId: String) : AppRoute

/** F03 full listing of one curated collection ("See all"); [collectionId] is a RecipeCollection id. */
@Serializable
data class CollectionRecipes(val collectionId: String) : AppRoute
