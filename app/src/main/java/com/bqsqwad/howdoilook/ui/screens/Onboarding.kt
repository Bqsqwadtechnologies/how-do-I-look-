package com.bqsqwad.howdoilook.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bqsqwad.howdoilook.R
import com.bqsqwad.howdoilook.ui.components.*
import com.bqsqwad.howdoilook.ui.theme.C

private data class Slide(val title: String, val body: String, val points: List<Pair<ImageVector, String>>)

private val slides = listOf(
    Slide("How do I look?", "Snap a selfie or outfit and get an instant, kind style rating — out of 10.",
        listOf(Icons.Rounded.CameraAlt to "14 modes: selfie, outfit, owambe & more", Icons.Rounded.AutoAwesome to "Six-area breakdown with real tips", Icons.Rounded.Favorite to "Always positive, never harsh")),
    Slide("Glow up every day", "Personal tips, colour palettes and a 7-day glow-up plan that makes every photo better.",
        listOf(Icons.Rounded.Palette to "Find the colours that love your skin", Icons.Rounded.Style to "Discover your style personality", Icons.Rounded.LocalFireDepartment to "Daily challenges & streaks")),
    Slide("Private by design", "Your photos are analysed on your phone and never uploaded. No account, no sign-up.",
        listOf(Icons.Rounded.Lock to "100% on-device analysis", Icons.Rounded.PersonOff to "No login needed", Icons.Rounded.DeleteSweep to "Delete everything any time")),
)

@Composable
fun OnboardingScreen(onDone: (String) -> Unit, onLegal: (String) -> Unit) {
    var page by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    var agreed by remember { mutableStateOf(false) }
    Aurora {
        Column(Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 24.dp)) {
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("BQ SQWAD TECHNOLOGIES", style = MaterialTheme.typography.labelSmall, color = C.Muted, modifier = Modifier.weight(1f))
                if (page < 3) Text("Skip", color = C.Sky, style = MaterialTheme.typography.labelLarge, modifier = Modifier.clickable { page = 3 }.padding(8.dp))
            }
            AnimatedContent(page, Modifier.weight(1f), transitionSpec = { fadeIn(tween(350)) togetherWith fadeOut(tween(200)) }, label = "ob") { pg ->
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(18.dp))
                    if (pg == 0) LogoHero() else if (pg < 3) IconHero(if (pg == 1) Icons.Rounded.AutoAwesome else Icons.Rounded.Shield, if (pg == 1) C.GoldBrush else C.MintBrush)
                    else LogoHero(small = true)
                    Spacer(Modifier.height(26.dp))
                    if (pg < 3) {
                        val s = slides[pg]
                        GradientText(s.title, Brush.linearGradient(listOf(Color.White, C.Ice)), MaterialTheme.typography.displaySmall, align = TextAlign.Center)
                        Spacer(Modifier.height(12.dp))
                        Text(s.body, style = MaterialTheme.typography.bodyLarge, color = C.Muted, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(26.dp))
                        s.points.forEach { (ic, t) ->
                            Glass(Modifier.fillMaxWidth().padding(vertical = 5.dp), radius = 18.dp, padding = 14.dp) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(C.Royal.copy(alpha = 0.3f)), contentAlignment = Alignment.Center) { Icon(ic, null, tint = C.Ice, modifier = Modifier.size(20.dp)) }
                                    Spacer(Modifier.width(14.dp))
                                    Text(t, style = MaterialTheme.typography.titleSmall, color = C.Text)
                                }
                            }
                        }
                    } else {
                        Text("Let's get you glowing", style = MaterialTheme.typography.headlineLarge, color = C.Text, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(8.dp))
                        Text("What should we call you? (optional)", style = MaterialTheme.typography.bodyMedium, color = C.Muted)
                        Spacer(Modifier.height(18.dp))
                        OutlinedTextField(
                            name, { name = it.take(24) }, singleLine = true, placeholder = { Text("Your first name") },
                            leadingIcon = { Icon(Icons.Rounded.Person, null) }, shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = C.Sky, unfocusedBorderColor = C.Stroke, focusedContainerColor = C.Surface, unfocusedContainerColor = C.Surface),
                        )
                        Spacer(Modifier.height(18.dp))
                        Glass(Modifier.fillMaxWidth(), radius = 18.dp, padding = 14.dp, onClick = { agreed = !agreed }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(agreed, { agreed = it }, colors = CheckboxDefaults.colors(checkedColor = C.Royal))
                                Text("I'm 13 or older and I agree to the Terms and Privacy Policy.", style = MaterialTheme.typography.bodyMedium, color = C.Text)
                            }
                        }
                        Row(Modifier.padding(top = 10.dp)) {
                            Text("Terms", color = C.Sky, style = MaterialTheme.typography.labelLarge, modifier = Modifier.clickable { onLegal("terms") }.padding(8.dp))
                            Text("Privacy Policy", color = C.Sky, style = MaterialTheme.typography.labelLarge, modifier = Modifier.clickable { onLegal("privacy") }.padding(8.dp))
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("Ratings are for fun and style inspiration only — never a measure of your worth. You are already enough. 💙", style = MaterialTheme.typography.bodySmall, color = C.Faint, textAlign = TextAlign.Center)
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalArrangement = Arrangement.Center) {
                repeat(4) { i ->
                    val w by animateDpAsState(if (i == page) 26.dp else 8.dp, label = "dot")
                    Box(Modifier.padding(3.dp).height(8.dp).width(w).clip(CircleShape).background(if (i == page) C.Sky else C.Stroke))
                }
            }
            BigButton(
                if (page < 3) "Continue" else "Start rating my looks",
                Modifier.fillMaxWidth().padding(bottom = 14.dp),
                icon = if (page < 3) Icons.AutoMirrored.Rounded.ArrowForward else Icons.Rounded.AutoAwesome,
                enabled = page < 3 || agreed,
            ) { if (page < 3) page++ else onDone(name) }
        }
    }
}

