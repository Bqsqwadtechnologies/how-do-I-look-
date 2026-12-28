package com.bqsqwad.howdoilook.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.bqsqwad.howdoilook.AppViewModel
import com.bqsqwad.howdoilook.ads.Ads
import com.bqsqwad.howdoilook.billing.Products
import com.bqsqwad.howdoilook.data.Areas
import com.bqsqwad.howdoilook.data.Content
import com.bqsqwad.howdoilook.data.DeepReport
import com.bqsqwad.howdoilook.data.Look
import com.bqsqwad.howdoilook.ui.activity
import com.bqsqwad.howdoilook.ui.components.*
import com.bqsqwad.howdoilook.ui.rate
import com.bqsqwad.howdoilook.ui.theme.C

val areaColors = mapOf(
    Areas.LIGHT to C.Gold, Areas.SHARP to C.Ice, Areas.COLOR to C.Rose,
    Areas.FRAME to C.Sky, Areas.CONFIDENCE to C.Mint, Areas.STYLE to C.Lilac,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResultScreen(vm: AppViewModel, id: String, nav: NavHostController) {
    val looks by vm.looks.collectAsStateWithLifecycle()
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val look = looks.firstOrNull { it.id == id } ?: return
    val p = prefs ?: return
    val ctx = LocalContext.current
    val state by vm.analysis.collectAsStateWithLifecycle()
    val newBadges = (state as? AppViewModel.Analysis.Done)?.takeIf { it.id == id }?.newBadges.orEmpty()
    var shareAsk by remember { mutableStateOf(false) }
    var shareLocked by remember { mutableStateOf(false) }
    // Premium shares without limit; a Deep Report gives 1 share and the 5-pack gives 5.
    fun askShare() { if (p.canShare) shareAsk = true else shareLocked = true }
    var confirmDelete by remember { mutableStateOf(false) }
    val unlocked = look.deep || p.premium

    Aurora {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Box(Modifier.fillMaxWidth().height(430.dp)) {
                Photo(look.photo, Modifier.fillMaxSize())
                Box(Modifier.matchParentSize().background(Brush.verticalGradient(0f to Color(0x99050B24), 0.3f to Color.Transparent, 0.75f to Color(0xAA050B24), 1f to C.Bg)))
                Row(Modifier.statusBarsPadding().padding(12.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconCircle(Icons.AutoMirrored.Rounded.ArrowBack, desc = "Back") { vm.resetAnalysis(); nav.popBackStack() }
                    Spacer(Modifier.weight(1f))
                    IconCircle(if (look.favorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, if (look.favorite) C.Rose else C.Text, desc = "Favourite") { vm.toggleFavorite(look.id) }
                    Spacer(Modifier.width(8.dp))
                    IconCircle(Icons.Rounded.IosShare, desc = "Share") { askShare() }
                    Spacer(Modifier.width(8.dp))
                    IconCircle(Icons.Rounded.DeleteOutline, desc = "Delete") { confirmDelete = true }
                }
                Column(Modifier.align(Alignment.BottomStart).padding(horizontal = 22.dp, vertical = 10.dp)) {
                    Pill(look.modeEnum.title.uppercase(), look.modeEnum.accent, look.modeEnum.icon)
                    Spacer(Modifier.height(10.dp))
                    GradientText(look.vibe, Brush.linearGradient(listOf(Color.White, C.Gold)), MaterialTheme.typography.displaySmall)
                }
            }
            Column(Modifier.padding(horizontal = 20.dp)) {
                if (newBadges.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Glass(Modifier.fillMaxWidth(), fill = C.GoldBrush, padding = 14.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.MilitaryTech, null, tint = Color(0xFF3A2500), modifier = Modifier.size(30.dp))
                            Spacer(Modifier.width(10.dp))
                            Text("Badge unlocked: " + newBadges.mapNotNull { b -> Content.badges.firstOrNull { it.id == b }?.title }.joinToString(), style = MaterialTheme.typography.titleSmall, color = Color(0xFF3A2500))
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Glass(Modifier.fillMaxWidth(), border = Brush.linearGradient(listOf(C.Sky.copy(alpha = 0.7f), C.Gold.copy(alpha = 0.5f))), padding = 22.dp) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        ScoreRing(look.overall, 210.dp)
                        Spacer(Modifier.height(16.dp))
                        Text(scoreMessage(look.overall), style = MaterialTheme.typography.titleMedium, color = C.Text, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(6.dp))
                        Text("You have so much to be proud of — and room to shine even brighter.", style = MaterialTheme.typography.bodySmall, color = C.Muted, textAlign = TextAlign.Center)
                    }
                }
                SectionTitle("Your breakdown")
                Glass(Modifier.fillMaxWidth()) {
                    look.scores.entries.forEachIndexed { i, (k, v) -> AreaBar(k, v, areaColors[k] ?: C.Sky, i * 120) }
                }
                SectionTitle("What's working ✨")
                Glass(Modifier.fillMaxWidth(), fill = Brush.linearGradient(listOf(C.Mint.copy(alpha = 0.14f), Color(0x08FFFFFF)))) {
                    look.compliments.forEach { BulletRow(Icons.Rounded.Favorite, C.Rose, it) }
                }
                SectionTitle("Your glow-up moves")
                Glass(Modifier.fillMaxWidth(), fill = Brush.linearGradient(listOf(C.Royal.copy(alpha = 0.22f), Color(0x08FFFFFF)))) {
                    look.tips.forEachIndexed { i, t -> BulletRow(Icons.Rounded.TipsAndUpdates, C.Gold, t, "${i + 1}") }
                }
                if (look.palette.isNotEmpty()) {
                    SectionTitle("Colours in your look")
                    Glass(Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) { look.palette.forEach { Swatch(Color(it)) } }
                        if (look.labels.isNotEmpty()) {
                            Spacer(Modifier.height(14.dp))
                            Text("SPOTTED IN YOUR PHOTO", style = MaterialTheme.typography.labelSmall, color = C.Muted)
                            Spacer(Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) { look.labels.forEach { Pill(it, C.Ice) } }
                        }
                    }
                }
                SectionTitle("Deep Style Report")
                if (unlocked) DeepReportView(look) else DeepLocked(vm, look, p.reportCredits, nav)

                Spacer(Modifier.height(22.dp))
                BigButton("Rate another look", Modifier.fillMaxWidth(), Icons.Rounded.CameraAlt) { vm.resetAnalysis(); nav.popBackStack(); nav.rate(look.modeEnum) }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlineButton(when { p.premium -> "Share"; p.shareCredits > 0 -> "Share (${p.shareCredits} left)"; else -> "Share 👑" }, Modifier.weight(1f), Icons.Rounded.IosShare) { askShare() }
                    OutlineButton("Compare", Modifier.weight(1f), Icons.AutoMirrored.Rounded.CompareArrows) { nav.navigate("compare") }
                }
                Spacer(Modifier.height(16.dp))
                Text("For fun and style inspiration only — not a measure of your worth or attractiveness. You are already enough. 💙",
                    style = MaterialTheme.typography.bodySmall, color = C.Faint, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(40.dp))
                Spacer(Modifier.navigationBarsPadding())
            }
        }
    }
    if (shareAsk) AlertDialog(
        onDismissRequest = { shareAsk = false }, containerColor = C.Bg3,
        title = { Text("Share your look") },
        text = { Text("Include your photo on the share card, or share just your score and vibe?" +
            if (p.premium) "" else "\n\nThis uses 1 of your ${p.shareCredits} share${if (p.shareCredits == 1) "" else "s"}.") },
        confirmButton = { TextButton({ shareAsk = false; vm.share(ctx, look, true) }) { Text("With photo") } },
        dismissButton = { TextButton({ shareAsk = false; vm.share(ctx, look, false) }) { Text("Score only") } },
    )
    if (shareLocked) AlertDialog(
        onDismissRequest = { shareLocked = false }, containerColor = C.Bg3,
        icon = { Icon(Icons.Rounded.WorkspacePremium, null, tint = C.Gold) },
        title = { Text("Unlock sharing") },
        text = { Text("Go Premium to share your looks as often as you like, plus no ads, every Pro mode and unlimited Deep Style Reports, with one payment.\n\nOr buy a Deep Report (1 share) or the 5-report pack (5 shares).") },
        confirmButton = { TextButton({ shareLocked = false; nav.navigate("store") }) { Text("See Premium", color = C.Gold) } },
        dismissButton = { TextButton({ shareLocked = false }) { Text("Not now") } },
    )
    if (confirmDelete) AlertDialog(
        onDismissRequest = { confirmDelete = false }, containerColor = C.Bg3,
        title = { Text("Delete this look?") }, text = { Text("The photo and its rating will be removed from this phone.") },
        confirmButton = { TextButton({ confirmDelete = false; vm.delete(look.id); vm.resetAnalysis(); nav.popBackStack() }) { Text("Delete", color = C.Rose) } },
        dismissButton = { TextButton({ confirmDelete = false }) { Text("Keep") } },
    )
}

