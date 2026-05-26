package com.mehmetalioyur.recipeapp.ui.details.ingredients

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mehmetalioyur.recipeapp.model.meal.MealModel
import com.mehmetalioyur.recipeapp.repository.RecipeRepository
import com.mehmetalioyur.recipeapp.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class IngredientsViewModel @Inject constructor(
    private val repository: RecipeRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val mealId: Int = savedStateHandle["mealId"] ?: 57982

    private val _mealDetails = MutableLiveData<Resource<MealModel>>()
    val mealDetails: LiveData<Resource<MealModel>>
        get() = _mealDetails

    init {
        getMealModel()
    }

    private fun getMealModel() {
        _mealDetails.value = Resource.Loading()
        viewModelScope.launch {
            _mealDetails.value = repository.lookUpWithId(mealId)
        }
    }
}
