package com.chefai.cooking.data.repository.recipe

import com.chefai.cooking.data.source.local.recipe.SeedRecipeDataSource
import com.chefai.cooking.domain.model.recipe.Recipe
import com.chefai.cooking.domain.model.recipe.RecipeCategoryPreview
import com.chefai.cooking.domain.repository.recipe.RecipeRepository
import javax.inject.Inject

/**
 * Serves the bundled seed recipes. The seed source is in memory and cannot fail; a remote or
 * database source replacing it must map its failures to RecipeLoadException and should cache the
 * catalog, since Home and Discover both read it (F03 §12: no duplicate requests).
 */
class RecipeRepositoryImpl @Inject constructor(
    private val seedDataSource: SeedRecipeDataSource,
) : RecipeRepository {

    override suspend fun getFeaturedRecipes(): Result<List<Recipe>> =
        Result.success(seedDataSource.featured().toDomain())

    override suspend fun getRecommendedRecipes(): Result<List<Recipe>> =
        Result.success(seedDataSource.recommended().toDomain())

    override suspend fun getAllRecipes(): Result<List<Recipe>> =
        Result.success(seedDataSource.all().toDomain())

    override suspend fun getCategories(): Result<List<RecipeCategoryPreview>> =
        Result.success(seedDataSource.categories().toDomain(seedDataSource.all().toDomain()))
}
