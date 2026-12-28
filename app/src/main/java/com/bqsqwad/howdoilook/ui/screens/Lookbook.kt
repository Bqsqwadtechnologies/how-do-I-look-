package com.bqsqwad.howdoilook.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.bqsqwad.howdoilook.AppViewModel
import com.bqsqwad.howdoilook.ads.BannerAd
import com.bqsqwad.howdoilook.ui.components.*
import com.bqsqwad.howdoilook.ui.rate
import com.bqsqwad.howdoilook.ui.theme.C

@Composable
fun LookbookTab(vm: AppViewModel, nav: NavHostController) {
    val looks by vm.looks.collectAsStateWithLifecycle()
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    var filter by remember { mutableStateOf("All") }
    val modes = looks.map { it.modeEnum.title }.distinct()
    val filters = listOf("All", "Favourites", "Best") + modes
    val shown = when (filter) {
        "All" -> looks
        "Favourites" -> looks.filter { it.favorite }
        "Best" -> looks.sortedByDescending { it.overall }
        else -> looks.filter { it.modeEnum.title == filter }
    }
    LazyVerticalGrid(
        GridCells.Fixed(2), Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 130.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(2) }) {
            Column {
                Text("Lookbook", style = MaterialTheme.typography.headlineLarge, color = C.Text)
                Text("${looks.size} looks saved privately on this phone", style = MaterialTheme.typography.bodyMedium, color = C.Muted)
                Spacer(Modifier.height(14.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filters) { f ->
                        val sel = f == filter
                        Text(f, style = MaterialTheme.typography.labelLarge, color = if (sel) Color.White else C.Muted,
                            modifier = Modifier.clip(RoundedCornerShape(50)).background(if (sel) C.Primary else Brush.linearGradient(listOf(C.Surface, C.Surface)))
                                .border(1.dp, if (sel) Color.Transparent else C.Stroke, RoundedCornerShape(50)).clickable { filter = f }.padding(horizontal = 14.dp, vertical = 8.dp))
                    }
                }
                if (prefs?.adFree == false && looks.isNotEmpty()) { Spacer(Modifier.height(12.dp)); BannerAd() }
            }
        }
        if (shown.isEmpty()) item(span = { GridItemSpan(2) }) {
            Glass(Modifier.fillMaxWidth().padding(top = 30.dp), padding = 28.dp) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(80.dp).clip(CircleShape).background(C.Royal.copy(alpha = 0.3f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Collections, null, tint = C.Ice, modifier = Modifier.size(38.dp))
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(if (filter == "Favourites") "No favourites yet" else "Your lookbook is waiting", style = MaterialTheme.typography.headlineSmall, color = C.Text)
                    Spacer(Modifier.height(6.dp))
                    Text("Every look you rate is saved here so you can track your glow-up.", style = MaterialTheme.typography.bodyMedium, color = C.Muted, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(16.dp))
                    BigButton("Rate my first look", icon = Icons.Rounded.CameraAlt) { nav.rate() }
                }
            }
        }
        items(shown, key = { it.id }) { l -> LookThumb(l) { nav.navigate("result/${l.id}") } }
    }
}
