package com.bqsqwad.howdoilook.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.bqsqwad.howdoilook.data.Mode
import com.bqsqwad.howdoilook.ui.theme.C
import com.bqsqwad.howdoilook.ui.theme.Playfair
import java.io.File
import kotlin.math.cos
import kotlin.math.sin

/** Deep navy canvas with slowly drifting royal-blue and gold light. */
@Composable
fun Aurora(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val t = rememberInfiniteTransition(label = "aurora")
    val p by t.animateFloat(0f, 1f, infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Reverse), label = "p")
    Box(
        modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(C.Bg2, C.Bg, Color(0xFF030716))))
            .drawBehind {
                val w = size.width; val h = size.height
                drawCircle(Brush.radialGradient(listOf(C.Royal.copy(alpha = 0.45f), Color.Transparent), Offset(w * (0.15f + 0.2f * p), h * 0.08f), w * 0.8f), w * 0.8f, Offset(w * (0.15f + 0.2f * p), h * 0.08f))
                drawCircle(Brush.radialGradient(listOf(C.Sky.copy(alpha = 0.22f), Color.Transparent), Offset(w * (0.95f - 0.25f * p), h * 0.35f), w * 0.6f), w * 0.6f, Offset(w * (0.95f - 0.25f * p), h * 0.35f))
                drawCircle(Brush.radialGradient(listOf(C.Gold.copy(alpha = 0.10f), Color.Transparent), Offset(w * 0.2f, h * (0.85f - 0.1f * p)), w * 0.6f), w * 0.6f, Offset(w * 0.2f, h * (0.85f - 0.1f * p)))
                // sparkles
                val pts = listOf(0.12f to 0.18f, 0.82f to 0.12f, 0.66f to 0.28f, 0.28f to 0.46f, 0.9f to 0.58f, 0.08f to 0.7f, 0.55f to 0.9f)
                pts.forEachIndexed { i, (x, y) ->
                    val a = 0.15f + 0.35f * ((sin((p * 6.28f) + i) + 1f) / 2f)
                    drawCircle(Color.White.copy(alpha = a), (1.2f + (i % 3)).dp.toPx(), Offset(w * x, h * y))
                }
            },
        content = content,
    )
}

@Composable
fun Glass(
    modifier: Modifier = Modifier,
    radius: Dp = 24.dp,
    border: Brush? = null,
    fill: Brush = Brush.verticalGradient(listOf(Color(0x1FFFFFFF), Color(0x0DFFFFFF))),
    onClick: (() -> Unit)? = null,
    padding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val s by animateFloatAsState(if (pressed) 0.97f else 1f, label = "press")
    Column(
        modifier
            .scale(s)
            .clip(shape)
            .background(fill)
            .border(1.dp, border ?: Brush.verticalGradient(listOf(Color(0x40FFFFFF), Color(0x10FFFFFF))), shape)
            .then(if (onClick != null) Modifier.clickable(src, null, onClick = onClick) else Modifier)
            .padding(padding),
        content = content,
    )
}

@Composable
fun BigButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    brush: Brush = C.Primary,
    textColor: Color = Color.White,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val s by animateFloatAsState(if (pressed) 0.96f else 1f, label = "btn")
    Box(
        modifier
            .scale(s)
            .height(58.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(if (enabled) brush else SolidColor(C.Surface2))
            .clickable(src, null, enabled = enabled, onClick = onClick)
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) { Icon(icon, null, tint = textColor, modifier = Modifier.size(22.dp)); Spacer(Modifier.width(10.dp)) }
            Text(text, color = if (enabled) textColor else C.Faint, style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp))
        }
    }
}

@Composable
fun OutlineButton(text: String, modifier: Modifier = Modifier, icon: ImageVector? = null, onClick: () -> Unit) {
    Box(
        modifier
            .height(54.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(C.Surface)
            .border(1.dp, C.Stroke, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) { Icon(icon, null, tint = C.Ice, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(8.dp)) }
            Text(text, color = C.Text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun TopBar(title: String, onBack: (() -> Unit)?, actions: @Composable RowScope.() -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(C.Surface).border(1.dp, C.Stroke, CircleShape).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = C.Text)
            }
            Spacer(Modifier.width(12.dp))
        }
        Text(title, style = MaterialTheme.typography.titleLarge, color = C.Text, modifier = Modifier.weight(1f))
        actions()
    }
}

