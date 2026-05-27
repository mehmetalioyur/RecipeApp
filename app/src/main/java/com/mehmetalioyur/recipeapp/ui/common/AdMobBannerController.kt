package com.mehmetalioyur.recipeapp.ui.common

import android.view.ViewGroup
import androidx.core.view.isVisible
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

class AdMobBannerController {

    private var adView: AdView? = null
    private var container: ViewGroup? = null
    private var currentAdUnitId: String? = null
    private var isLoading = false
    private var isLoaded = false

    fun load(container: ViewGroup, adUnitId: String) {
        if (currentAdUnitId == adUnitId && adView != null) {
            this.container = container
            show()
            return
        }

        if (currentAdUnitId != null && currentAdUnitId != adUnitId) {
            destroy()
        }

        if (isLoading) {
            return
        }

        this.container = container
        currentAdUnitId = adUnitId
        isLoading = true

        val context = container.context
        val adaptiveAdView = AdView(context).apply {
            this.adUnitId = adUnitId
            setAdSize(
                AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(
                    context,
                    resolveAdWidthDp(container)
                )
            )
            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    this@AdMobBannerController.isLoading = false
                    this@AdMobBannerController.isLoaded = true
                    container.isVisible = true
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    this@AdMobBannerController.isLoading = false
                    this@AdMobBannerController.isLoaded = false
                    container.isVisible = false
                    container.removeAllViews()
                    this@AdMobBannerController.adView?.destroy()
                    this@AdMobBannerController.adView = null
                    this@AdMobBannerController.currentAdUnitId = null
                }
            }
        }

        adView = adaptiveAdView
        container.removeAllViews()
        container.addView(adaptiveAdView)
        adaptiveAdView.loadAd(AdRequest.Builder().build())
    }

    fun show() {
        if (isLoaded) {
            container?.isVisible = true
        }
    }

    fun hide() {
        container?.isVisible = false
    }

    fun destroy() {
        val parentView = adView?.parent
        if (parentView is ViewGroup) {
            parentView.removeView(adView)
        }

        adView?.destroy()
        adView = null
        container = null
        currentAdUnitId = null
        isLoading = false
        isLoaded = false
    }

    private fun resolveAdWidthDp(container: ViewGroup): Int {
        val displayMetrics = container.resources.displayMetrics
        val adWidthPixels = container.width.takeIf { it > 0 } ?: displayMetrics.widthPixels
        return (adWidthPixels / displayMetrics.density).toInt()
    }
}
