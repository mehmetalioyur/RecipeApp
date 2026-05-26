package com.mehmetalioyur.recipeapp.ui.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.mehmetalioyur.recipeapp.R
import com.mehmetalioyur.recipeapp.databinding.FragmentSearchBinding
import com.mehmetalioyur.recipeapp.ui.common.MealFeedUiState
import com.mehmetalioyur.recipeapp.ui.meallist.MealListRecyclerAdapter
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SearchFragment : Fragment(R.layout.fragment_search) {
    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SearchViewModel by viewModels()

    @Inject
    lateinit var mealListRecyclerAdapter: MealListRecyclerAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupSearchInput()
        setupRV()
        setupActions()
        subscribeToObservers()
    }

    private fun setupSearchInput() {
        binding.searchMealEditText.doAfterTextChanged { editable ->
            viewModel.onQueryChanged(editable?.toString().orEmpty())
        }
    }

    private fun setupActions() {
        binding.searchRetryButton.setOnClickListener {
            viewModel.retry()
        }
    }

    private fun setupRV() {
        binding.searchRecyclerView.apply {
            adapter = mealListRecyclerAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }

        mealListRecyclerAdapter.setOnItemClickListener { mealId ->
            val action = SearchFragmentDirections.actionSearchFragmentToDetailsViewPagerFragment(mealId)
            findNavController().navigate(action)
        }
    }

    private fun subscribeToObservers() {
        viewModel.uiState.observe(viewLifecycleOwner, ::render)
    }

    private fun render(state: MealFeedUiState) {
        when (state) {
            is MealFeedUiState.Idle -> renderIdleState()
            is MealFeedUiState.Loading -> renderLoadingState()
            is MealFeedUiState.Content -> renderContentState(state)
            is MealFeedUiState.Empty -> renderEmptyState()
            is MealFeedUiState.Error -> renderErrorState(state.message)
        }
    }

    private fun renderIdleState() {
        with(binding) {
            searchProgressBar.isVisible = false
            searchRecyclerView.isVisible = false
            searchResultCountText.isVisible = false
            searchStateContainer.isVisible = true
            searchStateAnimation.isVisible = true
            searchRetryButton.isVisible = false
            searchStateTitle.setText(R.string.search_idle_title)
            searchStateMessage.setText(R.string.search_idle_message)
        }
    }

    private fun renderLoadingState() {
        with(binding) {
            searchProgressBar.isVisible = true
            searchRecyclerView.isVisible = false
            searchResultCountText.isVisible = false
            searchStateContainer.isVisible = false
        }
    }

    private fun renderContentState(state: MealFeedUiState.Content) {
        with(binding) {
            mealListRecyclerAdapter.meals = state.meals
            searchResultCountText.text = getString(R.string.search_results_count, state.meals.size)
            searchRecyclerView.isVisible = true
            searchResultCountText.isVisible = true
            searchProgressBar.isVisible = false
            searchStateContainer.isVisible = false
        }
    }

    private fun renderEmptyState() {
        with(binding) {
            mealListRecyclerAdapter.meals = emptyList()
            searchProgressBar.isVisible = false
            searchRecyclerView.isVisible = false
            searchResultCountText.isVisible = false
            searchStateContainer.isVisible = true
            searchStateAnimation.isVisible = true
            searchRetryButton.isVisible = false
            searchStateTitle.setText(R.string.search_empty_title)
            searchStateMessage.setText(R.string.search_empty_message)
        }
    }

    private fun renderErrorState(message: String?) {
        with(binding) {
            mealListRecyclerAdapter.meals = emptyList()
            searchProgressBar.isVisible = false
            searchRecyclerView.isVisible = false
            searchResultCountText.isVisible = false
            searchStateContainer.isVisible = true
            searchStateAnimation.isVisible = false
            searchRetryButton.isVisible = true
            searchStateTitle.setText(R.string.search_error_title)
            searchStateMessage.text = message ?: getString(R.string.something_went_wrong)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