@Composable
fun IconCircle(icon: ImageVector, tint: Color = C.Text, size: Dp = 44.dp, desc: String? = null, onClick: () -> Unit) {
    Box(Modifier.size(size).clip(CircleShape).background(C.Surface).border(1.dp, C.Stroke, CircleShape).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, desc, tint = tint, modifier = Modifier.size(size * 0.5f))
    }
}

@Composable
fun SectionTitle(title: String, modifier: Modifier = Modifier, action: String? = null, onAction: () -> Unit = {}) {
    Row(modifier.fillMaxWidth().padding(top = 26.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.headlineSmall, color = C.Text, modifier = Modifier.weight(1f))
        if (action != null) Text(action, style = MaterialTheme.typography.labelMedium, color = C.Sky, modifier = Modifier.clickable(onClick = onAction).padding(4.dp))
    }
}

@Composable
fun Pill(text: String, color: Color = C.Sky, icon: ImageVector? = null, modifier: Modifier = Modifier) {
    Row(
        modifier.clip(RoundedCornerShape(50)).background(color.copy(alpha = 0.16f)).border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(50)).padding(horizontal = 11.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) { Icon(icon, null, tint = color, modifier = Modifier.size(14.dp)); Spacer(Modifier.width(5.dp)) }
        Text(text, color = color, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun ProBadge(modifier: Modifier = Modifier) {
    Row(
        modifier.clip(RoundedCornerShape(50)).background(C.GoldBrush).padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.WorkspacePremium, null, tint = Color(0xFF3A2500), modifier = Modifier.size(12.dp))
        Spacer(Modifier.width(3.dp))
        Text("PRO", color = Color(0xFF3A2500), style = MaterialTheme.typography.labelSmall)
    }
}

/** Animated gradient ring with the score out of 10 in the middle. */
@Composable
fun ScoreRing(score: Float, size: Dp = 200.dp, stroke: Dp = 16.dp, animate: Boolean = true, label: String = "out of 10") {
    val target = score / 10f
    var started by remember { mutableStateOf(!animate) }
    LaunchedEffect(Unit) { started = true }
    val prog by animateFloatAsState(if (started) target else 0f, tween(1800, easing = FastOutSlowInEasing), label = "ring")
    val shown = prog * 10f
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val sw = stroke.toPx()
            val r = Size(this.size.width - sw, this.size.height - sw)
            val tl = Offset(sw / 2, sw / 2)
            drawCircle(C.Royal.copy(alpha = 0.18f), radius = this.size.minDimension / 2.1f)
            drawArc(Color(0x22FFFFFF), 0f, 360f, false, tl, r, style = Stroke(sw, cap = StrokeCap.Round))
            val sweep = Brush.sweepGradient(listOf(C.Sky, C.Royal, C.Lilac, C.Gold, C.Sky))
            rotate(-90f) {
                drawArc(sweep, 0f, 360f * prog, false, tl, r, style = Stroke(sw, cap = StrokeCap.Round))
            }
            val ang = Math.toRadians((360.0 * prog) - 90.0)
            val c = Offset(this.size.width / 2 + (r.width / 2) * cos(ang).toFloat(), this.size.height / 2 + (r.height / 2) * sin(ang).toFloat())
            drawCircle(Color.White, sw * 0.42f, c)
            drawCircle(C.Gold.copy(alpha = 0.35f), sw * 0.9f, c)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(String.format("%.1f", shown), fontFamily = Playfair, fontWeight = FontWeight.ExtraBold, fontSize = (size.value * 0.27f).sp, color = Color.White)
            Text(label, style = MaterialTheme.typography.labelMedium, color = C.Muted)
        }
    }
}

@Composable
fun AreaBar(label: String, value: Int, color: Color, delay: Int = 0) {
    var go by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { go = true }
    val p by animateFloatAsState(if (go) value / 100f else 0f, tween(1200, delay, FastOutSlowInEasing), label = "bar")
    Column(Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
        Row(Modifier.fillMaxWidth()) {
            Text(label, style = MaterialTheme.typography.titleSmall, color = C.Text, modifier = Modifier.weight(1f))
            Text("${(p * 100).toInt()}", style = MaterialTheme.typography.titleSmall, color = color)
        }
        Spacer(Modifier.height(7.dp))
        Box(Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(50)).background(Color(0x1FFFFFFF))) {
            Box(Modifier.fillMaxWidth(p).fillMaxHeight().clip(RoundedCornerShape(50)).background(Brush.horizontalGradient(listOf(color.copy(alpha = 0.7f), color))))
        }
    }
}

