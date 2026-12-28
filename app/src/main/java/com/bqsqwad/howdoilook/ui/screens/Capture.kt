package com.bqsqwad.howdoilook.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.bqsqwad.howdoilook.AppViewModel
import com.bqsqwad.howdoilook.data.Mode
import com.bqsqwad.howdoilook.ui.activity
import com.bqsqwad.howdoilook.ui.components.*
import com.bqsqwad.howdoilook.ui.theme.C
import java.io.File

@Composable
fun CaptureScreen(vm: AppViewModel, initial: Mode, nav: NavHostController) {
    var mode by remember { mutableStateOf(initial) }
    val ctx = LocalContext.current
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val unlocked = prefs?.let { !mode.pro || it.premium || mode.name in it.proTrials } ?: false
    var camUri by remember { mutableStateOf<Uri?>(null) }
    fun go(uri: Uri) { vm.startAnalysis(uri, mode); nav.navigate("analyzing") { popUpTo("capture/{mode}") { inclusive = true } } }
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { it?.let(::go) }
    val shoot = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok -> if (ok) camUri?.let(::go) }
    fun camera() {
        val f = File(ctx.cacheDir, "camera").apply { mkdirs() }.let { File(it, "shot_${System.currentTimeMillis()}.jpg") }
        val u = FileProvider.getUriForFile(ctx, ctx.packageName + ".files", f)
        camUri = u
        runCatching { shoot.launch(u) }.onFailure { vm.say("No camera app found — choose from your gallery instead.") }
    }

    Aurora {
        Column(Modifier.fillMaxSize()) {
            TopBar("Rate my look", { nav.popBackStack() })
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(Mode.entries) { m ->
                        val sel = m == mode
                        Row(
                            Modifier.clip(RoundedCornerShape(50)).background(if (sel) Brush.linearGradient(listOf(m.accent, C.Royal)) else Brush.linearGradient(listOf(C.Surface, C.Surface)))
                                .border(1.dp, if (sel) Color.Transparent else C.Stroke, RoundedCornerShape(50)).clickable { mode = m }.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(m.icon, null, tint = if (sel) Color.White else m.accent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(m.title, style = MaterialTheme.typography.labelLarge, color = if (sel) Color.White else C.Text)
                            if (m.pro && !vm.canUsePro(m)) { Spacer(Modifier.width(5.dp)); Icon(Icons.Rounded.Lock, null, tint = C.Gold, modifier = Modifier.size(13.dp)) }
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
                Viewfinder(mode)
                Spacer(Modifier.height(20.dp))
                Text(mode.title, style = MaterialTheme.typography.headlineMedium, color = C.Text)
                Text(mode.blurb, style = MaterialTheme.typography.bodyMedium, color = C.Muted)
                Spacer(Modifier.height(14.dp))
                Glass(Modifier.fillMaxWidth(), padding = 16.dp) {
                    Text("FOR YOUR BEST SCORE", style = MaterialTheme.typography.labelSmall, color = C.Gold)
                    Spacer(Modifier.height(8.dp))
                    val tips = if (mode.person && mode in listOf(Mode.SELFIE, Mode.HAIR, Mode.MAKEUP, Mode.GROOMING, Mode.DATE_NIGHT))
                        listOf("Face a window for soft light", "Camera at eye level", "Relax and smile with your eyes")
                    else listOf("Step back — show your full look, shoes too", "Stand in good, even light", "Angle your body slightly")
                    tips.forEach {
                        Row(Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = C.Mint, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp))
                            Text(it, style = MaterialTheme.typography.bodyMedium, color = C.Text)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Lock, null, tint = C.Faint, modifier = Modifier.size(14.dp)); Spacer(Modifier.width(6.dp))
                    Text("Your photo is analysed on this phone and never uploaded.", style = MaterialTheme.typography.bodySmall, color = C.Faint)
                }
                Spacer(Modifier.height(20.dp))
            }
            Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(20.dp)) {
                if (unlocked) {
                    BigButton("Take a photo", Modifier.fillMaxWidth(), Icons.Rounded.CameraAlt) { camera() }
                    Spacer(Modifier.height(10.dp))
                    OutlineButton("Choose from gallery", Modifier.fillMaxWidth(), Icons.Rounded.PhotoLibrary) {
                        pick.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                } else {
                    Text("${mode.title} is a Pro mode", style = MaterialTheme.typography.titleMedium, color = C.Gold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(10.dp))
                    BigButton("Watch a short video to unlock", Modifier.fillMaxWidth(), Icons.Rounded.PlayCircle) {
                        ctx.activity()?.let { vm.unlockProWithAd(it, mode) { vm.say("${mode.title} unlocked! ✨") } }
                    }
                    Spacer(Modifier.height(10.dp))
                    BigButton("Unlock everything with Premium", Modifier.fillMaxWidth(), Icons.Rounded.WorkspacePremium, brush = C.GoldBrush, textColor = Color(0xFF3A2500)) { nav.navigate("store") }
                }
            }
        }
    }
}

@Composable
private fun Viewfinder(mode: Mode) {
    val t = rememberInfiniteTransition(label = "vf")
    val scan by t.animateFloat(0.1f, 0.9f, infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "scan")
    Box(
        Modifier.fillMaxWidth().aspectRatio(1.25f).clip(RoundedCornerShape(30.dp))
            .background(Brush.radialGradient(listOf(mode.accent.copy(alpha = 0.35f), C.Bg2)))
            .drawBehind {
                val w = size.width; val h = size.height; val l = 34.dp.toPx(); val sw = 4.dp.toPx(); val m = 22.dp.toPx()
                val c = Color.White.copy(alpha = 0.85f)
                listOf(Offset(m, m) to (1 to 1), Offset(w - m, m) to (-1 to 1), Offset(m, h - m) to (1 to -1), Offset(w - m, h - m) to (-1 to -1)).forEach { (o, d) ->
                    drawLine(c, o, Offset(o.x + l * d.first, o.y), sw, androidx.compose.ui.graphics.StrokeCap.Round)
                    drawLine(c, o, Offset(o.x, o.y + l * d.second), sw, androidx.compose.ui.graphics.StrokeCap.Round)
                }
                drawRoundRect(Color.White.copy(alpha = 0.25f), Offset(w * 0.3f, h * 0.14f), Size(w * 0.4f, h * 0.62f), CornerRadius(w * 0.2f),
                    style = Stroke(2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f))))
                drawRect(Brush.verticalGradient(listOf(Color.Transparent, mode.accent.copy(alpha = 0.5f), Color.Transparent), h * scan - 40f, h * scan + 40f), Offset(0f, h * scan - 40f), Size(w, 80f))
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(84.dp).clip(CircleShape).background(Color(0x33FFFFFF)).border(2.dp, Color(0x66FFFFFF), CircleShape), contentAlignment = Alignment.Center) {
            Icon(mode.icon, null, tint = Color.White, modifier = Modifier.size(40.dp))
        }
    }
}
