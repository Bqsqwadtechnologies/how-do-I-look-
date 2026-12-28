package com.bqsqwad.howdoilook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.bqsqwad.howdoilook.ads.Ads
import com.bqsqwad.howdoilook.ui.AppNav
import com.bqsqwad.howdoilook.ui.theme.HdilTheme

class MainActivity : ComponentActivity() {
    private val vm: AppViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        splash.setKeepOnScreenCondition { vm.prefs.value == null }
        enableEdgeToEdge()
        Ads.start(this)
        setContent { HdilTheme { AppNav(vm) } }
    }
}
