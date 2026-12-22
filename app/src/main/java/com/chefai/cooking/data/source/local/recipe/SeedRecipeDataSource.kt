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
    val categoryIds: Set<String> = emptySet(),
    val tagIds: Set<String> = emptySet(),
)

/** Raw seed form of a Discover category: its id and the recipe whose photo represents it. */
data class SeedCategory(
    val id: String,
    val coverRecipeId: String?,
)

/**
 * Bundled MVP recipe content (approved F02 and F03 decisions: static seed data until a recipe API exists).
 *
 * Names and photos come from TheMealDB (themealdb.com); ids are that site's meal ids. Diet tags
 * were derived from each recipe's TheMealDB ingredient list. Preparation times, difficulty,
 * meal categories and the healthy / high-protein tags are editorial estimates for the seed set,
 * not source data.
 */
class SeedRecipeDataSource @Inject constructor() {

    fun featured(): List<SeedRecipe> = FEATURED

    fun recommended(): List<SeedRecipe> = RECOMMENDED

    /** The whole catalog: Home's recipes first, then recipes that appear only on Discover. */
    fun all(): List<SeedRecipe> = FEATURED + RECOMMENDED + DISCOVER_ONLY

    fun categories(): List<SeedCategory> = CATEGORIES

    private companion object {
        const val IMAGE_BASE = "https://www.themealdb.com/images/media/meals/"

        const val VEGETARIAN = "vegetarian"
        const val VEGAN = "vegan"
        const val GLUTEN_FREE = "gluten_free"
        const val DAIRY_FREE = "dairy_free"

        const val BREAKFAST = "breakfast"
        const val LUNCH = "lunch"
        const val DINNER = "dinner"
        const val DESSERT = "dessert"
        const val SNACK = "snack"
        const val DRINK = "drink"

        const val HEALTHY = "healthy"
        const val HIGH_PROTEIN = "high_protein"

        val FEATURED = listOf(
            SeedRecipe("52963", "Shakshuka", IMAGE_BASE + "g373701551450225.jpg", 30, "easy",
                setOf(VEGETARIAN, GLUTEN_FREE), categoryIds = setOf(BREAKFAST, LUNCH), tagIds = setOf(HEALTHY)),
            SeedRecipe("52772", "Teriyaki Chicken Casserole", IMAGE_BASE + "wvpsxx1468256321.jpg", 50, "medium",
                setOf(DAIRY_FREE), categoryIds = setOf(DINNER), tagIds = setOf(HIGH_PROTEIN)),
            SeedRecipe("52775", "Vegan Lasagna", IMAGE_BASE + "rvxxuy1468312893.jpg", 75, "hard",
                setOf(VEGETARIAN, VEGAN, DAIRY_FREE), categoryIds = setOf(DINNER), tagIds = setOf(HEALTHY)),
            SeedRecipe("52960", "Salmon Avocado Salad", IMAGE_BASE + "1549542994.jpg", 20, "easy",
                setOf(GLUTEN_FREE, DAIRY_FREE), categoryIds = setOf(LUNCH), tagIds = setOf(HEALTHY, HIGH_PROTEIN)),
        )

        val RECOMMENDED = listOf(
            SeedRecipe("52870", "Chickpea Fajitas", IMAGE_BASE + "tvtxpq1511464705.jpg", 25, "easy",
                setOf(VEGETARIAN, GLUTEN_FREE), categoryIds = setOf(LUNCH, DINNER), tagIds = setOf(HEALTHY)),
            SeedRecipe("52770", "Spaghetti Bolognese", IMAGE_BASE + "sutysw1468247559.jpg", 60, "medium",
                emptySet(), categoryIds = setOf(DINNER), tagIds = setOf(HIGH_PROTEIN)),
            SeedRecipe("53199", "Thai Beef Stir-Fry", IMAGE_BASE + "kyuxew1763479470.jpg", 20, "easy",
                setOf(DAIRY_FREE), categoryIds = setOf(DINNER), tagIds = setOf(HIGH_PROTEIN)),
            SeedRecipe("53240", "Tofu, Greens & Cashew Stir-Fry", IMAGE_BASE + "minfsc1763766806.jpg", 25, "easy",
                setOf(VEGETARIAN, VEGAN, DAIRY_FREE), categoryIds = setOf(DINNER), tagIds = setOf(HEALTHY)),
            SeedRecipe("52908", "Ratatouille", IMAGE_BASE + "wrpwuu1511786491.jpg", 70, "medium",
                setOf(VEGETARIAN, VEGAN, GLUTEN_FREE, DAIRY_FREE), categoryIds = setOf(LUNCH, DINNER),
                tagIds = setOf(HEALTHY)),
            SeedRecipe("52869", "Tahini Lentils", IMAGE_BASE + "vpxyqt1511464175.jpg", 35, "easy",
                setOf(VEGETARIAN, VEGAN, GLUTEN_FREE, DAIRY_FREE), categoryIds = setOf(LUNCH),
                tagIds = setOf(HEALTHY, HIGH_PROTEIN)),
            SeedRecipe("52823", "Salmon Prawn Risotto", IMAGE_BASE + "xxrxux1503070723.jpg", 45, "medium",
                setOf(GLUTEN_FREE), categoryIds = setOf(DINNER), tagIds = setOf(HIGH_PROTEIN)),
            SeedRecipe("52855", "Banana Pancakes", IMAGE_BASE + "sywswr1511383814.jpg", 15, "easy",
                setOf(VEGETARIAN, GLUTEN_FREE, DAIRY_FREE), categoryIds = setOf(BREAKFAST), tagIds = setOf(HEALTHY)),
        )

        /** Added for F03 so every category has content (TheMealDB has a single drink recipe). */
        val DISCOVER_ONLY = listOf(
            SeedRecipe("53331", "Oatmeal Pancakes", IMAGE_BASE + "c400ok1764439058.jpg", 25, "easy",
                setOf(VEGETARIAN), categoryIds = setOf(BREAKFAST)),
            SeedRecipe("52895", "English Breakfast", IMAGE_BASE + "utxryw1511721587.jpg", 30, "medium",
                emptySet(), categoryIds = setOf(BREAKFAST), tagIds = setOf(HIGH_PROTEIN)),
            SeedRecipe("52965", "Breakfast Potatoes", IMAGE_BASE + "1550441882.jpg", 35, "easy",
                setOf(GLUTEN_FREE, DAIRY_FREE), categoryIds = setOf(BREAKFAST)),
            SeedRecipe("53091", "Falafel Pita Sandwich with Tahini Sauce", IMAGE_BASE + "ae6clc1760524712.jpg", 30,
                "easy", setOf(VEGETARIAN, VEGAN, DAIRY_FREE), categoryIds = setOf(LUNCH), tagIds = setOf(HEALTHY)),
            SeedRecipe("52955", "Egg Drop Soup", IMAGE_BASE + "1529446137.jpg", 20, "easy",
                setOf(DAIRY_FREE), categoryIds = setOf(LUNCH), tagIds = setOf(HEALTHY)),
            SeedRecipe("52853", "Chocolate Avocado Mousse", IMAGE_BASE + "uttuxy1511382180.jpg", 10, "easy",
                setOf(VEGETARIAN, GLUTEN_FREE, DAIRY_FREE), categoryIds = setOf(DESSERT), tagIds = setOf(HEALTHY)),
            SeedRecipe("52860", "Chocolate Raspberry Brownies", IMAGE_BASE + "yypvst1511386427.jpg", 45, "medium",
                setOf(VEGETARIAN), categoryIds = setOf(DESSERT)),
            SeedRecipe("52858", "New York Cheesecake", IMAGE_BASE + "swttys1511385853.jpg", 90, "hard",
                setOf(VEGETARIAN), categoryIds = setOf(DESSERT)),
            SeedRecipe("52893", "Apple & Blackberry Crumble", IMAGE_BASE + "xvsurr1511719182.jpg", 60, "medium",
                setOf(VEGETARIAN), categoryIds = setOf(DESSERT)),
            SeedRecipe("53269", "Hummus", IMAGE_BASE + "gpon5u1763801180.jpg", 10, "easy",
                setOf(VEGETARIAN, GLUTEN_FREE), categoryIds = setOf(SNACK), tagIds = setOf(HEALTHY)),
            SeedRecipe("53266", "Falafel", IMAGE_BASE + "u5e9qq1763795441.jpg", 40, "medium",
                setOf(VEGETARIAN, GLUTEN_FREE, DAIRY_FREE), categoryIds = setOf(SNACK), tagIds = setOf(HEALTHY)),
            SeedRecipe("53569", "Creamy Mango Smoothie", IMAGE_BASE + "pjbaq11784731571.jpg", 5, "easy",
                setOf(VEGETARIAN, GLUTEN_FREE), categoryIds = setOf(DRINK)),
        )

        val CATEGORIES = listOf(
            SeedCategory(BREAKFAST, coverRecipeId = "52855"),
            SeedCategory(LUNCH, coverRecipeId = "52960"),
            SeedCategory(DINNER, coverRecipeId = "52770"),
            SeedCategory(DESSERT, coverRecipeId = "52860"),
            SeedCategory(SNACK, coverRecipeId = "53269"),
            SeedCategory(DRINK, coverRecipeId = "53569"),
        )
    }
}
