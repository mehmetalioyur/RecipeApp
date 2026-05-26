package com.mehmetalioyur.recipeapp.ui.meallist

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import androidx.lifecycle.SavedStateHandle
import com.mehmetalioyur.recipeapp.model.meal.MealModel
import com.mehmetalioyur.recipeapp.repository.RecipeRepository
import com.mehmetalioyur.recipeapp.ui.common.MealFeedUiState
import com.mehmetalioyur.recipeapp.testsupport.FakeRecipeApiService
import com.mehmetalioyur.recipeapp.testsupport.FakeRecipesDao
import com.mehmetalioyur.recipeapp.testsupport.MainDispatcherRule
import com.mehmetalioyur.recipeapp.testsupport.sampleMeal
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class MealListViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun categoryLoad_successEmitsContent() = runTest {
        val api = FakeRecipeApiService().apply {
            categoryResponse = Response.success(MealModel(listOf(sampleMeal())))
        }
        val viewModel = MealListViewModel(
            repository = RecipeRepository(api, FakeRecipesDao()),
            savedStateHandle = SavedStateHandle(
                mapOf(
                    "categoryName" to "Beef",
                    "countryOrCategory" to 0
                )
            )
        )
        val states = mutableListOf<MealFeedUiState>()
        val observer = Observer<MealFeedUiState> { states.add(it) }

        viewModel.uiState.observeForever(observer)
        advanceUntilIdle()

        assertEquals(MealFeedUiState.Content(listOf(sampleMeal())), states.last())
        viewModel.uiState.removeObserver(observer)
    }

    @Test
    fun categoryLoad_emptyEmitsEmptyState() = runTest {
        val api = FakeRecipeApiService().apply {
            categoryResponse = Response.success(MealModel(emptyList()))
        }
        val viewModel = MealListViewModel(
            repository = RecipeRepository(api, FakeRecipesDao()),
            savedStateHandle = SavedStateHandle(
                mapOf(
                    "categoryName" to "Beef",
                    "countryOrCategory" to 0
                )
            )
        )
        val states = mutableListOf<MealFeedUiState>()
        val observer = Observer<MealFeedUiState> { states.add(it) }

        viewModel.uiState.observeForever(observer)
        advanceUntilIdle()

        assertTrue(states.last() is MealFeedUiState.Empty)
        viewModel.uiState.removeObserver(observer)
    }

    @Test
    fun categoryLoad_failureEmitsErrorState() = runTest {
        val api = FakeRecipeApiService().apply {
            categoryThrowable = IllegalStateException("network")
        }
        val viewModel = MealListViewModel(
            repository = RecipeRepository(api, FakeRecipesDao()),
            savedStateHandle = SavedStateHandle(
                mapOf(
                    "categoryName" to "Beef",
                    "countryOrCategory" to 0
                )
            )
        )
        val states = mutableListOf<MealFeedUiState>()
        val observer = Observer<MealFeedUiState> { states.add(it) }

        viewModel.uiState.observeForever(observer)
        advanceUntilIdle()

        assertTrue(states.last() is MealFeedUiState.Error)
        viewModel.uiState.removeObserver(observer)
    }
}
