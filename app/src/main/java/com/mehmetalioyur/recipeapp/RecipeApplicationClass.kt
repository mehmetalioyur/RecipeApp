package com.mehmetalioyur.recipeapp

import android.app.Application
import com.mehmetalioyur.recipeapp.util.MobileAdsInitializer
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class RecipeApplicationClass : Application() {

    @Inject
    lateinit var mobileAdsInitializer: MobileAdsInitializer

    override fun onCreate() {
        super.onCreate()
        mobileAdsInitializer.initialize()
    }
}
