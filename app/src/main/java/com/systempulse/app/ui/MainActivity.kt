package com.systempulse.app.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.core.content.ContextCompat
import com.systempulse.app.BuildConfig
import com.systempulse.app.ads.AdsConfig
import com.systempulse.app.ui.theme.SystemPulseTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Debug-only: `adb shell am start ... --ez hide_ads true` for clean store screenshots
        if (BuildConfig.DEBUG && intent.getBooleanExtra("hide_ads", false)) {
            AdsConfig.enabled = false
        }

        setContent {
            SystemPulseTheme {
                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions()
                ) { _ ->
                    // Permissions evaluated; location will gracefully activate if granted
                }

                LaunchedEffect(Unit) {
                    val permissions = listOf(
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    )

                    val notGranted = permissions.filter {
                        ContextCompat.checkSelfPermission(this@MainActivity, it) != PackageManager.PERMISSION_GRANTED
                    }

                    if (notGranted.isNotEmpty()) {
                        permissionLauncher.launch(notGranted.toTypedArray())
                    }
                }

                MainScreen(viewModel = viewModel)
            }
        }
    }
}
