package com.classy.common.model

data class Ingredient(
    val name: String,
    val isAvailable: Boolean = true,
    val isSelected: Boolean = true,
    val isRequired: Boolean = false
)

data class MenuItem(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val category: String,
    val isAvailable: Boolean = true,
    val ingredients: List<Ingredient> = emptyList()
)
