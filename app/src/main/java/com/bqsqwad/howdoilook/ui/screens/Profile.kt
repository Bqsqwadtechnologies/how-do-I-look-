package com.bqsqwad.howdoilook.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.bqsqwad.howdoilook.AppViewModel
import com.bqsqwad.howdoilook.BuildConfig
import com.bqsqwad.howdoilook.ads.Ads
import com.bqsqwad.howdoilook.data.Content
import com.bqsqwad.howdoilook.data.Look
import com.bqsqwad.howdoilook.ui.activity
import com.bqsqwad.howdoilook.ui.components.*
import com.bqsqwad.howdoilook.ui.theme.C
import java.util.Calendar

const val SUPPORT_EMAIL = "bqsqwadtechnologies@bqsqwadai.com"
const val PRIVACY_URL = "https://bqsqwadtechnologies.github.io/privacy-policy-/how-do-i-look.html"

@Composable
fun ProfileTab(vm: AppViewModel, nav: NavHostController) {
    val p by vm.prefs.collectAsStateWithLifecycle()
    val looks by vm.looks.collectAsStateWithLifecycle()
    val badges by vm.badges.collectAsStateWithLifecycle()
    val prefs = p ?: return
    val ctx = LocalContext.current
    var editName by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }
    val avg = if (looks.isEmpty()) 0f else looks.map { it.overall }.average().toFloat()
    val best = looks.maxOfOrNull { it.overall } ?: 0f
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(72.dp).clip(CircleShape).background(C.Primary).border(3.dp, if (prefs.premium) C.GoldBrush else Brush.linearGradient(listOf(C.Ice, C.Royal)), CircleShape), contentAlignment = Alignment.Center) {
                Text(prefs.name.firstOrNull()?.uppercase() ?: "✨", style = MaterialTheme.typography.headlineLarge, color = Color.White)
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(prefs.name.ifBlank { "Style Star" }, style = MaterialTheme.typography.headlineMedium, color = C.Text)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (prefs.premium) ProBadge() else Text("Free plan", style = MaterialTheme.typography.labelMedium, color = C.Muted)
                    Spacer(Modifier.width(8.dp))
                    Content.styleTypes.firstOrNull { it.id == prefs.styleType }?.let { Text(it.name, style = MaterialTheme.typography.labelMedium, color = it.color) }
                }
            }
            IconCircle(Icons.Rounded.Edit, desc = "Edit name") { editName = true }
        }
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Stat("${looks.size}", "Looks", C.Sky, Modifier.weight(1f))
            Stat(if (looks.isEmpty()) "–" else String.format("%.1f", avg), "Average", C.Mint, Modifier.weight(1f))
            Stat(if (looks.isEmpty()) "–" else String.format("%.1f", best), "Best", C.Gold, Modifier.weight(1f))
            Stat("${prefs.streak}🔥", "Streak", C.Amber, Modifier.weight(1f))
        }
        SectionTitle("Your glow-up journey")
        Glass(Modifier.fillMaxWidth()) {
            if (looks.size < 2) Text("Rate two or more looks to see your progress chart.", style = MaterialTheme.typography.bodyMedium, color = C.Muted)
            else ProgressChart(looks.take(12).reversed())
            Spacer(Modifier.height(12.dp))
            WeekDots(looks)
        }
        SectionTitle("Badges", action = "${badges.size}/${Content.badges.size}")
        Glass(Modifier.fillMaxWidth()) {
            Content.badges.chunked(5).forEach { row ->
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    row.forEach { b ->
                        val has = b.id in badges
                        Column(Modifier.width(62.dp).alpha(if (has) 1f else 0.35f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(Modifier.size(46.dp).clip(CircleShape).background(if (has) C.GoldBrush else Brush.linearGradient(listOf(C.Surface2, C.Surface2))), contentAlignment = Alignment.Center) {
                                Icon(if (has) Icons.Rounded.MilitaryTech else Icons.Rounded.Lock, b.desc, tint = if (has) Color(0xFF3A2500) else C.Muted, modifier = Modifier.size(24.dp))
                            }
                            Text(b.title, style = MaterialTheme.typography.bodySmall.copy(fontSize = androidx.compose.ui.unit.TextUnit(10f, androidx.compose.ui.unit.TextUnitType.Sp), lineHeight = androidx.compose.ui.unit.TextUnit(13f, androidx.compose.ui.unit.TextUnitType.Sp)), color = C.Text, textAlign = TextAlign.Center, maxLines = 2)
                        }
                    }
                }
            }
        }
        if (!prefs.premium) { Spacer(Modifier.height(16.dp)); PremiumStrip { nav.navigate("store") } }
        SectionTitle("Settings")
        Glass(Modifier.fillMaxWidth(), padding = 6.dp) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                RowIcon(Icons.Rounded.NotificationsActive, C.Sky)
                Column(Modifier.weight(1f)) {
                    Text("Daily style tip", style = MaterialTheme.typography.titleSmall, color = C.Text)
                    Text("A gentle reminder at 9:00", style = MaterialTheme.typography.bodySmall, color = C.Muted)
                }
                Switch(prefs.reminders, { vm.setReminders(it) }, colors = SwitchDefaults.colors(checkedTrackColor = C.Royal))
            }
            SettingRow(Icons.Rounded.WorkspacePremium, C.Gold, "Premium & purchases", if (prefs.premium) "Premium active — thank you!" else "${prefs.reportCredits} report credits") { nav.navigate("store") }
            SettingRow(Icons.Rounded.Restore, C.Mint, "Restore purchases", "Bought before? Get it back") { vm.restore() }
            if (Ads.privacyOptionsRequired(ctx)) SettingRow(Icons.Rounded.PrivacyTip, C.Ice, "Ad privacy choices", "Change your consent") { ctx.activity()?.let { Ads.privacyOptions(it) } }
            SettingRow(Icons.Rounded.StarRate, C.Gold, "Rate How Do I Look?", "It really helps us grow") {
                runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.STORE_URL))) }
            }
            SettingRow(Icons.Rounded.Share, C.Sky, "Share with friends", "Spread the glow") {
                ctx.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, "Rate your look on How Do I Look? ✨ ${BuildConfig.STORE_URL}") }, "Share"))
            }
            SettingRow(Icons.Rounded.Mail, C.Lilac, "Contact support", SUPPORT_EMAIL) {
                runCatching { ctx.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$SUPPORT_EMAIL?subject=How%20Do%20I%20Look%3F%20support"))) }
            }
            SettingRow(Icons.Rounded.Policy, C.Ice, "Privacy Policy", "How we protect your data") { nav.navigate("legal/privacy") }
            SettingRow(Icons.Rounded.Gavel, C.Ice, "Terms of Use", "The fine print") { nav.navigate("legal/terms") }
            SettingRow(Icons.Rounded.DeleteForever, C.Rose, "Delete all my data", "Looks, photos and progress") { confirmClear = true }
        }
        Spacer(Modifier.height(20.dp))
        Text("How Do I Look? v${BuildConfig.VERSION_NAME} · ${BuildConfig.STORE_NAME}", style = MaterialTheme.typography.bodySmall, color = C.Faint, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Text("© ${Calendar.getInstance().get(Calendar.YEAR)} BQ Sqwad Technologies. All rights reserved.", style = MaterialTheme.typography.bodySmall, color = C.Faint, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(130.dp))
    }
    if (editName) {
        var n by remember { mutableStateOf(prefs.name) }
        AlertDialog({ editName = false }, containerColor = C.Bg3, title = { Text("Your name") },
            text = { OutlinedTextField(n, { n = it.take(24) }, singleLine = true) },
            confirmButton = { TextButton({ vm.setName(n); editName = false }) { Text("Save") } },
            dismissButton = { TextButton({ editName = false }) { Text("Cancel") } })
    }
    if (confirmClear) AlertDialog({ confirmClear = false }, containerColor = C.Bg3,
        title = { Text("Delete everything?") },
        text = { Text("All looks, photos, badges and progress will be permanently removed from this phone. Your purchases stay safe.") },
        confirmButton = { TextButton({ confirmClear = false; vm.clearAll() }) { Text("Delete", color = C.Rose) } },
        dismissButton = { TextButton({ confirmClear = false }) { Text("Cancel") } })
}

