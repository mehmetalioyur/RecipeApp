package com.mehmetalioyur.recipeapp.ui.meallist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.mehmetalioyur.recipeapp.R
import com.mehmetalioyur.recipeapp.databinding.FragmentMealListBinding
import com.mehmetalioyur.recipeapp.ui.common.MealFeedUiState
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MealListFragment : Fragment(R.layout.fragment_meal_list) {

    private var _binding: FragmentMealListBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var mealListRecyclerAdapter: MealListRecyclerAdapter

    private val viewModel: MealListViewModel by viewModels()
    private val args: MealListFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMealListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        setupHeader()
        setupActions()
        setupRV()
        subscribeToObservers()
    }

    private fun setupHeader() {
        binding.tvMealList.text = args.categoryName
    }

    private fun setupActions() {
        binding.mealListRetryButton.setOnClickListener {
            viewModel.retry()
        }
    }

    private fun subscribeToObservers() {
        viewModel.uiState.observe(viewLifecycleOwner, ::render)
    }

    private fun render(state: MealFeedUiState) {
        when (state) {
            is MealFeedUiState.Idle -> renderEmptyState()
            is MealFeedUiState.Loading -> renderLoadingState()
            is MealFeedUiState.Content -> renderContentState(state)
            is MealFeedUiState.Empty -> renderEmptyState()
            is MealFeedUiState.Error -> renderErrorState(state.message)
        }
    }

    private fun renderLoadingState() {
        with(binding) {
            mealListProgressBar.isVisible = true
            mealListRv.isVisible = false
            mealListResultCountText.isVisible = false
            mealListStateContainer.isVisible = false
        }
    }

    private fun renderContentState(state: MealFeedUiState.Content) {
        with(binding) {
            mealListRecyclerAdapter.meals = state.meals
            mealListResultCountText.text = getString(R.string.meal_results_count, state.meals.size)
            mealListRv.isVisible = true
            mealListResultCountText.isVisible = true
            mealListProgressBar.isVisible = false
            mealListStateContainer.isVisible = false
        }
    }

    private fun renderEmptyState() {
        with(binding) {
            mealListRecyclerAdapter.meals = emptyList()
            mealListRv.isVisible = false
            mealListResultCountText.isVisible = false
            mealListProgressBar.isVisible = false
            mealListStateContainer.isVisible = true
            mealListStateAnimation.isVisible = true
            mealListRetryButton.isVisible = false
            mealListStateTitle.isVisible = true
            mealListStateMessage.isVisible = true
            mealListStateTitle.setText(R.string.meal_list_empty_title)
            mealListStateMessage.setText(R.string.meal_list_empty_message)
        }
    }

    private fun renderErrorState(message: String?) {
        with(binding) {
            mealListRecyclerAdapter.meals = emptyList()
            mealListRv.isVisible = false
            mealListResultCountText.isVisible = false
            mealListProgressBar.isVisible = false
            mealListStateContainer.isVisible = true
            mealListStateAnimation.isVisible = false
            mealListRetryButton.isVisible = true
            mealListStateTitle.isVisible = true
            mealListStateMessage.isVisible = true
            mealListStateTitle.setText(R.string.meal_list_error_title)
            mealListStateMessage.text = message ?: getString(R.string.something_went_wrong)
        }
    }

    private fun setupRV() {
        with(binding.mealListRv) {
            adapter = mealListRecyclerAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }

        mealListRecyclerAdapter.setOnItemClickListener { mealId ->
            val action = MealListFragmentDirections.actionMealListFragmentToDetailsViewPagerFragment(mealId)
            findNavController().navigate(action)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