@Composable
fun Photo(path: String, modifier: Modifier = Modifier, scale: ContentScale = ContentScale.Crop) {
    if (LocalInspectionMode.current || path.startsWith("demo:")) {
        DemoPortrait(path, modifier)
    } else {
        AsyncImage(model = File(path), contentDescription = null, contentScale = scale, modifier = modifier.background(C.Bg3))
    }
}

/** Stylised placeholder portrait used for previews and screenshots. */
@Composable
fun DemoPortrait(seed: String, modifier: Modifier = Modifier) {
    val hue = (seed.hashCode() and 0xff) / 255f
    val top = Color.hsv(200f + 60f * hue, 0.65f, 0.85f)
    Box(modifier.clipToBounds().background(Brush.verticalGradient(listOf(top, C.Bg3))).drawBehind {
        val w = size.width; val h = size.height
        drawCircle(Color(0xFF6B4630), w * 0.17f, Offset(w / 2, h * 0.38f))
        drawCircle(Color(0xFF1A1020), w * 0.2f, Offset(w / 2, h * 0.31f))
        drawCircle(Color(0xFF8A5A3C), w * 0.15f, Offset(w / 2, h * 0.4f))
        drawRoundRect(Brush.verticalGradient(listOf(C.Royal, Color(0xFF0B2A8F))), Offset(w * 0.18f, h * 0.58f), Size(w * 0.64f, h * 0.5f), androidx.compose.ui.geometry.CornerRadius(w * 0.25f))
        drawCircle(C.Gold, w * 0.02f, Offset(w * 0.5f, h * 0.62f))
    })
}

@Composable
fun ModeTile(mode: Mode, locked: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Glass(modifier, radius = 22.dp, padding = 14.dp, onClick = onClick,
        fill = Brush.linearGradient(listOf(mode.accent.copy(alpha = 0.22f), Color(0x0AFFFFFF))),
        border = Brush.linearGradient(listOf(mode.accent.copy(alpha = 0.55f), Color(0x14FFFFFF)))) {
        Row(verticalAlignment = Alignment.Top) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(mode.accent.copy(alpha = 0.22f)), contentAlignment = Alignment.Center) {
                Icon(mode.icon, null, tint = mode.accent, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.weight(1f))
            if (mode.pro) { if (locked) Icon(Icons.Rounded.Lock, "Locked", tint = C.Gold, modifier = Modifier.size(18.dp)) else ProBadge() }
        }
        Spacer(Modifier.height(12.dp))
        Text(mode.title, style = MaterialTheme.typography.titleSmall, color = C.Text, maxLines = 1)
        Text(mode.blurb, style = MaterialTheme.typography.bodySmall, color = C.Muted, maxLines = 2, minLines = 2)
    }
}

@Composable
fun Swatch(color: Color, size: Dp = 46.dp, label: String? = null) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(size).clip(CircleShape).background(color).border(2.dp, Color(0x55FFFFFF), CircleShape))
        if (label != null) { Spacer(Modifier.height(4.dp)); Text(label, style = MaterialTheme.typography.labelSmall, color = C.Muted, textAlign = TextAlign.Center) }
    }
}

@Composable
fun GradientText(text: String, brush: Brush, style: androidx.compose.ui.text.TextStyle, modifier: Modifier = Modifier, align: TextAlign? = null) {
    Text(text, style = style.copy(brush = brush), modifier = modifier, textAlign = align)
}

fun scoreMessage(score: Float): String = when {
    score >= 9.3f -> "Absolutely stunning. You're in the top tier — this is a look people remember."
    score >= 8.7f -> "Wow — you look amazing! You clearly know what works for you."
    score >= 8.0f -> "You look great! A few tiny touches and you'll be unstoppable."
    score >= 7.5f -> "Lovely look with so much potential — you're closer to a 9 than you think."
    else -> "Beautiful base! You've got what it takes — try the tips below and watch your score rise."
}
