package com.mehmetalioyur.recipeapp.ui.search

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mehmetalioyur.recipeapp.model.meal.MealModel
import com.mehmetalioyur.recipeapp.repository.RecipeRepository
import com.mehmetalioyur.recipeapp.ui.common.MealFeedUiState
import com.mehmetalioyur.recipeapp.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

internal const val SEARCH_DEBOUNCE_MS = 350L

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: RecipeRepository
) : ViewModel() {

    private val _uiState = MutableLiveData<MealFeedUiState>(MealFeedUiState.Idle)
    val uiState: LiveData<MealFeedUiState>
        get() = _uiState

    private var currentQuery = ""
    private var lastExecutedQuery = ""
    private var searchJob: Job? = null

    fun onQueryChanged(query: String) {
        val normalizedQuery = query.trim()
        currentQuery = normalizedQuery

        if (normalizedQuery.isBlank()) {
            searchJob?.cancel()
            lastExecutedQuery = ""
            _uiState.value = MealFeedUiState.Idle
            return
        }

        if (normalizedQuery == lastExecutedQuery) {
            return
        }

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            executeSearch(normalizedQuery)
        }
    }

    fun retry() {
        if (currentQuery.isBlank()) {
            _uiState.value = MealFeedUiState.Idle
            return
        }

        searchJob?.cancel()
        viewModelScope.launch {
            executeSearch(currentQuery, forceRefresh = true)
        }
    }

    private suspend fun executeSearch(query: String, forceRefresh: Boolean = false) {
        if (!forceRefresh && query == lastExecutedQuery) {
            return
        }

        _uiState.value = MealFeedUiState.Loading
        val response = repository.searchMealWithName(query)
        lastExecutedQuery = query
        _uiState.value = response.toUiState()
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
