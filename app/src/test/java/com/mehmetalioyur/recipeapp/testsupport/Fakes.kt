package com.mehmetalioyur.recipeapp.testsupport

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.mehmetalioyur.recipeapp.data.local.RecipesDao
import com.mehmetalioyur.recipeapp.data.remote.RecipeApiService
import com.mehmetalioyur.recipeapp.model.categories.Categories
import com.mehmetalioyur.recipeapp.model.meal.Meal
import com.mehmetalioyur.recipeapp.model.meal.MealModel
import retrofit2.Response

class FakeRecipeApiService : RecipeApiService {
    var searchResponse: Response<MealModel> = Response.success(MealModel(emptyList()))
    var categoryResponse: Response<MealModel> = Response.success(MealModel(emptyList()))
    var countryResponse: Response<MealModel> = Response.success(MealModel(emptyList()))
    var lookupResponse: Response<MealModel> = Response.success(MealModel(emptyList()))
    var searchThrowable: Throwable? = null
    var categoryThrowable: Throwable? = null
    var countryThrowable: Throwable? = null
    var searchCalls = 0
    var categoryCalls = 0
    var countryCalls = 0

    override suspend fun searchMealWithName(searchWithName: String): Response<MealModel> {
        searchCalls++
        searchThrowable?.let { throw it }
        return searchResponse
    }

    override suspend fun searchMealWithFirstLetter(searchWithFirstLetter: String): Response<MealModel> {
        return Response.success(MealModel(emptyList()))
    }

    override suspend fun lookUpWithId(searchMealId: Int): Response<MealModel> {
        return lookupResponse
    }

    override suspend fun randomMeal(): Response<MealModel> {
        return lookupResponse
    }

    override suspend fun categories(): Response<Categories> {
        return Response.success(Categories(emptyList()))
    }

    override suspend fun listByType(): Response<MealModel> {
        return Response.success(MealModel(emptyList()))
    }

    override suspend fun listByCountry(): Response<MealModel> {
        return Response.success(MealModel(emptyList()))
    }

    override suspend fun allMealList(): Response<MealModel> {
        return Response.success(MealModel(emptyList()))
    }

    override suspend fun filterByItemName(itemName: String): Response<MealModel> {
        return Response.success(MealModel(emptyList()))
    }

    override suspend fun filterByCategory(categoryName: String): Response<MealModel> {
        categoryCalls++
        categoryThrowable?.let { throw it }
        return categoryResponse
    }

    override suspend fun filterByNation(nationName: String): Response<MealModel> {
        countryCalls++
        countryThrowable?.let { throw it }
        return countryResponse
    }
}

class FakeRecipesDao : RecipesDao {
    private val recipesLiveData = MutableLiveData<List<Meal>>(emptyList())

    override suspend fun insertRecipe(meal: Meal) = Unit

    override suspend fun deleteRecipe(meal: Meal) = Unit

    override fun observeRecipes(): LiveData<List<Meal>> = recipesLiveData

    override suspend fun isRowExist(idMeal: Int?): Boolean = false
}

fun sampleMeal(
    id: Int = 1,
    name: String = "Beef Bowl"
): Meal {
    return Meal(
        roomId = 0,
        strIngredient1 = "Beef",
        strIngredient2 = null,
        strIngredient3 = null,
        strIngredient4 = null,
        strIngredient5 = null,
        strIngredient6 = null,
        strIngredient7 = null,
        strIngredient8 = null,
        strIngredient9 = null,
        strIngredient10 = null,
        strIngredient11 = null,
        strIngredient12 = null,
        strIngredient13 = null,
        strIngredient14 = null,
        strIngredient15 = null,
        strIngredient16 = null,
        strIngredient17 = null,
        strIngredient18 = null,
        strIngredient19 = null,
        strIngredient20 = null,
        strMeasure1 = "1 cup",
        strMeasure2 = null,
        strMeasure3 = null,
        strMeasure4 = null,
        strMeasure5 = null,
        strMeasure6 = null,
        strMeasure7 = null,
        strMeasure8 = null,
        strMeasure9 = null,
        strMeasure10 = null,
        strMeasure11 = null,
        strMeasure12 = null,
        strMeasure13 = null,
        strMeasure14 = null,
        strMeasure15 = null,
        strMeasure16 = null,
        strMeasure17 = null,
        strMeasure18 = null,
        strMeasure19 = null,
        strMeasure20 = null,
        idMeal = id,
        strArea = "Global",
        strCategory = "Main",
        strCreativeCommonsConfirmed = null,
        strDrinkAlternate = null,
        strImageSource = null,
        strInstructions = "Cook and serve",
        strMeal = name,
        strMealThumb = "https://example.com/meal.jpg",
        strSource = null,
        strTags = null,
        strYoutube = null
    )
}
