package com.bqsqwad.howdoilook.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.bqsqwad.howdoilook.AppViewModel
import com.bqsqwad.howdoilook.R
import com.bqsqwad.howdoilook.ads.BannerAd
import com.bqsqwad.howdoilook.ads.NativeAdCard
import com.bqsqwad.howdoilook.data.Content
import com.bqsqwad.howdoilook.data.Look
import com.bqsqwad.howdoilook.data.Mode
import com.bqsqwad.howdoilook.ui.components.*
import com.bqsqwad.howdoilook.ui.rate
import com.bqsqwad.howdoilook.ui.theme.C
import java.util.Calendar

@Composable
fun HomeTab(vm: AppViewModel, nav: NavHostController, onTab: (Int) -> Unit) {
    val p by vm.prefs.collectAsStateWithLifecycle()
    val looks by vm.looks.collectAsStateWithLifecycle()
    val prefs = p ?: return
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greet = when (hour) { in 5..11 -> "Good morning"; in 12..16 -> "Good afternoon"; else -> "Good evening" }
    val today = System.currentTimeMillis() / 86_400_000L
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().padding(horizontal = 20.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("$greet${if (prefs.name.isNotBlank()) ", ${prefs.name}" else ""} 👋", style = MaterialTheme.typography.bodyMedium, color = C.Muted)
                Text("Ready to shine?", style = MaterialTheme.typography.headlineLarge, color = C.Text)
            }
            Pill("${prefs.streak}", C.Amber, Icons.Rounded.LocalFireDepartment)
            Spacer(Modifier.width(8.dp))
            IconCircle(Icons.Rounded.WorkspacePremium, if (prefs.premium) C.Gold else C.Ice, desc = "Premium") { nav.navigate("store") }
        }
        Spacer(Modifier.height(18.dp))
        HeroCard { nav.rate() }

        SectionTitle("Choose your moment", action = "All modes") { nav.rate() }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(end = 8.dp)) {
            items(Mode.entries) { m -> ModeTile(m, !vm.canUsePro(m), Modifier.width(150.dp)) { nav.rate(m) } }
        }

        SectionTitle("Today")
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Glass(Modifier.weight(1f).fillMaxHeight(), fill = Brush.linearGradient(listOf(C.Royal.copy(alpha = 0.35f), Color(0x0AFFFFFF))), padding = 16.dp) {
                Icon(Icons.Rounded.Lightbulb, null, tint = C.Gold)
                Spacer(Modifier.height(8.dp))
                Text("STYLE TIP", style = MaterialTheme.typography.labelSmall, color = C.Gold)
                Spacer(Modifier.height(4.dp))
                Text(Content.tipOfDay(), style = MaterialTheme.typography.bodyMedium, color = C.Text)
            }
            val done = today in prefs.challengeDays
            Glass(Modifier.weight(1f).fillMaxHeight(), fill = Brush.linearGradient(listOf(C.Rose.copy(alpha = 0.25f), Color(0x0AFFFFFF))), padding = 16.dp, onClick = { vm.toggleChallenge() }) {
                Icon(if (done) Icons.Rounded.CheckCircle else Icons.Rounded.EmojiEvents, null, tint = if (done) C.Mint else C.Rose)
                Spacer(Modifier.height(8.dp))
                Text(if (done) "CHALLENGE DONE!" else "DAILY CHALLENGE", style = MaterialTheme.typography.labelSmall, color = if (done) C.Mint else C.Rose)
                Spacer(Modifier.height(4.dp))
                Text(Content.challengeOfDay(), style = MaterialTheme.typography.bodyMedium, color = C.Text)
                Spacer(Modifier.height(6.dp))
                Text(if (done) "Tap to undo" else "Tap when done", style = MaterialTheme.typography.labelMedium, color = C.Muted)
            }
        }
        Spacer(Modifier.height(12.dp))
        Glass(Modifier.fillMaxWidth(), border = Brush.linearGradient(listOf(C.Gold.copy(alpha = 0.6f), Color(0x10FFFFFF)))) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.FormatQuote, null, tint = C.Gold, modifier = Modifier.size(32.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("AFFIRMATION OF THE DAY", style = MaterialTheme.typography.labelSmall, color = C.Gold)
                    Text(Content.affirmationOfDay(), style = MaterialTheme.typography.titleMedium, color = C.Text)
                }
            }
        }

        if (!prefs.adFree) { Spacer(Modifier.height(16.dp)); BannerAd(Modifier.clip(RoundedCornerShape(14.dp))) }

        if (looks.isNotEmpty()) {
            SectionTitle("Your recent looks", action = "See all") { onTab(3) }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(looks.take(10), key = { it.id }) { l -> LookThumb(l, Modifier.width(140.dp)) { nav.navigate("result/${l.id}") } }
            }
        }

        if (!prefs.adFree) { Spacer(Modifier.height(18.dp)); NativeAdCard() }

        SectionTitle("Level up")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickTool("Compare looks", "Which one wins?", Icons.AutoMirrored.Rounded.CompareArrows, C.Sky, Modifier.weight(1f)) { nav.navigate("compare") }
            QuickTool("Colour finder", "Your best shades", Icons.Rounded.Palette, C.Rose, Modifier.weight(1f)) { nav.navigate("quiz/undertone") }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickTool("Style quiz", "Your style DNA", Icons.Rounded.Style, C.Gold, Modifier.weight(1f)) { nav.navigate("quiz/style") }
            QuickTool("Photo guide", "Score higher", Icons.Rounded.PhotoCamera, C.Mint, Modifier.weight(1f)) { nav.navigate("guide/7") }
        }
        if (!prefs.premium) {
            Spacer(Modifier.height(16.dp))
            PremiumStrip { nav.navigate("store") }
        }
        Spacer(Modifier.height(130.dp))
    }
}

