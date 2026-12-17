package com.hajr.quranacademy.ui.mushaf

import android.content.Context
import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

/**
 * AdMob identifiers.
 * App ID lives in AndroidManifest (tilde form), ad units live here (slash form).
 */
object AdIds {
    const val BANNER = "ca-app-pub-8701459895741919/7200068161"
    const val INTERSTITIAL = "ca-app-pub-8701459895741919/1950601753"
}

private var adsInitialised = false

/**
 * Fire OS and other devices without Google Play services cannot run the ads SDK.
 * Creating an AdView there throws and takes the whole screen down with it, which is
 * exactly what the store review saw as "app not working".
 */
fun adsSupported(context: Context): Boolean = runCatching {
    context.packageManager.getPackageInfo("com.google.android.gms", 0)
    true
}.getOrDefault(false)

/** One-time SDK start-up; safe to call from any screen. */
fun initAds(context: Context) {
    if (adsInitialised || !adsSupported(context)) return
    adsInitialised = true
    runCatching {
        MobileAds.initialize(context) { Log.i("Ads", "AdMob initialised") }
    }.onFailure { Log.w("Ads", "AdMob init failed", it) }
}

/** Adaptive banner that fills the reserved slot above the page. */
@Composable
fun BannerSlot(modifier: Modifier = Modifier, height: Int = 50) {
    val context = LocalContext.current
    if (!adsSupported(context)) {
        // Reserve the same space so the layout never shifts, but draw nothing.
        Box(modifier.fillMaxWidth().height(height.dp))
        return
    }
    val view = remember {
        runCatching {
            AdView(context).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = AdIds.BANNER
                loadAd(AdRequest.Builder().build())
            }
        }.getOrNull()
    } ?: run {
        Box(modifier.fillMaxWidth().height(height.dp))
        return
    }
    DisposableEffect(Unit) {
        onDispose { runCatching { view.destroy() } }
    }
    AndroidView(
        factory = { view },
        modifier = modifier.fillMaxWidth().height(height.dp),
        onRelease = { it.destroy() }
    )
}

/** Loads an interstitial in advance and shows it once, when the reader is closed. */
class InterstitialHolder(private val context: Context) {
    private var ad: InterstitialAd? = null
    private var loading = false
    private var attempts = 0
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())

    fun preload() {
        if (ad != null || loading || !adsSupported(context)) return
        loading = true
        attempts += 1
        InterstitialAd.load(
            context,
            AdIds.INTERSTITIAL,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(loaded: InterstitialAd) {
                    ad = loaded
                    loading = false
                    attempts = 0
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    loading = false
                    Log.w("Ads", "interstitial failed (attempt $attempts): ${error.message}")
                    // New ad units and offline moments fail often; keep retrying quietly
                    // so the next exit still has an ad ready.
                    if (attempts < 5) {
                        handler.postDelayed({ preload() }, 15_000L * attempts)
                    }
                }
            }
        )
    }

    /** Shows the ad if ready, otherwise calls [onDismissed] immediately. */
    fun showOrContinue(activity: android.app.Activity?, onDismissed: () -> Unit) {
        val ready = if (adsSupported(context)) ad else null
        if (ready == null || activity == null) {
            onDismissed()
            return
        }
        ad = null
        ready.fullScreenContentCallback = object : com.google.android.gms.ads.FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                preload()
                onDismissed()
            }

            override fun onAdFailedToShowFullScreenContent(error: com.google.android.gms.ads.AdError) {
                preload()
                onDismissed()
            }
        }
        ready.show(activity)
    }
}

@Composable
fun rememberInterstitial(): InterstitialHolder {
    val context = LocalContext.current
    val holder = remember { InterstitialHolder(context) }
    DisposableEffect(Unit) { holder.preload(); onDispose { } }
    return holder
}
