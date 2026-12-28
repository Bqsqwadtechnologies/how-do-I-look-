package com.bqsqwad.howdoilook.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*

enum class Mode(
    val title: String,
    val blurb: String,
    val icon: ImageVector,
    val accent: Color,
    val pro: Boolean = false,
    val person: Boolean = true,
) {
    SELFIE("Selfie", "Face, light & confidence", Icons.Rounded.Face, Color(0xFF3FA2FF)),
    OUTFIT("Outfit", "Full look & colour harmony", Icons.Rounded.Checkroom, Color(0xFF7C8CFF)),
    HAIR("Hair", "Shape, shine & frame", Icons.Rounded.ContentCut, Color(0xFFFF8FB8)),
    MAKEUP("Makeup", "Balance, glow & finish", Icons.Rounded.Brush, Color(0xFFFF6FA8)),
    GROOMING("Grooming", "Beard, skin & neatness", Icons.Rounded.Spa, Color(0xFF2EE6A6)),
    CASUAL("Casual", "Everyday ease & comfort", Icons.Rounded.WbSunny, Color(0xFFFFC94D)),
    FORMAL("Formal", "Sharp, polished, tailored", Icons.Rounded.BusinessCenter, Color(0xFF9FD8FF)),
    INTERVIEW("Interview", "Trustworthy & professional", Icons.Rounded.Work, Color(0xFF5CC8FF)),
    DATE_NIGHT("Date Night", "Charm, warmth & allure", Icons.Rounded.Favorite, Color(0xFFFF5D7A), pro = true),
    PARTY("Party", "Bold, fun & photo-ready", Icons.Rounded.Celebration, Color(0xFFB18CFF)),
    WEDDING("Wedding Guest", "Elegant & occasion-perfect", Icons.Rounded.Diamond, Color(0xFFFFE6A0), pro = true),
    TRADITIONAL("Traditional / Owambe", "Native wear, gele & agbada", Icons.Rounded.AutoAwesome, Color(0xFFFFA63D), pro = true),
    STREET("Streetwear", "Drip, layers & attitude", Icons.Rounded.Bolt, Color(0xFF00E0FF), pro = true),
    GYM("Gym & Sport", "Fit, fresh & energetic", Icons.Rounded.FitnessCenter, Color(0xFF2EE6A6)),
    ;

    companion object {
        fun of(name: String) = entries.firstOrNull { it.name == name } ?: SELFIE
    }
}

/** The six areas every look is scored on (0–100, always encouraging). */
object Areas {
    const val LIGHT = "Lighting"
    const val SHARP = "Clarity"
    const val COLOR = "Colour harmony"
    const val FRAME = "Framing & pose"
    const val CONFIDENCE = "Confidence"
    const val STYLE = "Style match"
    val all = listOf(LIGHT, SHARP, COLOR, FRAME, CONFIDENCE, STYLE)
}

data class Look(
    val id: String,
    val mode: String,
    val photo: String,
    val createdAt: Long,
    val overall: Float,
    val scores: Map<String, Int>,
    val vibe: String,
    val compliments: List<String>,
    val tips: List<String>,
    val palette: List<Int>,
    val labels: List<String>,
    val faces: Int,
    val smile: Float,
    val favorite: Boolean = false,
    val deep: Boolean = false,
    val note: String = "",
) {
    val modeEnum get() = Mode.of(mode)
}

data class Prefs(
    val onboarded: Boolean = false,
    val name: String = "",
    val premium: Boolean = false,
    val removeAds: Boolean = false,
    val reportCredits: Int = 0,
    /** Shares bought with a Deep Report (1) or the 5-pack (5). Premium shares without limit. */
    val shareCredits: Int = 0,
    val streak: Int = 0,
    val lastDay: Long = 0,
    val ratingsTotal: Int = 0,
    val styleType: String = "",
    val undertone: String = "",
    val reminders: Boolean = true,
    val challengeDays: Set<Long> = emptySet(),
    val proTrials: Set<String> = emptySet(),
    val rated: Boolean = false,
) {
    /** A Deep Report or 5-pack still has reports or shares left. */
    val packActive get() = reportCredits > 0 || shareCredits > 0
    /** No ads and no video before rating: Premium, Remove Ads, or an active pack. */
    val adFree get() = premium || removeAds || packActive
    val canShare get() = premium || shareCredits > 0
}
