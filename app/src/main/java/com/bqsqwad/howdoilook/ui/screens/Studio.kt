package com.bqsqwad.howdoilook.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.bqsqwad.howdoilook.AppViewModel
import com.bqsqwad.howdoilook.data.Content
import com.bqsqwad.howdoilook.ui.components.*
import com.bqsqwad.howdoilook.ui.rate
import com.bqsqwad.howdoilook.ui.theme.C

@Composable
fun StudioTab(vm: AppViewModel, nav: NavHostController) {
    val p by vm.prefs.collectAsStateWithLifecycle()
    val prefs = p ?: return
    val style = Content.styleTypes.firstOrNull { it.id == prefs.styleType }
    val pal = Content.palettes[prefs.undertone]
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(12.dp))
        Text("Style Studio", style = MaterialTheme.typography.headlineLarge, color = C.Text)
        Text("Tools to discover, plan and perfect your look.", style = MaterialTheme.typography.bodyMedium, color = C.Muted)
        Spacer(Modifier.height(18.dp))
        Glass(Modifier.fillMaxWidth(), onClick = { nav.navigate("quiz/style") },
            fill = Brush.linearGradient(listOf((style?.color ?: C.Gold).copy(alpha = 0.3f), Color(0x0AFFFFFF))),
            border = Brush.linearGradient(listOf((style?.color ?: C.Gold).copy(alpha = 0.7f), Color(0x10FFFFFF)))) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(54.dp).clip(RoundedCornerShape(18.dp)).background(C.GoldBrush), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Style, null, tint = Color(0xFF3A2500), modifier = Modifier.size(30.dp)) }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("STYLE PERSONALITY", style = MaterialTheme.typography.labelSmall, color = C.Gold)
                    Text(style?.name ?: "Discover your style DNA", style = MaterialTheme.typography.titleLarge, color = C.Text)
                    Text(style?.tagline ?: "8 quick questions · 1 minute", style = MaterialTheme.typography.bodySmall, color = C.Muted)
                }
                Icon(Icons.Rounded.ChevronRight, null, tint = C.Muted)
            }
            if (style != null) {
                Spacer(Modifier.height(12.dp))
                Text("Your essentials: " + style.essentials.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = C.Text)
            }
        }
        Spacer(Modifier.height(12.dp))
        Glass(Modifier.fillMaxWidth(), onClick = { nav.navigate("quiz/undertone") }, fill = Brush.linearGradient(listOf(C.Rose.copy(alpha = 0.25f), Color(0x0AFFFFFF)))) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(54.dp).clip(RoundedCornerShape(18.dp)).background(C.RoseBrush), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Palette, null, tint = Color.White, modifier = Modifier.size(30.dp)) }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("COLOUR FINDER", style = MaterialTheme.typography.labelSmall, color = C.Rose)
                    Text(pal?.name ?: "Find colours that love you", style = MaterialTheme.typography.titleLarge, color = C.Text)
                    Text(pal?.metals?.let { "Best metals: $it" } ?: "Undertone test · 5 questions", style = MaterialTheme.typography.bodySmall, color = C.Muted)
                }
                Icon(Icons.Rounded.ChevronRight, null, tint = C.Muted)
            }
            if (pal != null) {
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { pal.best.take(8).forEach { Swatch(Color(it), 30.dp) } }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickTool("Compare", "Pick the winner", Icons.AutoMirrored.Rounded.CompareArrows, C.Sky, Modifier.weight(1f)) { nav.navigate("compare") }
            QuickTool("Rate now", "14 modes", Icons.Rounded.CameraAlt, C.Mint, Modifier.weight(1f)) { nav.rate() }
        }
        SectionTitle("Dress code guides")
        Content.guides.forEachIndexed { i, g ->
            Glass(Modifier.fillMaxWidth().padding(bottom = 10.dp), padding = 14.dp, onClick = { nav.navigate("guide/$i") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(12.dp).clip(CircleShape).background(g.color))
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(g.title, style = MaterialTheme.typography.titleMedium, color = C.Text)
                        Text(g.subtitle, style = MaterialTheme.typography.bodySmall, color = C.Muted)
                    }
                    Icon(Icons.Rounded.ChevronRight, null, tint = C.Muted)
                }
            }
        }
        SectionTitle("Confidence corner")
        Glass(Modifier.fillMaxWidth(), border = C.GoldBrush) {
            Text("“${Content.affirmationOfDay()}”", style = MaterialTheme.typography.headlineSmall, color = C.Text)
            Spacer(Modifier.height(8.dp))
            Text("Say it out loud three times before your next photo.", style = MaterialTheme.typography.bodySmall, color = C.Muted)
        }
        Spacer(Modifier.height(130.dp))
    }
}

