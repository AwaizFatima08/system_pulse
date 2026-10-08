package com.systempulse.app

import android.app.Application
import android.util.Log
import com.google.android.gms.ads.MobileAds

class SystemPulseApp : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this

        // Initialize Google Mobile Ads SDK off the main thread (as Google recommends) so a slow
        // SDK init can never delay app startup or trigger a startup ANR.
        Thread {
            try {
                MobileAds.initialize(this) { status ->
                    Log.d("SystemPulseApp", "MobileAds initialized: $status")
                }
            } catch (e: Exception) {
                Log.w("SystemPulseApp", "MobileAds init failed: ${e.message}")
            }
        }.start()
    }

    companion object {
        lateinit var instance: SystemPulseApp
            private set
    }
}