@Composable
fun BulletRow(icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color, text: String, num: String? = null) {
    Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.Top) {
        Box(Modifier.size(28.dp).clip(CircleShape).background(tint.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
            if (num != null) Text(num, style = MaterialTheme.typography.labelMedium, color = tint) else Icon(icon, null, tint = tint, modifier = Modifier.size(15.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = C.Text, modifier = Modifier.padding(top = 3.dp))
    }
}

@Composable
private fun DeepLocked(vm: AppViewModel, look: Look, credits: Int, nav: NavHostController) {
    val ctx = LocalContext.current
    val prices by vm.prices.collectAsStateWithLifecycle()
    val reward by Ads.rewardReady.collectAsStateWithLifecycle()
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))) {
        Column(Modifier.fillMaxWidth().blur(10.dp).alpha(0.55f).padding(4.dp)) {
            DeepReportView(look, preview = true)
        }
        Column(
            Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color(0x66050B24), Color(0xF2050B24)))).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
        ) {
            Box(Modifier.size(58.dp).clip(CircleShape).background(C.GoldBrush), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Lock, null, tint = Color(0xFF3A2500), modifier = Modifier.size(28.dp)) }
            Spacer(Modifier.height(12.dp))
            Text("Unlock your full report", style = MaterialTheme.typography.headlineSmall, color = C.Text)
            Text("Area deep-dives · occasion fit · your perfect colour pairings · 7-day glow-up plan",
                style = MaterialTheme.typography.bodySmall, color = C.Muted, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            if (credits > 0) {
                BigButton("Use 1 credit ($credits left)", Modifier.fillMaxWidth(), Icons.Rounded.Toll, brush = C.MintBrush, textColor = Color(0xFF032A1E)) { ctx.activity()?.let { vm.unlockDeep(it, look, "credit") } }
                Spacer(Modifier.height(8.dp))
            }
            BigButton(prices[Products.DEEP_REPORT]?.let { "Unlock for $it" } ?: "Unlock this report", Modifier.fillMaxWidth(), Icons.Rounded.LockOpen, brush = C.GoldBrush, textColor = Color(0xFF3A2500)) {
                ctx.activity()?.let { vm.unlockDeep(it, look, "buy") }
            }
            Spacer(Modifier.height(8.dp))
            OutlineButton(if (reward) "Watch a video — free" else "Free video loading…", Modifier.fillMaxWidth(), Icons.Rounded.PlayCircle) { ctx.activity()?.let { vm.unlockDeep(it, look, "ad") } }
            Spacer(Modifier.height(8.dp))
            Text("Or go Premium for unlimited reports →", style = MaterialTheme.typography.labelLarge, color = C.Gold, modifier = Modifier.clickable { nav.navigate("store") }.padding(6.dp))
        }
    }
}

