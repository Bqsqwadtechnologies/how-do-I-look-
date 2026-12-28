package com.bqsqwad.howdoilook.ui.screens

import androidx.compose.animation.core.*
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
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.bqsqwad.howdoilook.AppViewModel
import com.bqsqwad.howdoilook.BuildConfig
import com.bqsqwad.howdoilook.R
import com.bqsqwad.howdoilook.billing.Products
import com.bqsqwad.howdoilook.ui.activity
import com.bqsqwad.howdoilook.ui.components.*
import com.bqsqwad.howdoilook.ui.theme.C
import kotlinx.coroutines.delay

private val GoldInk = Color(0xFF3A2500)

/** One row of the Free vs Premium table. A null value means "not included". */
private data class PlanRow(val icon: ImageVector, val label: String, val free: String?, val premium: String?)

private val planRows = listOf(
    PlanRow(Icons.Rounded.Block, "No ads, ever", null, "✓"),
    PlanRow(Icons.Rounded.AutoAwesome, "All Pro modes: Owambe, Wedding, Date Night, Streetwear", "Try", "✓"),
    PlanRow(Icons.Rounded.Insights, "Unlimited Deep Style Reports", "Pay each", "✓"),
    PlanRow(Icons.Rounded.IosShare, "Share your looks and score cards", "Per pack", "✓"),
    PlanRow(Icons.Rounded.CalendarMonth, "7-day glow-up plan on every look", null, "✓"),
    PlanRow(Icons.Rounded.Palette, "Perfect colour pairings for each outfit", null, "✓"),
)

@Composable
fun StoreScreen(vm: AppViewModel, nav: NavHostController) {
    val p by vm.prefs.collectAsStateWithLifecycle()
    val prices by vm.prices.collectAsStateWithLifecycle()
    val prefs = p ?: return
    val ctx = LocalContext.current
    // Prices always come from the store. Until they arrive we show a loader, never a made-up price.
    LaunchedEffect(Unit) { vm.billing.connect() }
    var waitedLong by remember { mutableStateOf(false) }
    LaunchedEffect(prices.isEmpty()) { if (prices.isEmpty()) { delay(10_000); waitedLong = true } }
    fun buy(id: String) {
        if (prices[id] == null) {
            vm.billing.connect()
            vm.say("Getting the price from ${BuildConfig.STORE_NAME}… please try again in a moment.")
            return
        }
        ctx.activity()?.let { vm.buy(it, id) }
    }
    val t = rememberInfiniteTransition(label = "st")
    val r by t.animateFloat(0f, 360f, infiniteRepeatable(tween(12000, easing = LinearEasing)), label = "r")
    val pulse by t.animateFloat(1f, 1.03f, infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse")

    Aurora {
        Column(Modifier.fillMaxSize()) {
            TopBar("", { nav.popBackStack() }) { Text("Restore", color = C.Sky, style = MaterialTheme.typography.labelLarge, modifier = Modifier.clickable { vm.restore() }.padding(10.dp)) }
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.Center) {
                    Box(Modifier.size(150.dp).rotate(r).border(3.dp, Brush.sweepGradient(listOf(C.Gold, Color.Transparent, C.Sky, Color.Transparent, C.Gold)), CircleShape))
                    Image(painterResource(R.drawable.emblem), null, modifier = Modifier.size(104.dp))
                }
                Spacer(Modifier.height(8.dp))
                GradientText("How Do I Look? Premium", C.GoldBrush, MaterialTheme.typography.headlineLarge, align = TextAlign.Center)
                Text("Your personal stylist. Unlocked forever.", style = MaterialTheme.typography.bodyLarge, color = C.Muted, textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill("PAY ONCE", C.Gold, Icons.Rounded.Verified)
                    Pill("NO SUBSCRIPTION", C.Mint, Icons.Rounded.EventBusy)
                    Pill("FOREVER", C.Sky, Icons.Rounded.AllInclusive)
                }
                Spacer(Modifier.height(18.dp))

                if (prefs.premium) {
                    Glass(Modifier.fillMaxWidth(), fill = C.GoldBrush) {
                        Text("Premium is active. Thank you for supporting us! 👑", style = MaterialTheme.typography.titleMedium, color = GoldInk, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    }
                    Spacer(Modifier.height(16.dp))
                    PlanTable()
                } else {
                    PremiumHero(prices[Products.PREMIUM], waitedLong, pulse) { buy(Products.PREMIUM) }
                    Spacer(Modifier.height(18.dp))
                    PlanTable()
                    Spacer(Modifier.height(22.dp))
                    Text("OTHER OPTIONS", style = MaterialTheme.typography.labelSmall, color = C.Faint, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    SmallOffer("5 Deep Reports + 5 shares", "No ads until they run out · share 5 times", prices[Products.REPORT_PACK_5], waitedLong) { buy(Products.REPORT_PACK_5) }
                    Spacer(Modifier.height(8.dp))
                    if (!prefs.removeAds) SmallOffer("Remove Ads", "Ads only. Pro modes, reports and sharing stay locked.", prices[Products.REMOVE_ADS], waitedLong) { buy(Products.REMOVE_ADS) }
                    else Text("Ads are removed on this device ✓", style = MaterialTheme.typography.bodyMedium, color = C.Mint)
                }
                Spacer(Modifier.height(16.dp))
                Text("One-time purchases through ${BuildConfig.STORE_NAME}. No subscription. Purchases are linked to your store account and can be restored on a new phone.",
                    style = MaterialTheme.typography.bodySmall, color = C.Faint, textAlign = TextAlign.Center)
                Spacer(Modifier.height(24.dp))
            }
            if (!prefs.premium) {
                val price = prices[Products.PREMIUM]
                Column(
                    Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color.Transparent, C.Bg))).navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    BigButton(
                        if (price != null) "Get Premium · $price" else "Get Premium",
                        Modifier.fillMaxWidth().scale(pulse), Icons.Rounded.WorkspacePremium, brush = C.GoldBrush, textColor = GoldInk,
                    ) { buy(Products.PREMIUM) }
                    Spacer(Modifier.height(6.dp))
                    Text("One payment. Everything unlocked for life.", style = MaterialTheme.typography.bodySmall, color = C.Muted)
                }
            }
        }
    }
}

