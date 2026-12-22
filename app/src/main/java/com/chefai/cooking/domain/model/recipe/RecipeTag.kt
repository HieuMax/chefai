package com.chefai.cooking.domain.model.recipe

/** Editorial recipe traits used by rule-based collections (F03). Stable [id]s are what data sources store. */
enum class RecipeTag(val id: String) {
    HEALTHY("healthy"),
    HIGH_PROTEIN("high_protein"),
}
