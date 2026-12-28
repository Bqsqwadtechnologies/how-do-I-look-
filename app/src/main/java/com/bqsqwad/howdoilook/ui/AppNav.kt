package com.bqsqwad.howdoilook.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.bqsqwad.howdoilook.AppViewModel
import com.bqsqwad.howdoilook.data.Mode
import com.bqsqwad.howdoilook.ui.screens.*

fun Context.activity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.activity()
    else -> null
}

@Composable
fun AppNav(vm: AppViewModel) {
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val p = prefs ?: return
    val nav = rememberNavController()
    val ctx = LocalContext.current
    LaunchedEffect(Unit) { vm.toast.collect { Toast.makeText(ctx, it, Toast.LENGTH_SHORT).show() } }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    NavHost(
        nav, startDestination = if (p.onboarded) "main" else "onboarding",
        enterTransition = { fadeIn(tween(280)) + slideInHorizontally(tween(320)) { it / 8 } },
        exitTransition = { fadeOut(tween(200)) },
        popEnterTransition = { fadeIn(tween(280)) },
        popExitTransition = { fadeOut(tween(200)) + slideOutHorizontally(tween(300)) { it / 8 } },
    ) {
        composable("onboarding") {
            OnboardingScreen(onDone = { name ->
                vm.finishOnboarding(name); vm.setReminders(true)
                nav.navigate("main") { popUpTo("onboarding") { inclusive = true } }
            }, onLegal = { nav.navigate("legal/$it") })
        }
        composable("main") { MainShell(vm, nav, tab) { tab = it } }
        composable("capture/{mode}") { CaptureScreen(vm, Mode.of(it.arguments?.getString("mode").orEmpty()), nav) }
        composable("analyzing") { AnalyzingScreen(vm, nav) }
        composable("result/{id}") { ResultScreen(vm, it.arguments?.getString("id").orEmpty(), nav) }
        composable("compare") { CompareScreen(vm, nav) }
        composable("quiz/{kind}") { QuizScreen(vm, it.arguments?.getString("kind").orEmpty(), nav) }
        composable("guide/{i}") { GuideScreen(it.arguments?.getString("i")?.toIntOrNull() ?: 0, nav) }
        composable("store") { StoreScreen(vm, nav) }
        composable("legal/{kind}") { LegalScreen(it.arguments?.getString("kind").orEmpty()) { nav.popBackStack() } }
    }
}

fun NavHostController.rate(mode: Mode = Mode.SELFIE) = navigate("capture/${mode.name}")