@Composable
private fun PremiumHero(price: String?, waitedLong: Boolean, pulse: Float, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF4A3500), Color(0xFF1A1440), Color(0xFF0B2A8F))))
            .border(2.dp, C.GoldBrush, RoundedCornerShape(28.dp))
            .clickable(onClick = onClick).padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Pill("BEST VALUE", C.Gold, Icons.Rounded.Star)
        Spacer(Modifier.height(10.dp))
        Text("Premium Lifetime", style = MaterialTheme.typography.headlineSmall, color = C.Text)
        Text("Everything in the app, for life", style = MaterialTheme.typography.bodyMedium, color = C.Muted)
        Spacer(Modifier.height(14.dp))
        PriceTag(price, waitedLong, big = true)
        Text("one-time payment", style = MaterialTheme.typography.labelMedium, color = C.Gold)
        Spacer(Modifier.height(16.dp))
        BigButton("Unlock Premium", Modifier.fillMaxWidth().scale(pulse), Icons.Rounded.LockOpen, brush = C.GoldBrush, textColor = GoldInk, onClick = onClick)
        Spacer(Modifier.height(10.dp))
        Text("Includes Remove Ads, so you never need to buy both.", style = MaterialTheme.typography.bodySmall, color = C.Ice, textAlign = TextAlign.Center)
    }
}

@Composable
private fun PlanTable() {
    Glass(Modifier.fillMaxWidth(), padding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("What you get", style = MaterialTheme.typography.titleSmall, color = C.Text, modifier = Modifier.weight(1f))
            Text("Free", style = MaterialTheme.typography.labelMedium, color = C.Muted, textAlign = TextAlign.Center, modifier = Modifier.width(64.dp))
            Text("Premium", style = MaterialTheme.typography.labelMedium, color = C.Gold, textAlign = TextAlign.Center, modifier = Modifier.width(72.dp))
        }
        Spacer(Modifier.height(6.dp))
        planRows.forEach { row ->
            Row(Modifier.padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(row.icon, null, tint = C.Gold, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text(row.label, style = MaterialTheme.typography.bodySmall, color = C.Text, modifier = Modifier.weight(1f))
                PlanCell(row.free, Modifier.width(64.dp), premium = false)
                PlanCell(row.premium, Modifier.width(72.dp), premium = true)
            }
        }
    }
}

@Composable
private fun PlanCell(value: String?, modifier: Modifier, premium: Boolean) {
    Box(modifier, contentAlignment = Alignment.Center) {
        when (value) {
            null -> Icon(Icons.Rounded.Close, null, tint = C.Faint, modifier = Modifier.size(18.dp))
            "✓" -> Box(Modifier.size(24.dp).clip(CircleShape).background(if (premium) C.GoldBrush else C.MintBrush), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Check, null, tint = GoldInk, modifier = Modifier.size(16.dp))
            }
            else -> Text(value, style = MaterialTheme.typography.labelSmall, color = C.Muted, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun SmallOffer(title: String, sub: String, price: String?, waitedLong: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(C.Surface)
            .border(1.dp, C.Stroke, RoundedCornerShape(18.dp)).clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = C.Text)
            Text(sub, style = MaterialTheme.typography.bodySmall, color = C.Faint)
        }
        Spacer(Modifier.width(10.dp))
        PriceTag(price, waitedLong, big = false)
    }
}

/** Shows the store's real price, a small loader while it loads, or a note if the store never answered. */
@Composable
private fun PriceTag(price: String?, waitedLong: Boolean, big: Boolean) {
    when {
        price != null -> Text(
            price,
            style = if (big) MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold) else MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
            color = if (big) C.Gold else C.Text,
        )
        !waitedLong -> Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(Modifier.size(if (big) 22.dp else 14.dp), color = C.Gold, strokeWidth = 2.dp)
            Spacer(Modifier.width(8.dp))
            Text("Loading price", style = MaterialTheme.typography.bodySmall, color = C.Muted)
        }
        else -> Text("Price unavailable", style = MaterialTheme.typography.bodySmall, color = C.Faint)
    }
}