@Composable
fun QuizScreen(vm: AppViewModel, kind: String, nav: NavHostController) {
    val questions = if (kind == "style") Content.styleQuiz else Content.undertoneQuiz
    var idx by remember { mutableIntStateOf(0) }
    val votes = remember { mutableStateListOf<String>() }
    var result by remember { mutableStateOf<String?>(null) }
    Aurora {
        Column(Modifier.fillMaxSize()) {
            TopBar(if (kind == "style") "Style personality" else "Colour finder", { nav.popBackStack() })
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
                val r = result
                if (r == null) {
                    LinearProgressIndicator({ (idx + 1f) / questions.size }, Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)), color = C.Sky, trackColor = C.Surface2)
                    Spacer(Modifier.height(10.dp))
                    Text("Question ${idx + 1} of ${questions.size}", style = MaterialTheme.typography.labelMedium, color = C.Muted)
                    Spacer(Modifier.height(22.dp))
                    AnimatedContent(idx, transitionSpec = { (fadeIn(tween(300)) + slideInHorizontally { it / 5 }) togetherWith fadeOut(tween(150)) }, label = "q") { i ->
                        val q = questions[i]
                        Column {
                            Text(q.q, style = MaterialTheme.typography.headlineMedium, color = C.Text)
                            Spacer(Modifier.height(20.dp))
                            q.options.forEachIndexed { oi, (label, v) ->
                                Glass(Modifier.fillMaxWidth().padding(bottom = 10.dp), padding = 18.dp, onClick = {
                                    votes += v
                                    if (idx < questions.size - 1) idx++ else {
                                        val win = votes.groupingBy { it }.eachCount().maxByOrNull { it.value }!!.key
                                        result = win
                                        if (kind == "style") vm.setStyleType(win) else vm.setUndertone(win)
                                    }
                                }) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(34.dp).clip(CircleShape).background(C.Royal.copy(alpha = 0.3f)), contentAlignment = Alignment.Center) {
                                            Text("ABCD"[oi].toString(), style = MaterialTheme.typography.labelLarge, color = C.Ice)
                                        }
                                        Spacer(Modifier.width(14.dp))
                                        Text(label, style = MaterialTheme.typography.titleMedium, color = C.Text)
                                    }
                                }
                            }
                        }
                    }
                } else if (kind == "style") {
                    val s = Content.styleTypes.first { it.id == r }
                    ResultHero(Icons.Rounded.Style, s.color, "YOUR STYLE PERSONALITY", s.name, s.tagline)
                    Glass(Modifier.fillMaxWidth()) { Text(s.about, style = MaterialTheme.typography.bodyLarge, color = C.Text) }
                    SectionTitle("Your wardrobe essentials")
                    Glass(Modifier.fillMaxWidth()) { s.essentials.forEach { BulletRow(Icons.Rounded.Checkroom, s.color, it) } }
                    Spacer(Modifier.height(20.dp))
                    BigButton("Rate an outfit in my style", Modifier.fillMaxWidth(), Icons.Rounded.CameraAlt) { nav.popBackStack(); nav.rate(com.bqsqwad.howdoilook.data.Mode.OUTFIT) }
                } else {
                    val pal = Content.palettes.getValue(r)
                    ResultHero(Icons.Rounded.Palette, Color(pal.best.first()), "YOUR UNDERTONE", pal.name, pal.about)
                    SectionTitle("Colours that love you")
                    Glass(Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { pal.best.take(4).forEach { Swatch(Color(it), 58.dp) } }
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { pal.best.drop(4).forEach { Swatch(Color(it), 58.dp) } }
                    }
                    SectionTitle("Go easy on")
                    Glass(Modifier.fillMaxWidth()) { Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) { pal.avoid.forEach { Swatch(Color(it), 44.dp) } } }
                    Spacer(Modifier.height(12.dp))
                    Glass(Modifier.fillMaxWidth()) { BulletRow(Icons.Rounded.Diamond, C.Gold, "Best jewellery metals: ${pal.metals}") }
                    Spacer(Modifier.height(20.dp))
                    BigButton("Try a colour & rate it", Modifier.fillMaxWidth(), Icons.Rounded.CameraAlt) { nav.popBackStack(); nav.rate(com.bqsqwad.howdoilook.data.Mode.OUTFIT) }
                }
                if (r != null) {
                    Spacer(Modifier.height(10.dp))
                    OutlineButton("Retake quiz", Modifier.fillMaxWidth(), Icons.Rounded.Refresh) { votes.clear(); idx = 0; result = null }
                }
                Spacer(Modifier.height(40.dp))
            }
        }
    }
}

