package com.nutrimate.app.ui.screens.home

import com.nutrimate.app.data.repository.RecipeOfDay

data class HomeUiState(
    val welcomeMessage: String = "Good morning, Alex",
    val recipeOfDay: RecipeOfDay? = null,
    val isLoading: Boolean = false
)
