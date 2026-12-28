package com.bqsqwad.howdoilook.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.bqsqwad.howdoilook.AppViewModel
import com.bqsqwad.howdoilook.data.Look
import com.bqsqwad.howdoilook.ui.components.*
import com.bqsqwad.howdoilook.ui.rate
import com.bqsqwad.howdoilook.ui.theme.C

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompareScreen(vm: AppViewModel, nav: NavHostController, preset: Pair<String, String>? = null) {
    val looks by vm.looks.collectAsStateWithLifecycle()
    var a by remember { mutableStateOf(preset?.first ?: looks.getOrNull(0)?.id) }
    var b by remember { mutableStateOf(preset?.second ?: looks.getOrNull(1)?.id) }
    var picking by remember { mutableIntStateOf(0) }
    val la = looks.firstOrNull { it.id == a }; val lb = looks.firstOrNull { it.id == b }
    LaunchedEffect(la, lb) { if (la != null && lb != null) vm.compared() }
    Aurora {
        Column(Modifier.fillMaxSize()) {
            TopBar("Compare looks", { nav.popBackStack() })
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
                Text("Which look wins?", style = MaterialTheme.typography.headlineLarge, color = C.Text)
                Text("Pick two looks and we'll show you the winner, area by area.", style = MaterialTheme.typography.bodyMedium, color = C.Muted)
                Spacer(Modifier.height(18.dp))
                if (looks.size < 2) {
                    Glass(Modifier.fillMaxWidth(), padding = 24.dp) {
                        Text("Rate at least two looks to compare them.", style = MaterialTheme.typography.titleMedium, color = C.Text)
                        Spacer(Modifier.height(14.dp))
                        BigButton("Rate a look", icon = Icons.Rounded.CameraAlt) { nav.rate() }
                    }
                    return@Column
                }
                val win = if (la != null && lb != null && la.overall != lb.overall) (if (la.overall > lb.overall) 1 else 2) else 0
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Slot(la, win == 1, Modifier.weight(1f)) { picking = 1 }
                    Slot(lb, win == 2, Modifier.weight(1f)) { picking = 2 }
                }
                if (la != null && lb != null) {
                    Spacer(Modifier.height(16.dp))
                    val w = if (win == 2) lb else la
                    Glass(Modifier.fillMaxWidth(), fill = C.GoldBrush, padding = 16.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.EmojiEvents, null, tint = Color(0xFF3A2500), modifier = Modifier.size(34.dp))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(if (la.overall == lb.overall) "It's a tie — both are winners!" else "Look ${win} wins with ${String.format("%.1f", w.overall)}", style = MaterialTheme.typography.titleMedium, color = Color(0xFF3A2500))
                                Text(if (win == 0) "Same score — pick the one that feels most like you 💙" else "\"${w.vibe}\" takes the crown 👑", style = MaterialTheme.typography.bodySmall, color = Color(0xFF3A2500))
                            }
                        }
                    }
                    SectionTitle("Head to head")
                    Glass(Modifier.fillMaxWidth()) {
                        la.scores.keys.forEach { k ->
                            val va = la.scores[k] ?: 0; val vb = lb.scores[k] ?: 0
                            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("$va", style = MaterialTheme.typography.titleMedium, color = if (va >= vb) C.Mint else C.Muted, modifier = Modifier.width(40.dp))
                                Text(k, style = MaterialTheme.typography.bodyMedium, color = C.Text, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                                Text("$vb", style = MaterialTheme.typography.titleMedium, color = if (vb >= va) C.Mint else C.Muted, textAlign = TextAlign.End, modifier = Modifier.width(40.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Both looks are great — the winner just edges ahead on the day. 💙", style = MaterialTheme.typography.bodySmall, color = C.Faint, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
                Spacer(Modifier.height(40.dp))
            }
        }
    }
    if (picking != 0) ModalBottomSheet({ picking = 0 }, containerColor = C.Bg2) {
        Text("Choose look $picking", style = MaterialTheme.typography.titleLarge, color = C.Text, modifier = Modifier.padding(horizontal = 20.dp))
        LazyVerticalGrid(GridCells.Fixed(3), Modifier.heightIn(max = 520.dp), contentPadding = PaddingValues(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(looks, key = { it.id }) { l -> LookThumb(l) { if (picking == 1) a = l.id else b = l.id; picking = 0 } }
        }
    }
}

@Composable
private fun Slot(l: Look?, winner: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(modifier.aspectRatio(0.72f).clip(RoundedCornerShape(24.dp)).border(if (winner) 3.dp else 1.dp, if (winner) C.GoldBrush else Brush.linearGradient(listOf(C.Stroke, C.Stroke)), RoundedCornerShape(24.dp)).clickable(onClick = onClick)) {
        if (l == null) Box(Modifier.fillMaxSize().background(C.Surface), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.AddPhotoAlternate, null, tint = C.Muted, modifier = Modifier.size(40.dp)) }
        else {
            Photo(l.photo, Modifier.fillMaxSize())
            Box(Modifier.matchParentSize().background(Brush.verticalGradient(0.5f to Color.Transparent, 1f to Color(0xEE050B24))))
            if (winner) Box(Modifier.align(Alignment.TopCenter).padding(10.dp).size(40.dp).clip(CircleShape).background(C.GoldBrush), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.EmojiEvents, null, tint = Color(0xFF3A2500)) }
            Column(Modifier.align(Alignment.BottomStart).padding(12.dp)) {
                Text(String.format("%.1f", l.overall), style = MaterialTheme.typography.headlineMedium, color = Color.White)
                Text(l.modeEnum.title, style = MaterialTheme.typography.labelMedium, color = C.Ice)
            }
            Text("Change", style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.align(Alignment.TopEnd).padding(10.dp).clip(RoundedCornerShape(50)).background(Color(0x88000000)).padding(horizontal = 8.dp, vertical = 3.dp))
        }
    }
}
