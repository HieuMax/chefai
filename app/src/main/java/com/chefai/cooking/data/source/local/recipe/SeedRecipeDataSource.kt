package com.chefai.cooking.data.source.local.recipe

import javax.inject.Inject

/** Raw seed form of a recipe: stable string identifiers, as a future API or database would store them. */
data class SeedRecipe(
    val id: String,
    val name: String,
    val imageUrl: String?,
    val preparationTimeMinutes: Int?,
    val difficultyId: String?,
    val dietIds: Set<String>,
)

/**
 * Bundled MVP recipe content (approved F02 decision: static seed data until a recipe API exists).
 *
 * Names and photos come from TheMealDB (themealdb.com); ids are that site's meal ids. Diet tags
 * were derived from each recipe's TheMealDB ingredient list. Preparation times and difficulty are
 * editorial estimates for the seed set, not source data.
 */
class SeedRecipeDataSource @Inject constructor() {

    fun featured(): List<SeedRecipe> = FEATURED

    fun recommended(): List<SeedRecipe> = RECOMMENDED

    private companion object {
        const val IMAGE_BASE = "https://www.themealdb.com/images/media/meals/"

        const val VEGETARIAN = "vegetarian"
        const val VEGAN = "vegan"
        const val GLUTEN_FREE = "gluten_free"
        const val DAIRY_FREE = "dairy_free"

        val FEATURED = listOf(
            SeedRecipe("52963", "Shakshuka", IMAGE_BASE + "g373701551450225.jpg", 30, "easy",
                setOf(VEGETARIAN, GLUTEN_FREE)),
            SeedRecipe("52772", "Teriyaki Chicken Casserole", IMAGE_BASE + "wvpsxx1468256321.jpg", 50, "medium",
                setOf(DAIRY_FREE)),
            SeedRecipe("52775", "Vegan Lasagna", IMAGE_BASE + "rvxxuy1468312893.jpg", 75, "hard",
                setOf(VEGETARIAN, VEGAN, DAIRY_FREE)),
            SeedRecipe("52960", "Salmon Avocado Salad", IMAGE_BASE + "1549542994.jpg", 20, "easy",
                setOf(GLUTEN_FREE, DAIRY_FREE)),
        )

        val RECOMMENDED = listOf(
            SeedRecipe("52870", "Chickpea Fajitas", IMAGE_BASE + "tvtxpq1511464705.jpg", 25, "easy",
                setOf(VEGETARIAN, GLUTEN_FREE)),
            SeedRecipe("52770", "Spaghetti Bolognese", IMAGE_BASE + "sutysw1468247559.jpg", 60, "medium",
                emptySet()),
            SeedRecipe("53199", "Thai Beef Stir-Fry", IMAGE_BASE + "kyuxew1763479470.jpg", 20, "easy",
                setOf(DAIRY_FREE)),
            SeedRecipe("53240", "Tofu, Greens & Cashew Stir-Fry", IMAGE_BASE + "minfsc1763766806.jpg", 25, "easy",
                setOf(VEGETARIAN, VEGAN, DAIRY_FREE)),
            SeedRecipe("52908", "Ratatouille", IMAGE_BASE + "wrpwuu1511786491.jpg", 70, "medium",
                setOf(VEGETARIAN, VEGAN, GLUTEN_FREE, DAIRY_FREE)),
            SeedRecipe("52869", "Tahini Lentils", IMAGE_BASE + "vpxyqt1511464175.jpg", 35, "easy",
                setOf(VEGETARIAN, VEGAN, GLUTEN_FREE, DAIRY_FREE)),
            SeedRecipe("52823", "Salmon Prawn Risotto", IMAGE_BASE + "xxrxux1503070723.jpg", 45, "medium",
                setOf(GLUTEN_FREE)),
            SeedRecipe("52855", "Banana Pancakes", IMAGE_BASE + "sywswr1511383814.jpg", 15, "easy",
                setOf(VEGETARIAN, GLUTEN_FREE, DAIRY_FREE)),
        )
    }
}
