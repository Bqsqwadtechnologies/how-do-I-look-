package com.bqsqwad.howdoilook.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.bqsqwad.howdoilook.AppViewModel
import com.bqsqwad.howdoilook.ui.components.Aurora
import com.bqsqwad.howdoilook.ui.rate
import com.bqsqwad.howdoilook.ui.theme.C

private val tabs = listOf(
    Triple("Home", Icons.Rounded.Home, Icons.Rounded.Home),
    Triple("Studio", Icons.Rounded.AutoAwesome, Icons.Rounded.AutoAwesome),
    Triple("", Icons.Rounded.CameraAlt, Icons.Rounded.CameraAlt),
    Triple("Lookbook", Icons.Rounded.Collections, Icons.Rounded.Collections),
    Triple("Me", Icons.Rounded.Person, Icons.Rounded.Person),
)

@Composable
fun MainShell(vm: AppViewModel, nav: NavHostController, tab: Int, onTab: (Int) -> Unit) {
    Aurora {
        AnimatedContent(tab, Modifier.fillMaxSize(), transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(160)) }, label = "tab") { t ->
            when (t) {
                0 -> HomeTab(vm, nav, onTab)
                1 -> StudioTab(vm, nav)
                3 -> LookbookTab(vm, nav)
                else -> ProfileTab(vm, nav)
            }
        }
        BottomBar(tab, Modifier.align(Alignment.BottomCenter)) { i -> if (i == 2) nav.rate() else onTab(i) }
    }
}

@Composable
private fun BottomBar(sel: Int, modifier: Modifier, onSel: (Int) -> Unit) {
    Box(modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp), contentAlignment = Alignment.BottomCenter) {
        Row(
            Modifier.fillMaxWidth().height(68.dp).shadow(24.dp, RoundedCornerShape(26.dp), ambientColor = C.Royal, spotColor = C.Royal)
                .clip(RoundedCornerShape(26.dp)).background(Brush.verticalGradient(listOf(Color(0xF0101E52), Color(0xF5081236))))
                .border(1.dp, Brush.verticalGradient(listOf(Color(0x40FFFFFF), Color(0x10FFFFFF))), RoundedCornerShape(26.dp)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEachIndexed { i, (label, icon, _) ->
                if (i == 2) Spacer(Modifier.weight(1f)) else TabItem(label, icon, sel == i, Modifier.weight(1f)) { onSel(i) }
            }
        }
        val pulse = rememberInfiniteTransition(label = "fab")
        val s by pulse.animateFloat(1f, 1.07f, infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "s")
        Box(
            Modifier.offset(y = (-22).dp).size(70.dp).scale(s).shadow(20.dp, CircleShape, spotColor = C.Sky)
                .clip(CircleShape).background(Brush.linearGradient(listOf(C.Sky, C.Royal)))
                .border(3.dp, Brush.linearGradient(listOf(C.Gold, C.Ice)), CircleShape)
                .clickable { onSel(2) },
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Rounded.CameraAlt, "Rate my look", tint = Color.White, modifier = Modifier.size(32.dp)) }
    }
}

@Composable
private fun TabItem(label: String, icon: ImageVector, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val c by animateColorAsState(if (selected) C.Text else C.Faint, label = "c")
    Column(modifier.fillMaxHeight().clip(RoundedCornerShape(20.dp)).clickable(onClick = onClick), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(Modifier.clip(RoundedCornerShape(50)).background(if (selected) C.Royal.copy(alpha = 0.35f) else Color.Transparent).padding(horizontal = 14.dp, vertical = 4.dp)) {
            Icon(icon, label, tint = c, modifier = Modifier.size(22.dp))
        }
        Text(label, style = MaterialTheme.typography.labelMedium, color = c)
    }
}
