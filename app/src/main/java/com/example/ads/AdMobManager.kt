package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdsClick
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.AppSettings
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.DeepGlassFill
import com.example.ui.theme.MutedZinc
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.PlatinumStroke
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverText
import com.example.ui.theme.frostedGlassCard
import com.google.android.gms.ads.AdError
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
import java.util.concurrent.atomic.AtomicBoolean

object AdMobTestIds {
    const val APP_ID = "ca-app-pub-3940256099942544~3347511713"
    const val BANNER = "ca-app-pub-3940256099942544/9214589741"
    const val INTERSTITIAL = "ca-app-pub-3940256099942544/1033173712"
    const val REWARDED = "ca-app-pub-3940256099942544/5224354917"
}

/**
 * Policy-compliant Google AdMob controller driven by live Firestore AppSettings.
 * Clearly labels ad slots, enforces interstitial download cooldowns, and grants
 * 2K unlocks exclusively via Google Mobile Ads' OnUserEarnedRewardListener.
 */
object AdMobPlacementPolicy {
    fun shouldShowInterstitial(downloadsCompleted: Int, settings: AppSettings): Boolean {
        if (!settings.interstitialAdsEnabled) return false
        val interval = settings.interstitialIntervalDownloads.coerceAtLeast(1L).toInt()
        return downloadsCompleted > 0 && downloadsCompleted % interval == 0
    }

    fun isRewardedAvailable(settings: AppSettings): Boolean =
        settings.rewardedAdsEnabled && resolveRewardedUnitId(settings).isNotBlank()

    fun isBannerVisible(settings: AppSettings): Boolean =
        settings.bannerAdsEnabled && resolveBannerUnitId(settings).isNotBlank()

    fun resolveBannerUnitId(settings: AppSettings): String =
        settings.bannerAdUnitId.trim().ifBlank { AdMobTestIds.BANNER }

    fun resolveInterstitialUnitId(settings: AppSettings): String =
        settings.interstitialAdUnitId.trim().ifBlank { AdMobTestIds.INTERSTITIAL }

    fun resolveRewardedUnitId(settings: AppSettings): String =
        settings.rewardedAdUnitId.trim().ifBlank { AdMobTestIds.REWARDED }
}

object AdMobAdController {
    private const val TAG = "AdMobController"
    private val initialized = AtomicBoolean(false)

    private var cachedInterstitial: InterstitialAd? = null
    private var loadingInterstitial = false

    private var cachedRewarded: RewardedAd? = null
    private var loadingRewarded = false

    fun initialize(context: Context) {
        if (initialized.compareAndSet(false, true)) {
            try {
                MobileAds.initialize(context.applicationContext) { status ->
                    Log.d(TAG, "MobileAds initialized: ${status.adapterStatusMap.size} adapters")
                }
            } catch (e: Exception) {
                initialized.set(false)
                Log.w(TAG, "MobileAds initialization failed: ${e.message}")
            }
        }
    }

