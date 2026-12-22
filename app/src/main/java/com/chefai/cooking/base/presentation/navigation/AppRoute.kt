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

/** F07 Saved recipes: top-level tab. */
@Serializable
data object Saved : AppRoute

/** F13 Profile: top-level tab. */
@Serializable
data object Profile : AppRoute

/** F04 Search, opened from the Home and Discover search entries. */
@Serializable
data object Search : AppRoute

/** F08 AI Recipe Generator, opened from the Home and Discover AI CTAs. */
@Serializable
data object RecipeGenerator : AppRoute

/** F05 Recipe Detail for [recipeId]; also shows AI-generated recipes (F09). */
@Serializable
data class RecipeDetail(val recipeId: String) : AppRoute

/** F03 recipe listing for one category; [categoryId] is a RecipeCategory id. */
@Serializable
data class CategoryRecipes(val categoryId: String) : AppRoute

/** F03 full listing of one curated collection ("See all"); [collectionId] is a RecipeCollection id. */
@Serializable
data class CollectionRecipes(val collectionId: String) : AppRoute

/** F06 Cooking Mode. */
@Serializable
data class CookingMode(val recipeId: String) : AppRoute

/** F10 Ingredient Scanner; returns the confirmed ingredients to [RecipeGenerator]. */
@Serializable
data object IngredientScanner : AppRoute

/** F11 Cooking Assistant. [step] is the 1-based cooking step, or 0 outside Cooking Mode. */
@Serializable
data class CookingAssistant(val recipeId: String, val step: Int = 0) : AppRoute

/** F15 Paywall. [source] is the entry point, for analytics. */
@Serializable
data class Paywall(val source: String) : AppRoute

/** F13 editing of the preferences collected by onboarding. */
@Serializable
data object EditPreferences : AppRoute
