package com.bqsqwad.howdoilook.ads

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.viewinterop.AndroidView
import com.bqsqwad.howdoilook.BuildConfig
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * AdMob with Google's UMP consent form. Placement rules (policy-safe):
 *  - banner on Home, Lookbook and Progress only, never on camera, analysis or results;
 *  - an interstitial at most every 2nd rating and never more than once per 2 minutes;
 *  - rewarded ads are always optional (unlock a Deep Report or try a Pro mode).
 * Nothing shows for Premium or Remove-Ads owners.
 */
object Ads {
    private var started = false
    private var interstitial: InterstitialAd? = null
    private var rewarded: RewardedAd? = null
    private var lastShown = 0L
    private var ratingsSinceAd = 0
    private val _rewardReady = MutableStateFlow(false)
    val rewardReady: StateFlow<Boolean> = _rewardReady
    var adFree = false

    fun start(activity: Activity) {
        if (started) return
        val info = UserMessagingPlatform.getConsentInformation(activity)
        info.requestConsentInfoUpdate(activity, ConsentRequestParameters.Builder().build(), {
            UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { _ -> if (info.canRequestAds()) init(activity) }
        }, { _ -> init(activity) })
        if (info.canRequestAds()) init(activity)
    }

    /** Opens Google's privacy options form (shown in Profile when required). */
    fun privacyOptions(activity: Activity) = UserMessagingPlatform.showPrivacyOptionsForm(activity) {}
    fun privacyOptionsRequired(context: Context) = runCatching {
        UserMessagingPlatform.getConsentInformation(context).privacyOptionsRequirementStatus ==
            com.google.android.ump.ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
    }.getOrDefault(false)

    private fun init(activity: Activity) {
        if (started) return
        started = true
        MobileAds.initialize(activity) { loadInterstitial(activity); loadRewarded(activity) }
    }

    private fun loadInterstitial(ctx: Context) {
        InterstitialAd.load(ctx, BuildConfig.ADMOB_INTERSTITIAL, AdRequest.Builder().build(), object : InterstitialAdLoadCallback() {
            override fun onAdLoaded(ad: InterstitialAd) { interstitial = ad }
            override fun onAdFailedToLoad(e: LoadAdError) { interstitial = null }
        })
    }

    private fun loadRewarded(ctx: Context) {
        RewardedAd.load(ctx, BuildConfig.ADMOB_REWARDED, AdRequest.Builder().build(), object : RewardedAdLoadCallback() {
            override fun onAdLoaded(ad: RewardedAd) { rewarded = ad; _rewardReady.value = true }
            override fun onAdFailedToLoad(e: LoadAdError) { rewarded = null; _rewardReady.value = false }
        })
    }

    /** Call after a rating has been shown; may show an interstitial, then runs [after]. */
    fun afterRating(activity: Activity, after: () -> Unit) {
        ratingsSinceAd++
        val ad = interstitial
        val now = System.currentTimeMillis()
        if (adFree || ad == null || ratingsSinceAd < 2 || now - lastShown < 120_000) { after(); return }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() { interstitial = null; loadInterstitial(activity); after() }
            override fun onAdFailedToShowFullScreenContent(e: com.google.android.gms.ads.AdError) { interstitial = null; after() }
        }
        lastShown = now; ratingsSinceAd = 0
        ad.show(activity)
    }

    /** Shows a rewarded ad; [onReward] runs only when the user earned the reward. */
    fun showRewarded(activity: Activity, onReward: () -> Unit, onUnavailable: () -> Unit) {
        val ad = rewarded ?: run { onUnavailable(); loadRewarded(activity); return }
        var earned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewarded = null; _rewardReady.value = false; loadRewarded(activity)
                if (earned) onReward()
            }
        }
        ad.show(activity) { earned = true }
    }
}

@Composable
fun BannerAd(modifier: Modifier = Modifier) {
    if (LocalInspectionMode.current || Ads.adFree) return
    val width = LocalConfiguration.current.screenWidthDp
    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { ctx ->
            AdView(ctx).apply {
                setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(ctx, width))
                adUnitId = BuildConfig.ADMOB_BANNER
                adListener = object : AdListener() {}
                loadAd(AdRequest.Builder().build())
            }
        },
    )
}