@Composable
private fun LogoHero(small: Boolean = false) {
    val t = rememberInfiniteTransition(label = "logo")
    val f by t.animateFloat(-6f, 6f, infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "f")
    val size = if (small) 150.dp else 250.dp
    Box(Modifier.offset(y = f.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.size(size + 30.dp).clip(RoundedCornerShape(60.dp)).background(Brush.radialGradient(listOf(C.Sky.copy(alpha = 0.45f), Color.Transparent))))
        Image(painterResource(R.drawable.brand_logo), "How Do I Look? logo", contentScale = ContentScale.Crop,
            modifier = Modifier.size(size).clip(RoundedCornerShape(size * 0.2f)).border(2.dp, Brush.linearGradient(listOf(C.Ice, C.Royal)), RoundedCornerShape(size * 0.2f)))
    }
}

@Composable
private fun IconHero(icon: ImageVector, brush: Brush) {
    val t = rememberInfiniteTransition(label = "ih")
    val r by t.animateFloat(0f, 360f, infiniteRepeatable(tween(16000, easing = LinearEasing)), label = "r")
    Box(Modifier.size(230.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.size(230.dp).rotate(r).border(2.dp, Brush.sweepGradient(listOf(C.Sky, Color.Transparent, C.Gold, Color.Transparent, C.Sky)), CircleShape))
        Box(Modifier.size(180.dp).clip(CircleShape).background(Brush.radialGradient(listOf(C.Royal.copy(alpha = 0.55f), C.Bg2))), contentAlignment = Alignment.Center) {
            Box(Modifier.size(96.dp).clip(RoundedCornerShape(30.dp)).background(brush), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = Color(0xFF071233), modifier = Modifier.size(52.dp))
            }
        }
        Image(painterResource(R.drawable.emblem), null, modifier = Modifier.size(64.dp).align(Alignment.TopEnd))
    }
}
