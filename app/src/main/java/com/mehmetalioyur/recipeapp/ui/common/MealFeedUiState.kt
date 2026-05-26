package com.mehmetalioyur.recipeapp.ui.common

import com.mehmetalioyur.recipeapp.model.meal.Meal

sealed class MealFeedUiState {
    data object Idle : MealFeedUiState()
    data object Loading : MealFeedUiState()
    data class Content(val meals: List<Meal>) : MealFeedUiState()
    data class Empty(val message: String? = null) : MealFeedUiState()
    data class Error(val message: String? = null) : MealFeedUiState()
}
