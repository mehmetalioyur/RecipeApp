package com.mehmetalioyur.recipeapp.ui.search

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.mehmetalioyur.recipeapp.model.meal.MealModel
import com.mehmetalioyur.recipeapp.repository.RecipeRepository
import com.mehmetalioyur.recipeapp.ui.common.MealFeedUiState
import com.mehmetalioyur.recipeapp.testsupport.FakeRecipeApiService
import com.mehmetalioyur.recipeapp.testsupport.FakeRecipesDao
import com.mehmetalioyur.recipeapp.testsupport.MainDispatcherRule
import com.mehmetalioyur.recipeapp.testsupport.sampleMeal
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun blankQuery_keepsIdleState() = runTest {
        val viewModel = createViewModel()
        val states = mutableListOf<MealFeedUiState>()
        val observer = Observer<MealFeedUiState> { states.add(it) }

        viewModel.uiState.observeForever(observer)
        viewModel.onQueryChanged("   ")
        advanceUntilIdle()

        assertEquals(MealFeedUiState.Idle, states.last())
        viewModel.uiState.removeObserver(observer)
    }

    @Test
    fun searchSuccess_emitsLoadingThenContent() = runTest {
        val api = FakeRecipeApiService().apply {
            searchResponse = Response.success(MealModel(listOf(sampleMeal())))
        }
        val repository = RecipeRepository(api, FakeRecipesDao())
        val viewModel = SearchViewModel(repository)
        val states = mutableListOf<MealFeedUiState>()
        val observer = Observer<MealFeedUiState> { states.add(it) }

        viewModel.uiState.observeForever(observer)
        viewModel.onQueryChanged("beef")
        advanceTimeBy(SEARCH_DEBOUNCE_MS)
        advanceUntilIdle()

        assertTrue(states.any { it is MealFeedUiState.Loading })
        assertEquals(MealFeedUiState.Content(listOf(sampleMeal())), states.last())
        assertEquals(1, api.searchCalls)
        viewModel.uiState.removeObserver(observer)
    }

    @Test
    fun repeatedSameQuery_doesNotTriggerDuplicateSearch() = runTest {
        val api = FakeRecipeApiService().apply {
            searchResponse = Response.success(MealModel(listOf(sampleMeal())))
        }
        val repository = RecipeRepository(api, FakeRecipesDao())
        val viewModel = SearchViewModel(repository)

        viewModel.onQueryChanged("beef")
        advanceTimeBy(SEARCH_DEBOUNCE_MS)
        advanceUntilIdle()

        viewModel.onQueryChanged("beef")
        advanceTimeBy(SEARCH_DEBOUNCE_MS)
        advanceUntilIdle()

        assertEquals(1, api.searchCalls)
    }

    @Test
    fun failedSearch_emitsErrorState() = runTest {
        val api = FakeRecipeApiService().apply {
            searchThrowable = IllegalStateException("network")
        }
        val repository = RecipeRepository(api, FakeRecipesDao())
        val viewModel = SearchViewModel(repository)
        val states = mutableListOf<MealFeedUiState>()
        val observer = Observer<MealFeedUiState> { states.add(it) }

        viewModel.uiState.observeForever(observer)
        viewModel.onQueryChanged("beef")
        advanceTimeBy(SEARCH_DEBOUNCE_MS)
        advanceUntilIdle()

        assertTrue(states.last() is MealFeedUiState.Error)
        viewModel.uiState.removeObserver(observer)
    }

    private fun createViewModel(): SearchViewModel {
        return SearchViewModel(RecipeRepository(FakeRecipeApiService(), FakeRecipesDao()))
    }
}
