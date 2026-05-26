package com.mehmetalioyur.recipeapp.ui.meallist

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mehmetalioyur.recipeapp.model.meal.MealModel
import com.mehmetalioyur.recipeapp.repository.RecipeRepository
import com.mehmetalioyur.recipeapp.ui.common.MealFeedUiState
import com.mehmetalioyur.recipeapp.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MealListViewModel @Inject constructor(
    private val repository: RecipeRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val categoryName: String = savedStateHandle.get<String>("categoryName").orEmpty()
    private val countryOrCategory: Int = savedStateHandle.get<Int>("countryOrCategory") ?: 0

    private val _uiState = MutableLiveData<MealFeedUiState>()
    val uiState: LiveData<MealFeedUiState>
        get() = _uiState

    init {
        loadMeals()
    }

    fun retry() {
        loadMeals()
    }

    private fun loadMeals() {
        _uiState.value = MealFeedUiState.Loading
        viewModelScope.launch {
            val response = if (countryOrCategory == 0) {
                repository.filterByCategory(categoryName)
            } else {
                repository.filterByNation(categoryName)
            }
            _uiState.value = response.toUiState()
        }
    }

    private fun Resource<MealModel>.toUiState(): MealFeedUiState {
        return when (this) {
            is Resource.Success -> {
                val meals = data?.meals.orEmpty()
                if (meals.isEmpty()) {
                    MealFeedUiState.Empty(message)
                } else {
                    MealFeedUiState.Content(meals)
                }
            }

            is Resource.Error -> MealFeedUiState.Error(message)
            is Resource.Loading -> MealFeedUiState.Loading
        }
    }
}