@Composable
private fun Stat(v: String, l: String, c: Color, modifier: Modifier) {
    Glass(modifier, padding = 12.dp, radius = 20.dp) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(v, style = MaterialTheme.typography.headlineSmall, color = c, maxLines = 1)
            Text(l, style = MaterialTheme.typography.labelMedium, color = C.Muted)
        }
    }
}

@Composable
private fun RowIcon(icon: ImageVector, c: Color) {
    Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(c.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = c, modifier = Modifier.size(20.dp)) }
    Spacer(Modifier.width(12.dp))
}

@Composable
private fun SettingRow(icon: ImageVector, c: Color, title: String, sub: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        RowIcon(icon, c)
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = C.Text)
            Text(sub, style = MaterialTheme.typography.bodySmall, color = C.Muted)
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = C.Faint)
    }
}

@Composable
fun ProgressChart(list: List<Look>) {
    Column {
        Text("SCORE TREND", style = MaterialTheme.typography.labelSmall, color = C.Sky)
        Spacer(Modifier.height(10.dp))
        Canvas(Modifier.fillMaxWidth().height(150.dp)) {
            val min = 6.5f; val max = 10f
            val step = size.width / (list.size - 1).coerceAtLeast(1)
            val pts = list.mapIndexed { i, l -> Offset(i * step, size.height - (l.overall - min) / (max - min) * size.height) }
            for (g in 0..3) { val y = size.height * g / 3; drawLine(Color(0x14FFFFFF), Offset(0f, y), Offset(size.width, y), 1.5f) }
            val path = Path().apply { pts.forEachIndexed { i, p -> if (i == 0) moveTo(p.x, p.y) else { val prev = pts[i - 1]; cubicTo((prev.x + p.x) / 2, prev.y, (prev.x + p.x) / 2, p.y, p.x, p.y) } } }
            val fill = Path().apply { addPath(path); lineTo(pts.last().x, size.height); lineTo(0f, size.height); close() }
            drawPath(fill, Brush.verticalGradient(listOf(C.Sky.copy(alpha = 0.35f), Color.Transparent)))
            drawPath(path, Brush.horizontalGradient(listOf(C.Sky, C.Gold)), style = Stroke(4.dp.toPx(), cap = StrokeCap.Round))
            pts.forEach { drawCircle(C.Bg, 6.dp.toPx(), it); drawCircle(C.Gold, 4.dp.toPx(), it) }
        }
    }
}

@Composable
private fun WeekDots(looks: List<Look>) {
    val today = System.currentTimeMillis() / 86_400_000L
    val days = looks.map { it.createdAt / 86_400_000L }.toSet()
    val names = listOf("S", "M", "T", "W", "T", "F", "S")
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        (6 downTo 0).forEach { back ->
            val d = today - back
            val cal = Calendar.getInstance().apply { timeInMillis = d * 86_400_000L }
            val on = d in days
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(32.dp).clip(CircleShape).background(if (on) C.Primary else Brush.linearGradient(listOf(C.Surface, C.Surface))), contentAlignment = Alignment.Center) {
                    if (on) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
                Text(names[cal.get(Calendar.DAY_OF_WEEK) - 1], style = MaterialTheme.typography.labelSmall, color = if (back == 0) C.Text else C.Muted)
            }
        }
    }
}
