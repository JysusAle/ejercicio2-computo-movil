package com.jysusale.hyrulecompendium.ui

import com.jysusale.hyrulecompendium.R

enum class CompendiumCategory(
    val apiKey: String,
    val labelResource: Int
) {
    CREATURES("creatures", R.string.category_creatures),
    EQUIPMENT("equipment", R.string.category_equipment),
    MATERIALS("materials", R.string.category_materials),
    MONSTERS("monsters", R.string.category_monsters),
    TREASURE("treasure", R.string.category_treasure)
}