    fun preloadInterstitial(context: Context, adUnitId: String) {
        if (cachedInterstitial != null || loadingInterstitial || adUnitId.isBlank()) return
        initialize(context)
        loadingInterstitial = true
        val request = AdRequest.Builder().build()
        InterstitialAd.load(
            context.applicationContext,
            adUnitId,
            request,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    loadingInterstitial = false
                    cachedInterstitial = ad
                    Log.d(TAG, "Interstitial ad loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    loadingInterstitial = false
                    cachedInterstitial = null
                    Log.w(TAG, "Interstitial failed to load: ${error.message}")
                }
            },
        )
    }

    fun showInterstitialIfReady(
        activity: Activity,
        adUnitId: String,
        onFinished: () -> Unit,
    ) {
        val ad = cachedInterstitial
        if (ad == null) {
            preloadInterstitial(activity, adUnitId)
            onFinished()
            return
        }
        cachedInterstitial = null
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                preloadInterstitial(activity, adUnitId)
                onFinished()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                Log.w(TAG, "Interstitial failed to show: ${error.message}")
                preloadInterstitial(activity, adUnitId)
                onFinished()
            }
        }
        ad.show(activity)
    }

    fun preloadRewarded(context: Context, adUnitId: String) {
        if (cachedRewarded != null || loadingRewarded || adUnitId.isBlank()) return
        initialize(context)
        loadingRewarded = true
        val request = AdRequest.Builder().build()
        RewardedAd.load(
            context.applicationContext,
            adUnitId,
            request,
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    loadingRewarded = false
                    cachedRewarded = ad
                    Log.d(TAG, "Rewarded ad loaded")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    loadingRewarded = false
                    cachedRewarded = null
                    Log.w(TAG, "Rewarded failed to load: ${error.message}")
                }
            },
        )
    }

    /**
     * Shows a real Google AdMob Rewarded Ad. Invokes [onRewardEarned] strictly when
     * Google's OnUserEarnedRewardListener confirms completion.
     */
    fun loadAndShowRewarded(
        activity: Activity,
        adUnitId: String,
        onLoadingChange: (Boolean) -> Unit,
        onRewardEarned: () -> Unit,
        onDismissedWithoutReward: () -> Unit,
        onUnavailable: (String) -> Unit,
    ) {
        initialize(activity)
        val ready = cachedRewarded
        if (ready != null) {
            cachedRewarded = null
            presentRewarded(activity, ready, adUnitId, onRewardEarned, onDismissedWithoutReward, onUnavailable)
            return
        }

        onLoadingChange(true)
        val request = AdRequest.Builder().build()
        RewardedAd.load(
            activity.applicationContext,
            adUnitId,
            request,
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    onLoadingChange(false)
                    presentRewarded(activity, ad, adUnitId, onRewardEarned, onDismissedWithoutReward, onUnavailable)
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    onLoadingChange(false)
                    cachedRewarded = null
                    Log.w(TAG, "Rewarded load error: ${error.message}")
                    onUnavailable("Ad unavailable right now (${error.message}). Please try again or download Standard HD.")
                }
            },
        )
    }

    private fun presentRewarded(
        activity: Activity,
        ad: RewardedAd,
        adUnitId: String,
        onRewardEarned: () -> Unit,
        onDismissedWithoutReward: () -> Unit,
        onUnavailable: (String) -> Unit,
    ) {
        var rewardGranted = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                preloadRewarded(activity, adUnitId)
                if (rewardGranted) {
                    onRewardEarned()
                } else {
                    onDismissedWithoutReward()
                }
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                preloadRewarded(activity, adUnitId)
                onUnavailable("Unable to display ad (${error.message}). Please try again.")
            }
        }
        ad.show(activity) {
            rewardGranted = true
        }
    }
}

@Composable
fun AdBannerSlot(
    settings: AppSettings,
    placementLabel: String,
    modifier: Modifier = Modifier,
) {
    if (!AdMobPlacementPolicy.isBannerVisible(settings)) return

    val context = LocalContext.current
    val unitId = AdMobPlacementPolicy.resolveBannerUnitId(settings)
    var adLoaded by remember(unitId) { mutableStateOf(false) }
    var adFailed by remember(unitId) { mutableStateOf(false) }

    val adView = remember(context, unitId) {
        AdMobAdController.initialize(context)
        AdView(context).apply {
            setAdSize(AdSize.BANNER)
            adUnitId = unitId
            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    adLoaded = true
                    adFailed = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    adLoaded = false
                    adFailed = true
                    Log.w("AdBannerSlot", "Banner failed: ${error.message}")
                }
            }
            loadAd(AdRequest.Builder().build())
        }
    }

    DisposableEffect(adView) {
        onDispose { adView.destroy() }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .frostedGlassCard(cornerRadius = 16.dp, highlightColor = CyberViolet)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = NeonCyan.copy(alpha = 0.18f),
                    border = BorderStroke(0.5.dp, NeonCyan.copy(alpha = 0.5f)),
                ) {
                    Text(
                        text = "AD",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
                Text(
                    text = if (adLoaded) "Sponsored · $placementLabel" else if (adFailed) "AdMob Ready · $placementLabel" else "Loading Sponsored Ad...",
                    style = MaterialTheme.typography.labelSmall,
                    color = SilverText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.Outlined.VerifiedUser,
                contentDescription = "Google AdMob policy-compliant placement",
                tint = if (adLoaded) NeonEmerald else MutedZinc,
                modifier = Modifier.size(16.dp),
            )
        }

        if (!adFailed) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                AndroidView(
                    factory = { adView },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        } else {
            Text(
                text = "Connect internet or swap in live AdMob IDs in Admin Settings to display revenue ads.",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedZinc,
            )
        }
    }
}

@Composable
fun AdFormatStatusPill(
    label: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = if (enabled) DeepGlassFill else CarbonSurface,
        border = BorderStroke(0.75.dp, if (enabled) NeonCyan.copy(alpha = 0.55f) else PlatinumStroke),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.AdsClick,
                contentDescription = null,
                tint = if (enabled) NeonCyan else MutedZinc,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = if (enabled) "$label ON" else "$label OFF",
                style = MaterialTheme.typography.labelSmall,
                color = if (enabled) PureWhite else MutedZinc,
            )
        }
    }
}
