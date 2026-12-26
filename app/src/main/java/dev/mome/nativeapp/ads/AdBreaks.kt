package dev.mome.nativeapp.ads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.media3.common.Player
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.common.*
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAd
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdEventCallback
import dev.mome.nativeapp.BuildConfig
import kotlinx.coroutines.*

private const val TEST_APP_ID = "ca-app-pub-3940256099942544~3347511713"
private const val TEST_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
private var initialized = false

private tailrec fun Context.activity(): Activity? =
    this as? Activity ?: (this as? ContextWrapper)?.baseContext?.activity()

/** Initialised on first playback, never at app launch. Every failure returns to the video. */
private suspend fun showAd(activity: Activity) {
    try {
        val appId = if (BuildConfig.DEBUG) TEST_APP_ID else BuildConfig.ADMOB_APP_ID
        if (appId.isBlank()) return
        if (!initialized) {
            withContext(Dispatchers.IO) {
                MobileAds.initialize(activity.applicationContext, InitializationConfig.Builder(appId).build()) {}
            }
            initialized = true
        }
        val unit = if (BuildConfig.DEBUG) TEST_UNIT_ID else BuildConfig.LIVE_AD_UNIT_ID
        val loaded = CompletableDeferred<InterstitialAd?>()
        InterstitialAd.load(AdRequest.Builder(unit).build(), object : AdLoadCallback<InterstitialAd> {
            override fun onAdLoaded(ad: InterstitialAd) { loaded.complete(ad) }
            override fun onAdFailedToLoad(adError: LoadAdError) { loaded.complete(null) }
        })
        val ad = withTimeoutOrNull(LOAD_TIMEOUT_MS) { loaded.await() } ?: return
        val closed = CompletableDeferred<Unit>()
        ad.adEventCallback = object : InterstitialAdEventCallback {
            override fun onAdDismissedFullScreenContent() { closed.complete(Unit) }
            override fun onAdFailedToShowFullScreenContent(fullScreenContentError: FullScreenContentError) {
                closed.complete(Unit)
            }
        }
        ad.show(activity)
        closed.await()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        android.util.Log.w("DevXAds", "Ad skipped", e)
    }
}

private const val LOAD_TIMEOUT_MS = 4000L

@Composable
fun AdBreaks(player: Player?, mediaKey: String) {
    val activity = LocalContext.current.activity() ?: return
    var preRollDone by rememberSaveable(mediaKey) { mutableStateOf(false) }
    LaunchedEffect(player, mediaKey) {
        if (player == null) return@LaunchedEffect
        suspend fun breakNow() {
            player.pause()
            try { showAd(activity) } finally { player.play() }
        }
        if (!preRollDone) {
            breakNow()
            preRollDone = true
        }
        var scheduler: MidrollScheduler? = null
        while (isActive) {
            val duration = player.duration
            if (scheduler == null && duration > 0) {
                scheduler = MidrollScheduler(duration, BuildConfig.MIDROLL_MS).also { it.isDue(player.currentPosition) }
            }
            if (player.isPlaying && scheduler?.isDue(player.currentPosition) == true) breakNow()
            delay(1_000)
        }
    }
}
