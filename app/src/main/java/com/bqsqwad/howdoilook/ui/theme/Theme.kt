package com.bqsqwad.howdoilook.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.bqsqwad.howdoilook.R

/** Royal-blue palette taken from the How Do I Look? logo, with a gold crown accent. */
object C {
    val Bg = Color(0xFF050B24)
    val Bg2 = Color(0xFF0A1640)
    val Bg3 = Color(0xFF0F2160)
    val Surface = Color(0x14FFFFFF)
    val Surface2 = Color(0x22FFFFFF)
    val Stroke = Color(0x26FFFFFF)
    val Royal = Color(0xFF1E5BFF)
    val Sky = Color(0xFF3FA2FF)
    val Ice = Color(0xFF9FD8FF)
    val Gold = Color(0xFFFFC94D)
    val Amber = Color(0xFFFFA63D)
    val Rose = Color(0xFFFF6FA8)
    val Mint = Color(0xFF2EE6A6)
    val Lilac = Color(0xFFB18CFF)
    val Text = Color(0xFFF4F7FF)
    val Muted = Color(0xFFA7B4DA)
    val Faint = Color(0xFF6B78A6)
    val Primary = Brush.linearGradient(listOf(Royal, Sky))
    val PrimaryV = Brush.verticalGradient(listOf(Sky, Royal))
    val GoldBrush = Brush.linearGradient(listOf(Color(0xFFFFE6A0), Amber))
    val RoseBrush = Brush.linearGradient(listOf(Rose, Lilac))
    val MintBrush = Brush.linearGradient(listOf(Mint, Sky))
}

val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold),
    Font(R.font.poppins_extrabold, FontWeight.ExtraBold),
)

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
/** Elegant serif for editorial headlines (variable Playfair Display). */
val Playfair = FontFamily(
    Font(R.font.playfair, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
    Font(R.font.playfair, FontWeight.ExtraBold, variationSettings = FontVariation.Settings(FontVariation.weight(800))),
    Font(R.font.playfair, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
)

private fun t(size: Int, w: FontWeight, lh: Int = (size * 1.4).toInt(), ls: Double = 0.0, f: FontFamily = Poppins) =
    TextStyle(fontFamily = f, fontSize = size.sp, fontWeight = w, lineHeight = lh.sp, letterSpacing = ls.sp)

val AppTypography = Typography(
    displayLarge = t(56, FontWeight.ExtraBold, 60, -1.5, Playfair),
    displayMedium = t(42, FontWeight.ExtraBold, 48, -1.0, Playfair),
    displaySmall = t(34, FontWeight.Bold, 40, -0.5, Playfair),
    headlineLarge = t(30, FontWeight.Bold, 38, -0.4, Playfair),
    headlineMedium = t(24, FontWeight.Bold, 31, -0.2, Playfair),
    headlineSmall = t(20, FontWeight.Bold, 27, 0.0, Playfair),
    titleLarge = t(19, FontWeight.SemiBold, 26),
    titleMedium = t(16, FontWeight.SemiBold, 22),
    titleSmall = t(14, FontWeight.SemiBold, 20),
    bodyLarge = t(16, FontWeight.Normal, 24),
    bodyMedium = t(14, FontWeight.Normal, 21),
    bodySmall = t(12, FontWeight.Normal, 17),
    labelLarge = t(15, FontWeight.SemiBold, 20, 0.2),
    labelMedium = t(12, FontWeight.SemiBold, 16, 0.5),
    labelSmall = t(10, FontWeight.Bold, 14, 1.4),
)

@Composable
fun HdilTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = C.Royal, secondary = C.Sky, tertiary = C.Gold,
            background = C.Bg, surface = C.Bg2, onPrimary = Color.White,
            onBackground = C.Text, onSurface = C.Text, onSurfaceVariant = C.Muted,
            surfaceVariant = C.Surface, outline = C.Stroke, surfaceContainerHigh = C.Bg3,
        ),
        typography = AppTypography,
        content = content,
    )
}
