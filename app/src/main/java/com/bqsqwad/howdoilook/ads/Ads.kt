package com.bqsqwad.howdoilook.ads

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.viewinterop.AndroidView
import com.bqsqwad.howdoilook.BuildConfig
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.bqsqwad.howdoilook.ui.theme.C
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView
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
 *  - banner on Home and Lookbook, one native ad on Home; never on camera, analysis or results;
 *  - before a rating, free users choose: watch a rewarded video, or buy a pack / Premium;
 *    the interstitial is only a fallback when no rewarded video is available;
 *  - Deep Reports are paid only (credit, single purchase or Premium).
 * Nothing shows for Premium, Remove Ads, or anyone with an active report pack.
 */
object Ads {
    private var started = false
    private var interstitial: InterstitialAd? = null
    private var rewarded: RewardedAd? = null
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

    /**
     * The user chose "watch a video" before a rating. Plays a rewarded video; [start] runs once it
     * is earned. With no video in stock it falls back to an interstitial, and with no ad at all the
     * rating simply starts, so nobody is ever stuck because of ad inventory.
     */
    fun watchToStart(activity: Activity, start: () -> Unit, skipped: () -> Unit) {
        if (adFree) { start(); return }
        if (rewarded != null) { showRewarded(activity, onReward = start, onUnavailable = start, onSkipped = skipped); return }
        val ad = interstitial ?: run { loadRewarded(activity); start(); return }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() { interstitial = null; loadInterstitial(activity); start() }
            override fun onAdFailedToShowFullScreenContent(e: com.google.android.gms.ads.AdError) { interstitial = null; start() }
        }
        ad.show(activity)
    }

    /** Shows a rewarded ad; [onReward] runs only when the user earned the reward. */
    fun showRewarded(activity: Activity, onReward: () -> Unit, onUnavailable: () -> Unit, onSkipped: () -> Unit = {}) {
        val ad = rewarded ?: run { onUnavailable(); loadRewarded(activity); return }
        var earned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewarded = null; _rewardReady.value = false; loadRewarded(activity)
                if (earned) onReward() else onSkipped()
            }
            override fun onAdFailedToShowFullScreenContent(e: com.google.android.gms.ads.AdError) {
                rewarded = null; _rewardReady.value = false; loadRewarded(activity); onUnavailable()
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

/**
 * One native ad, styled like the app's own glass cards and clearly marked "Ad".
 * Shows nothing until an ad has loaded, and nothing at all for ad-free users.
 */
@Composable
fun NativeAdCard(modifier: Modifier = Modifier) {
    if (LocalInspectionMode.current || Ads.adFree) return
    val ctx = LocalContext.current
    var ad by remember { mutableStateOf<NativeAd?>(null) }
    DisposableEffect(Unit) {
        var alive = true
        AdLoader.Builder(ctx, BuildConfig.ADMOB_NATIVE)
            .forNativeAd { if (alive) ad = it else it.destroy() }
            .withNativeAdOptions(NativeAdOptions.Builder().setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT).build())
            .build()
            .loadAd(AdRequest.Builder().build())
        onDispose { alive = false; ad?.destroy() }
    }
    val loaded = ad ?: return
    AndroidView(modifier = modifier.fillMaxWidth(), factory = { NativeCard.build(it) }, update = { NativeCard.bind(it, loaded) })
}

private object NativeCard {
    private fun Int.dp(v: View) = (this * v.resources.displayMetrics.density).toInt()

    fun build(ctx: Context): NativeAdView {
        val root = NativeAdView(ctx)
        val col = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16.dp(root), 14.dp(root), 16.dp(root), 16.dp(root))
            background = GradientDrawable().apply {
                cornerRadius = 24.dp(root).toFloat()
                setColor(0x14FFFFFF)
                setStroke(1.dp(root), 0x33FFFFFF)
            }
        }
        val head = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val icon = ImageView(ctx).apply { layoutParams = LinearLayout.LayoutParams(44.dp(root), 44.dp(root)); clipToOutline = true
            background = GradientDrawable().apply { cornerRadius = 12.dp(root).toFloat(); setColor(0x22FFFFFF) } }
        val names = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = 12.dp(root) } }
        val badgeRow = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val badge = TextView(ctx).apply {
            text = "Ad"; textSize = 10f; setTypeface(typeface, Typeface.BOLD); setTextColor(0xFF3A2500.toInt())
            setPadding(6.dp(root), 1.dp(root), 6.dp(root), 1.dp(root))
            background = GradientDrawable().apply { cornerRadius = 6.dp(root).toFloat(); setColor(C.Gold.toArgb()) }
        }
        val advertiser = TextView(ctx).apply { textSize = 12f; setTextColor(0xB3FFFFFF.toInt()); setPadding(6.dp(root), 0, 0, 0); maxLines = 1 }
        badgeRow.addView(badge); badgeRow.addView(advertiser)
        val headline = TextView(ctx).apply { textSize = 16f; setTypeface(typeface, Typeface.BOLD); setTextColor(0xFFFFFFFF.toInt()); maxLines = 2 }
        names.addView(badgeRow); names.addView(headline)
        head.addView(icon); head.addView(names)
        val media = MediaView(ctx).apply { layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 170.dp(root)).apply { topMargin = 12.dp(root) } }
        val body = TextView(ctx).apply { textSize = 13f; setTextColor(0xCCFFFFFF.toInt()); maxLines = 3
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = 10.dp(root) } }
        val cta = Button(ctx).apply {
            isAllCaps = false; textSize = 15f; setTypeface(typeface, Typeface.BOLD); setTextColor(0xFF3A2500.toInt()); stateListAnimator = null
            background = GradientDrawable().apply { cornerRadius = 16.dp(root).toFloat(); setColor(C.Gold.toArgb()) }
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 48.dp(root)).apply { topMargin = 12.dp(root) }
        }
        col.addView(head); col.addView(media); col.addView(body); col.addView(cta)
        root.addView(col)
        root.iconView = icon; root.headlineView = headline; root.advertiserView = advertiser
        root.mediaView = media; root.bodyView = body; root.callToActionView = cta
        return root
    }

    fun bind(v: NativeAdView, ad: NativeAd) {
        (v.headlineView as TextView).text = ad.headline
        (v.bodyView as TextView).apply { text = ad.body; visibility = if (ad.body.isNullOrBlank()) View.GONE else View.VISIBLE }
        (v.advertiserView as TextView).text = ad.advertiser ?: ""
        (v.callToActionView as Button).apply { text = ad.callToAction ?: "Learn more"; visibility = if (ad.callToAction == null) View.GONE else View.VISIBLE }
        (v.iconView as ImageView).apply { setImageDrawable(ad.icon?.drawable); visibility = if (ad.icon == null) View.GONE else View.VISIBLE }
        v.mediaView?.mediaContent = ad.mediaContent
        v.setNativeAd(ad)
    }
}
