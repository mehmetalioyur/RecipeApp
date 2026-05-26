package com.mehmetalioyur.recipeapp.ui.details.ingredients

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.mehmetalioyur.recipeapp.R
import com.mehmetalioyur.recipeapp.databinding.FragmentIngredientsBinding
import com.mehmetalioyur.recipeapp.model.meal.Meal
import com.mehmetalioyur.recipeapp.util.Resource
import com.mehmetalioyur.recipeapp.util.ViewStatus
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class IngredientsFragment : Fragment(R.layout.fragment_ingredients) {

    private var _binding: FragmentIngredientsBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var ingredientsRecyclerAdapter: IngredientsRecyclerAdapter

    private val viewModel: IngredientsViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentIngredientsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        setupRv()
        subscribeToObservers()
    }

    private fun subscribeToObservers() {
        viewModel.mealDetails.observe(viewLifecycleOwner) {
            when (it) {
                is Resource.Success -> {
                    val meal = it.data?.meals?.firstOrNull()
                    ingredientsRecyclerAdapter.items = meal?.toIngredientItems().orEmpty()

                    with(binding) {
                        ViewStatus().apply {
                            showScreen(ingredientsRV)
                            hideErrorMessage(ingredientsErrorTV)
                            hideProgressBar(ingredientsProgressBar)
                        }
                    }
                }

                is Resource.Error -> {
                    with(binding) {
                        ViewStatus().apply {
                            hideScreen(ingredientsRV)
                            showErrorMessage(ingredientsErrorTV)
                            hideProgressBar(ingredientsProgressBar)
                        }
                    }
                }

                is Resource.Loading -> {
                    with(binding) {
                        ViewStatus().apply {
                            hideScreen(ingredientsRV)
                            hideErrorMessage(ingredientsErrorTV)
                            showProgressBar(ingredientsProgressBar)
                        }
                    }
                }
            }
        }
    }

    private fun setupRv() {
        with(binding.ingredientsRV) {
            adapter = ingredientsRecyclerAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun Meal.toIngredientItems(): List<IngredientListItem> {
        val ingredients = listOf(
            strIngredient1, strIngredient2, strIngredient3, strIngredient4, strIngredient5,
            strIngredient6, strIngredient7, strIngredient8, strIngredient9, strIngredient10,
            strIngredient11, strIngredient12, strIngredient13, strIngredient14, strIngredient15,
            strIngredient16, strIngredient17, strIngredient18, strIngredient19, strIngredient20
        )
        val measures = listOf(
            strMeasure1, strMeasure2, strMeasure3, strMeasure4, strMeasure5,
            strMeasure6, strMeasure7, strMeasure8, strMeasure9, strMeasure10,
            strMeasure11, strMeasure12, strMeasure13, strMeasure14, strMeasure15,
            strMeasure16, strMeasure17, strMeasure18, strMeasure19, strMeasure20
        )

        return ingredients.mapIndexedNotNull { index, ingredient ->
            val normalizedIngredient = ingredient?.trim().orEmpty()
            if (normalizedIngredient.isEmpty()) {
                null
            } else {
                IngredientListItem(
                    ingredient = normalizedIngredient,
                    measure = measures.getOrNull(index)?.trim().orEmpty()
                )
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(mealId: Int): IngredientsFragment {
            return IngredientsFragment().apply {
                arguments = bundleOf("mealId" to mealId)
            }
        }
    }
}
