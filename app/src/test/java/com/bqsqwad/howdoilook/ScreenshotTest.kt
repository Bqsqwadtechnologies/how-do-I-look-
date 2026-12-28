package com.bqsqwad.howdoilook

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import com.bqsqwad.howdoilook.ads.Ads
import com.bqsqwad.howdoilook.analysis.LookAnalyzer
import com.bqsqwad.howdoilook.data.Mode
import com.bqsqwad.howdoilook.ui.components.Aurora
import com.bqsqwad.howdoilook.ui.screens.*
import com.bqsqwad.howdoilook.ui.theme.HdilTheme
import com.github.takahirom.roborazzi.captureRoboImage
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Renders key screens to PNGs (./gradlew recordRoborazziGoogleDebug → app/screenshots). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
class ScreenshotTest {
    @get:Rule val rule = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<android.app.Application>()
    private val vm by lazy { Ads.adFree = true; AppViewModel(app) }

    private fun shot(name: String, ms: Long = 2600, content: @Composable () -> Unit) {
        rule.mainClock.autoAdvance = false
        rule.setContent { HdilTheme { content() } }
        rule.mainClock.advanceTimeBy(ms)
        rule.onRoot().captureRoboImage("screenshots/$name.png")
    }

    private fun seed(deep: Boolean = true): String = runBlocking {
        vm.repo.clearAll()
        vm.repo.setOnboarded("Isaac")
        val a = LookAnalyzer(app)
        val now = System.currentTimeMillis()
        val modes = listOf(Mode.CASUAL, Mode.FORMAL, Mode.TRADITIONAL, Mode.SELFIE, Mode.PARTY)
        modes.forEachIndexed { i, m ->
            val metrics = LookAnalyzer.Metrics(0.5f + i * 0.02f, 0.2f, 0.01f, 900f + i * 200, 0.38f, 0.8f,
                listOf(0xFF1E5BFF.toInt(), 0xFFF2D7B6.toInt(), 0xFF1A1020.toInt(), 0xFFFFC94D.toInt()), 1, 0.15f, 0.05f, 6f, 0.6f + i * 0.08f, 0.9f,
                listOf("Smile", "Jacket", "Fashion", "Jewelry"))
            vm.repo.addLook(a.build("demo:$i", "demo:$i", m, metrics, now - (4 - i) * 86_400_000L).copy(deep = deep, favorite = i == 3))
        }
        vm.setStyleType("heritage"); vm.setUndertone("warm")
        Thread.sleep(300)
        "demo:4"
    }

    @Test fun a_onboarding() = shot("01_onboarding") { OnboardingScreen({}, {}) }
    @Test fun b_home() { seed(); shot("02_home") { Aurora { HomeTab(vm, rememberNavController()) {} } } }
    @Test fun c_capture() { seed(); shot("03_capture") { CaptureScreen(vm, Mode.OUTFIT, rememberNavController()) } }
    @Test fun d_result() { val id = seed(); shot("04_result", 3500) { ResultScreen(vm, id, rememberNavController()) } }
    @Test fun e_locked() { val id = seed(false); shot("05_deep_locked", 3500) { ResultScreen(vm, id, rememberNavController()) } }
    @Test fun f_studio() { seed(); shot("06_studio") { Aurora { StudioTab(vm, rememberNavController()) } } }
    @Test fun g_lookbook() { seed(); shot("07_lookbook") { Aurora { LookbookTab(vm, rememberNavController()) } } }
    @Test fun h_profile() { seed(); shot("08_profile") { Aurora { ProfileTab(vm, rememberNavController()) } } }
    @Test fun i_store() { seed(); shot("09_premium") { StoreScreen(vm, rememberNavController()) } }
    @Test fun j_compare() { seed(); shot("10_compare_looks") { CompareScreen(vm, rememberNavController()) } }
    @Test fun k_quiz() { seed(); shot("11_style_quiz") { QuizScreen(vm, "style", rememberNavController()) } }
}