@Composable
private fun ResultHero(icon: ImageVector, color: Color, label: String, title: String, sub: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(110.dp).clip(CircleShape).background(Brush.radialGradient(listOf(color.copy(alpha = 0.7f), C.Royal.copy(alpha = 0.2f)))).border(2.dp, color, CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(50.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = color)
        Text(title, style = MaterialTheme.typography.displaySmall, color = C.Text, textAlign = TextAlign.Center)
        Text(sub, style = MaterialTheme.typography.bodyMedium, color = C.Muted, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun GuideScreen(i: Int, nav: NavHostController) {
    val g = Content.guides.getOrElse(i) { Content.guides.first() }
    Aurora {
        Column(Modifier.fillMaxSize()) {
            TopBar("Dress code guide", { nav.popBackStack() })
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Brush.linearGradient(listOf(g.color.copy(alpha = 0.55f), C.Royal.copy(alpha = 0.4f), C.Bg2))).padding(24.dp)) {
                    Column {
                        Pill("GUIDE", Color.White)
                        Spacer(Modifier.height(12.dp))
                        Text(g.title, style = MaterialTheme.typography.displaySmall, color = Color.White)
                        Text(g.subtitle, style = MaterialTheme.typography.bodyLarge, color = C.Ice)
                    }
                }
                SectionTitle("Do ✓")
                Glass(Modifier.fillMaxWidth(), fill = Brush.linearGradient(listOf(C.Mint.copy(alpha = 0.14f), Color(0x08FFFFFF)))) { g.dos.forEach { BulletRow(Icons.Rounded.Check, C.Mint, it) } }
                SectionTitle("Skip ✕")
                Glass(Modifier.fillMaxWidth(), fill = Brush.linearGradient(listOf(C.Rose.copy(alpha = 0.12f), Color(0x08FFFFFF)))) { g.donts.forEach { BulletRow(Icons.Rounded.Close, C.Rose, it) } }
                Spacer(Modifier.height(20.dp))
                BigButton("Rate my look for this", Modifier.fillMaxWidth(), Icons.Rounded.CameraAlt) { nav.rate(guideMode(i)) }
                Spacer(Modifier.height(40.dp))
            }
        }
    }
}

private fun guideMode(i: Int) = when (i) {
    0 -> com.bqsqwad.howdoilook.data.Mode.INTERVIEW
    1 -> com.bqsqwad.howdoilook.data.Mode.TRADITIONAL
    2 -> com.bqsqwad.howdoilook.data.Mode.WEDDING
    3 -> com.bqsqwad.howdoilook.data.Mode.DATE_NIGHT
    4 -> com.bqsqwad.howdoilook.data.Mode.FORMAL
    5 -> com.bqsqwad.howdoilook.data.Mode.CASUAL
    6 -> com.bqsqwad.howdoilook.data.Mode.PARTY
    else -> com.bqsqwad.howdoilook.data.Mode.SELFIE
}
