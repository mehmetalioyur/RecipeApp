package com.mehmetalioyur.recipeapp.ui.saved

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mehmetalioyur.recipeapp.model.meal.Meal
import com.mehmetalioyur.recipeapp.repository.RecipeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SavedViewModel @Inject constructor(
    private val repository: RecipeRepository
) : ViewModel() {

    val savedMealList: LiveData<List<Meal>>
        get() = repository.getRecipes()

    fun deleteRecipe(meal: Meal) = viewModelScope.launch {
        repository.deleteRecipe(meal)
    }
}
