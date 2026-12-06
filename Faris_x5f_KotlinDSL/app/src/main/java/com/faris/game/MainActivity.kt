package com.faris.game
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.JavascriptInterface
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
class MainActivity : AppCompatActivity() {
    private lateinit var web: WebView
    private var rewardedAd: RewardedAd? = null
    private var interstitialAd: InterstitialAd? = null
    private val REWARDED_ID = "ca-app-pub-8148106003154010/5328733625"
    private val INTERSTITIAL_ID = "ca-app-pub-8148106003154010/1933073238"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MobileAds.initialize(this) {}
        web = WebView(this)
        setContentView(web)
        web.settings.javaScriptEnabled = true
        web.settings.mediaPlaybackRequiresUserGesture = false
        web.settings.domStorageEnabled = true
        web.webChromeClient = WebChromeClient()
        web.addJavascriptInterface(object {
            @JavascriptInterface fun showRewardedAd() { runOnUiThread { showRewarded() } }
            @JavascriptInterface fun showInterstitialAd() { runOnUiThread { showInterstitial() } }
        }, "AndroidAds")
        web.loadUrl("file:///android_asset/index.html")
        loadRewarded(); loadInterstitial()
    }
    private fun loadRewarded() {
        RewardedAd.load(this, REWARDED_ID, AdRequest.Builder().build(), object : RewardedAdLoadCallback() {
            override fun onAdLoaded(ad: RewardedAd) { rewardedAd = ad }
            override fun onAdFailedToLoad(e: LoadAdError) { rewardedAd = null }
        })
    }
    private fun showRewarded() {
        val ad = rewardedAd
        if (ad != null) {
            ad.show(this) { web.evaluateJavascript("window.onRewardedAdCompleted&&window.onRewardedAdCompleted()", null); loadRewarded() }
        } else { loadRewarded(); web.evaluateJavascript("window.onRewardedAdFailed&&window.onRewardedAdFailed()", null) }
    }
    private fun loadInterstitial() {
        InterstitialAd.load(this, INTERSTITIAL_ID, AdRequest.Builder().build(), object : InterstitialAdLoadCallback() {
            override fun onAdLoaded(ad: InterstitialAd) { interstitialAd = ad }
            override fun onAdFailedToLoad(e: LoadAdError) { interstitialAd = null }
        })
    }
    private fun showInterstitial() {
        val ad = interstitialAd
        if (ad != null) { ad.show(this); loadInterstitial() } else { loadInterstitial() }
    }
}
