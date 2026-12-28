package com.bqsqwad.howdoilook.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.bqsqwad.howdoilook.AppViewModel
import com.bqsqwad.howdoilook.ads.Ads
import com.bqsqwad.howdoilook.ui.activity
import com.bqsqwad.howdoilook.ui.components.*
import com.bqsqwad.howdoilook.ui.theme.C
import kotlinx.coroutines.async
import kotlinx.coroutines.delay

private val steps = listOf("Reading light & clarity", "Finding your best angle", "Matching your colours", "Sensing your confidence", "Writing your glow-up tips")

@Composable
fun AnalyzingScreen(vm: AppViewModel, nav: NavHostController) {
    val state by vm.analysis.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    var step by remember { mutableIntStateOf(0) }
    val running = state as? AppViewModel.Analysis.Running
    LaunchedEffect(running) {
        val r = running ?: return@LaunchedEffect
        val job = async { vm.runAnalysis(r.uri, r.mode) }
        for (i in steps.indices) { step = i; delay(800) }
        job.await()
    }
    LaunchedEffect(state) {
        when (val s = state) {
            is AppViewModel.Analysis.Done -> {
                step = steps.size
                val go = { nav.navigate("result/${s.id}") { popUpTo("analyzing") { inclusive = true } } }
                ctx.activity()?.let { Ads.afterRating(it) { go() } } ?: go()
            }
            AppViewModel.Analysis.Idle -> nav.popBackStack()
            else -> Unit
        }
    }
    val t = rememberInfiniteTransition(label = "an")
    val scan by t.animateFloat(0f, 1f, infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Reverse), label = "scan")
    val glow by t.animateFloat(0.3f, 0.8f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "glow")
    Aurora {
        Column(Modifier.fillMaxSize().systemBarsPadding().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(20.dp))
            Box(
                Modifier.fillMaxWidth(0.78f).aspectRatio(0.8f).clip(RoundedCornerShape(36.dp))
                    .border(2.dp, Brush.linearGradient(listOf(C.Sky.copy(alpha = glow), C.Gold.copy(alpha = glow))), RoundedCornerShape(36.dp))
                    .drawWithContent {
                        drawContent()
                        val y = size.height * scan
                        drawRect(Brush.verticalGradient(listOf(Color.Transparent, C.Sky.copy(alpha = 0.55f), Color.Transparent), y - 60f, y + 60f), Offset(0f, y - 60f), Size(size.width, 120f))
                        drawLine(Color.White, Offset(0f, y), Offset(size.width, y), 3f)
                        val grid = 6
                        for (i in 1 until grid) {
                            drawLine(Color.White.copy(alpha = 0.06f), Offset(size.width * i / grid, 0f), Offset(size.width * i / grid, size.height))
                            drawLine(Color.White.copy(alpha = 0.06f), Offset(0f, size.height * i / grid), Offset(size.width, size.height * i / grid))
                        }
                    },
            ) {
                val uri = running?.uri
                if (uri != null) AsyncImage(uri, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                else DemoPortrait("analyzing", Modifier.fillMaxSize())
            }
            Spacer(Modifier.height(28.dp))
            val failed = state as? AppViewModel.Analysis.Failed
            if (failed != null) {
                Text("Hmm, that one didn't work", style = MaterialTheme.typography.headlineMedium, color = C.Text)
                Spacer(Modifier.height(8.dp))
                Text(failed.message, style = MaterialTheme.typography.bodyMedium, color = C.Muted, textAlign = TextAlign.Center)
                Spacer(Modifier.height(20.dp))
                BigButton("Try another photo", Modifier.fillMaxWidth()) { vm.resetAnalysis() }
            } else {
                AnimatedContent(step.coerceAtMost(steps.size - 1), transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "st") {
                    Text(steps[it] + "…", style = MaterialTheme.typography.headlineSmall, color = C.Text)
                }
                Spacer(Modifier.height(18.dp))
                Glass(Modifier.fillMaxWidth(), padding = 16.dp) {
                    steps.forEachIndexed { i, s ->
                        Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            when {
                                i < step -> Icon(Icons.Rounded.CheckCircle, null, tint = C.Mint, modifier = Modifier.size(20.dp))
                                i == step -> CircularProgressIndicator(Modifier.size(18.dp), color = C.Sky, strokeWidth = 2.dp)
                                else -> Icon(Icons.Rounded.RadioButtonUnchecked, null, tint = C.Faint, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(s, style = MaterialTheme.typography.bodyMedium, color = if (i <= step) C.Text else C.Faint)
                        }
                    }
                }
            }
        }
    }
}