@Composable
fun DeepReportView(look: Look, preview: Boolean = false) {
    val r = remember(look.id) { DeepReport.of(look) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Glass(Modifier.fillMaxWidth(), border = C.GoldBrush) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.WorkspacePremium, null, tint = C.Gold); Spacer(Modifier.width(8.dp))
                Text("YOUR STYLE SUMMARY", style = MaterialTheme.typography.labelSmall, color = C.Gold)
            }
            Spacer(Modifier.height(8.dp))
            Text(r.summary, style = MaterialTheme.typography.bodyLarge, color = C.Text)
        }
        (if (preview) r.areas.take(2) else r.areas).forEach { a ->
            Glass(Modifier.fillMaxWidth(), padding = 16.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(46.dp).clip(CircleShape).border(3.dp, areaColors[a.area] ?: C.Sky, CircleShape), contentAlignment = Alignment.Center) {
                        Text("${a.score}", style = MaterialTheme.typography.titleMedium, color = areaColors[a.area] ?: C.Sky)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(a.area.uppercase(), style = MaterialTheme.typography.labelSmall, color = C.Muted)
                        Text(a.headline, style = MaterialTheme.typography.titleMedium, color = C.Text)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(a.seen, style = MaterialTheme.typography.bodyMedium, color = C.Muted)
                Spacer(Modifier.height(6.dp))
                Row { Icon(Icons.Rounded.Bolt, null, tint = C.Gold, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Pro move: ${a.proMove}", style = MaterialTheme.typography.bodyMedium, color = C.Text) }
            }
        }
        if (!preview) {
            Glass(Modifier.fillMaxWidth()) {
                Text("OCCASION FIT", style = MaterialTheme.typography.labelSmall, color = C.Sky)
                Spacer(Modifier.height(6.dp))
                r.occasions.forEach { AreaBar(it.name, it.score, C.Sky) }
            }
            Glass(Modifier.fillMaxWidth()) {
                Text("COLOURS THAT PAIR WITH THIS LOOK", style = MaterialTheme.typography.labelSmall, color = C.Rose)
                Spacer(Modifier.height(10.dp))
                r.pairColors.forEach { (c, d) ->
                    Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Swatch(Color(c), 34.dp); Spacer(Modifier.width(12.dp)); Text(d, style = MaterialTheme.typography.bodyMedium, color = C.Text)
                    }
                }
            }
            Glass(Modifier.fillMaxWidth(), fill = Brush.linearGradient(listOf(C.Royal.copy(alpha = 0.25f), Color(0x08FFFFFF)))) {
                Text("YOUR 7-DAY GLOW-UP PLAN", style = MaterialTheme.typography.labelSmall, color = C.Mint)
                Spacer(Modifier.height(6.dp))
                r.plan.forEachIndexed { i, s -> BulletRow(Icons.Rounded.Check, C.Mint, s.substringAfter("— "), "${i + 1}") }
            }
        }
    }
}
