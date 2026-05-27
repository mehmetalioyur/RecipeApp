package com.mehmetalioyur.recipeapp.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.setupWithNavController
import com.mehmetalioyur.recipeapp.R
import com.mehmetalioyur.recipeapp.databinding.ActivityBaseBinding
import com.mehmetalioyur.recipeapp.ui.common.AdMobBannerController
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class BaseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBaseBinding
    private val bannerController = AdMobBannerController()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        window.statusBarColor = ContextCompat.getColor(this, R.color.white)

        binding = ActivityBaseBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)

        binding.bottomNavigationView.background = null

        val navHostFragment =
            supportFragmentManager.findFragmentById(binding.fragmentContainerView.id) as NavHostFragment
        val navController = navHostFragment.findNavController()
        binding.bottomNavigationView.setupWithNavController(navController)
        navController.addOnDestinationChangedListener { _, destination, _ ->
            val adUnitId = when (destination.id) {
                R.id.overviewFragment -> getString(R.string.admob_banner_overview_unit_id)
                R.id.searchFragment -> getString(R.string.admob_banner_search_unit_id)
                R.id.mealListFragment -> getString(R.string.admob_banner_meal_list_unit_id)
                R.id.savedFragment -> getString(R.string.admob_banner_saved_unit_id)
                R.id.detailsViewPagerFragment -> getString(R.string.admob_banner_detail_unit_id)
                else -> null
            }

            if (adUnitId == null) {
                binding.stickyAdContainer.isVisible = false
                bannerController.destroy()
            } else {
                bannerController.load(binding.stickyAdContainer, adUnitId)
            }
        }
    }

    override fun onDestroy() {
        bannerController.destroy()
        super.onDestroy()
    }
}
