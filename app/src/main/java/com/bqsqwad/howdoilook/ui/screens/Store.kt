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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.bqsqwad.howdoilook.AppViewModel
import com.bqsqwad.howdoilook.R
import com.bqsqwad.howdoilook.billing.Products
import com.bqsqwad.howdoilook.ui.activity
import com.bqsqwad.howdoilook.ui.components.*
import com.bqsqwad.howdoilook.ui.theme.C

@Composable
fun StoreScreen(vm: AppViewModel, nav: NavHostController) {
    val p by vm.prefs.collectAsStateWithLifecycle()
    val prices by vm.prices.collectAsStateWithLifecycle()
    val prefs = p ?: return
    val ctx = LocalContext.current
    fun price(id: String) = prices[id] ?: Products.fallbackPrices.getValue(id)
    fun buy(id: String) { ctx.activity()?.let { vm.buy(it, id) } }
    val t = rememberInfiniteTransition(label = "st")
    val r by t.animateFloat(0f, 360f, infiniteRepeatable(tween(12000, easing = LinearEasing)), label = "r")
    Aurora {
        Column(Modifier.fillMaxSize()) {
            TopBar("", { nav.popBackStack() }) { Text("Restore", color = C.Sky, style = MaterialTheme.typography.labelLarge, modifier = Modifier.clickable { vm.restore() }.padding(10.dp)) }
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.Center) {
                    Box(Modifier.size(170.dp).rotate(r).border(3.dp, Brush.sweepGradient(listOf(C.Gold, Color.Transparent, C.Sky, Color.Transparent, C.Gold)), CircleShape))
                    Image(painterResource(R.drawable.emblem), null, modifier = Modifier.size(120.dp))
                }
                Spacer(Modifier.height(10.dp))
                GradientText("How Do I Look? Premium", C.GoldBrush, MaterialTheme.typography.headlineLarge, align = TextAlign.Center)
                Text("Your personal stylist, unlocked forever.", style = MaterialTheme.typography.bodyLarge, color = C.Muted, textAlign = TextAlign.Center)
                Spacer(Modifier.height(18.dp))
                Glass(Modifier.fillMaxWidth()) {
                    listOf(
                        Icons.Rounded.Block to "No ads, ever",
                        Icons.Rounded.AutoAwesome to "All Pro modes: Date Night, Wedding, Owambe, Streetwear",
                        Icons.Rounded.Insights to "Unlimited Deep Style Reports",
                        Icons.Rounded.CalendarMonth to "7-day glow-up plan on every look",
                        Icons.Rounded.Palette to "Perfect colour pairings for each outfit",
                        Icons.Rounded.Favorite to "Support an independent studio 💙",
                    ).forEach { (i, s) -> BulletRow(i, C.Gold, s) }
                }
                Spacer(Modifier.height(16.dp))
                if (prefs.premium) {
                    Glass(Modifier.fillMaxWidth(), fill = C.GoldBrush) {
                        Text("Premium is active. Thank you for supporting us! 👑", style = MaterialTheme.typography.titleMedium, color = Color(0xFF3A2500), textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    }
                } else {
                    Offer("Premium Lifetime", "One payment. Everything, forever.", price(Products.PREMIUM), true) { buy(Products.PREMIUM) }
                    Spacer(Modifier.height(10.dp))
                    Offer("5 Deep Reports", "Use them on any look", price(Products.REPORT_PACK_5), false) { buy(Products.REPORT_PACK_5) }
                    Spacer(Modifier.height(10.dp))
                    if (!prefs.removeAds) Offer("Remove Ads", "Keep the free plan, lose the ads", price(Products.REMOVE_ADS), false) { buy(Products.REMOVE_ADS) }
                    else Text("Ads are removed on this device ✓", style = MaterialTheme.typography.bodyMedium, color = C.Mint)
                }
                Spacer(Modifier.height(16.dp))
                Text("One-time purchases through ${com.bqsqwad.howdoilook.BuildConfig.STORE_NAME}. No subscription. Purchases are linked to your store account and can be restored on a new phone.",
                    style = MaterialTheme.typography.bodySmall, color = C.Faint, textAlign = TextAlign.Center)
                Spacer(Modifier.height(40.dp))
            }
        }
    }
}

@Composable
private fun Offer(title: String, sub: String, price: String, hero: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
            .background(if (hero) Brush.linearGradient(listOf(Color(0xFF3A2A00), Color(0xFF0B2A8F))) else Brush.linearGradient(listOf(C.Surface, C.Surface)))
            .border(if (hero) 2.dp else 1.dp, if (hero) C.GoldBrush else Brush.linearGradient(listOf(C.Stroke, C.Stroke)), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick).padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            if (hero) { Pill("BEST VALUE", C.Gold); Spacer(Modifier.height(6.dp)) }
            Text(title, style = MaterialTheme.typography.titleLarge, color = C.Text)
            Text(sub, style = MaterialTheme.typography.bodySmall, color = C.Muted)
        }
        Box(Modifier.clip(RoundedCornerShape(50)).background(if (hero) C.GoldBrush else C.Primary).padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text(price, style = MaterialTheme.typography.labelLarge, color = if (hero) Color(0xFF3A2500) else Color.White)
        }
    }
}
