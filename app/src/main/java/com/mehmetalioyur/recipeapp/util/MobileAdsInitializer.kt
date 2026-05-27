package com.mehmetalioyur.recipeapp.util

import android.content.Context
import com.google.android.gms.ads.MobileAds
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MobileAdsInitializer @Inject constructor(
    @ApplicationContext private val context: Context
) {

    fun initialize() {
        MobileAds.initialize(context)
    }
}
