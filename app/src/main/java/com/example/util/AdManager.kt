package com.example.util

import android.app.Activity
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

object AdManager {
    // AdMob test unit ID for rewarded ads
    private const val ADMOB_REWARDED_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"
    
    // Switch variable
    private var useUnityAds = true

    fun showRewardedAd(activity: Activity, onRewarded: () -> Unit, onFailed: () -> Unit) {
        if (useUnityAds) {
            useUnityAds = false
            UnityAdsManager.showRewardedAd(activity, onComplete = onRewarded, onFailed = {
                // If unity fails, fallback to AdMob
                showAdMobRewardedAd(activity, onRewarded, onFailed)
            })
        } else {
            useUnityAds = true
            showAdMobRewardedAd(activity, onRewarded, onFailed = {
                // If admob fails, fallback to unity
                UnityAdsManager.showRewardedAd(activity, onComplete = onRewarded, onFailed = onFailed)
            })
        }
    }

    private fun showAdMobRewardedAd(activity: Activity, onRewarded: () -> Unit, onFailed: () -> Unit) {
        val adRequest = AdRequest.Builder().build()
        RewardedAd.load(activity, ADMOB_REWARDED_UNIT_ID, adRequest, object : RewardedAdLoadCallback() {
            override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                Log.e("AdManager", "AdMob Load failed: ${loadAdError.message}")
                onFailed()
            }

            override fun onAdLoaded(rewardedAd: RewardedAd) {
                var userEarnedReward = false
                rewardedAd.fullScreenContentCallback = object : FullScreenContentCallback() {
                    override fun onAdDismissedFullScreenContent() {
                        if (userEarnedReward) {
                            onRewarded()
                        } else {
                            onFailed()
                        }
                    }

                    override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                        Log.e("AdManager", "AdMob Show failed: ${adError.message}")
                        onFailed()
                    }
                }
                
                rewardedAd.show(activity) { rewardItem ->
                    userEarnedReward = true
                }
            }
        })
    }
}