@Composable
private fun HeroCard(onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().height(230.dp).clip(RoundedCornerShape(30.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF1E5BFF), Color(0xFF0B2A8F), Color(0xFF061446))))
            .border(1.dp, Brush.linearGradient(listOf(C.Ice.copy(alpha = 0.7f), Color(0x10FFFFFF))), RoundedCornerShape(30.dp))
            .clickable(onClick = onClick),
    ) {
        Image(painterResource(R.drawable.brand_logo), null, contentScale = ContentScale.Crop,
            modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight().width(175.dp)
                .clip(RoundedCornerShape(topStart = 80.dp, bottomStart = 30.dp, topEnd = 30.dp, bottomEnd = 30.dp)))
        Box(Modifier.matchParentSize().background(Brush.horizontalGradient(0f to Color(0xFF123AB8), 0.52f to Color(0xF00B2A8F), 0.72f to Color(0x550B2A8F), 0.9f to Color.Transparent)))
        Column(Modifier.padding(22.dp).fillMaxHeight().fillMaxWidth(0.62f), verticalArrangement = Arrangement.SpaceBetween) {
            Column {
                Pill("ON-DEVICE AI", C.Gold, Icons.Rounded.AutoAwesome)
                Spacer(Modifier.height(12.dp))
                Text("How do I look today?", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                Spacer(Modifier.height(6.dp))
                Text("Get your score, vibe & glow-up tips in seconds.", style = MaterialTheme.typography.bodySmall, color = C.Ice)
            }
            Row(Modifier.clip(RoundedCornerShape(50)).background(Color.White).padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CameraAlt, null, tint = C.Royal, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Rate my look", style = MaterialTheme.typography.labelLarge, color = C.Royal)
            }
        }
    }
}

@Composable
fun LookThumb(l: Look, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier.aspectRatio(0.78f).clip(RoundedCornerShape(22.dp)).border(1.dp, C.Stroke, RoundedCornerShape(22.dp)).clickable(onClick = onClick)) {
        Photo(l.photo, Modifier.fillMaxSize())
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(0.45f to Color.Transparent, 1f to Color(0xE6050B24))))
        Row(Modifier.align(Alignment.TopStart).padding(8.dp).clip(RoundedCornerShape(50)).background(Color(0xCC050B24)).padding(horizontal = 9.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Star, null, tint = C.Gold, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(3.dp))
            Text(String.format("%.1f", l.overall), style = MaterialTheme.typography.labelMedium, color = Color.White)
        }
        if (l.favorite) Icon(Icons.Rounded.Favorite, null, tint = C.Rose, modifier = Modifier.align(Alignment.TopEnd).padding(10.dp).size(18.dp))
        Column(Modifier.align(Alignment.BottomStart).padding(10.dp)) {
            Text(l.modeEnum.title, style = MaterialTheme.typography.labelSmall, color = l.modeEnum.accent)
            Text(l.vibe, style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun QuickTool(title: String, sub: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Glass(modifier, padding = 14.dp, onClick = onClick, fill = Brush.linearGradient(listOf(color.copy(alpha = 0.18f), Color(0x08FFFFFF)))) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(color.copy(alpha = 0.22f)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = color, modifier = Modifier.size(22.dp)) }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = C.Text, maxLines = 1)
                Text(sub, style = MaterialTheme.typography.bodySmall, color = C.Muted, maxLines = 1)
            }
        }
    }
}

@Composable
fun PremiumStrip(onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(listOf(Color(0xFF3A2A00), Color(0xFF1A1440), Color(0xFF0B2A8F))))
            .border(1.dp, C.GoldBrush, RoundedCornerShape(24.dp)).clickable(onClick = onClick).padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(48.dp).clip(CircleShape).background(C.GoldBrush), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.WorkspacePremium, null, tint = Color(0xFF3A2500), modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text("Go Premium", style = MaterialTheme.typography.titleMedium, color = C.Gold)
            Text("No ads · All Pro modes · Unlimited reports · Sharing", style = MaterialTheme.typography.bodySmall, color = C.Text)
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = C.Gold)
    }
}
