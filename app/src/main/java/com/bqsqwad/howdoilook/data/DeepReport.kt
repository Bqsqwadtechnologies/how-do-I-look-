package com.bqsqwad.howdoilook.data

import android.graphics.Color as AColor

/** The premium "Deep Style Report": a detailed, personal, always-positive breakdown. */
object DeepReport {

    data class AreaInsight(val area: String, val score: Int, val headline: String, val seen: String, val proMove: String)
    data class Occasion(val name: String, val score: Int)
    data class Report(
        val summary: String,
        val areas: List<AreaInsight>,
        val occasions: List<Occasion>,
        val pairColors: List<Pair<Int, String>>,
        val plan: List<String>,
        val strengths: List<String>,
    )

    private fun band(s: Int) = when { s >= 90 -> 0; s >= 80 -> 1; else -> 2 }

    private val headlines = mapOf(
        Areas.LIGHT to listOf("Studio-quality light", "Beautifully lit", "Good light, easy glow-up"),
        Areas.SHARP to listOf("Crystal clear", "Nice and crisp", "Clear enough, can be sharper"),
        Areas.COLOR to listOf("Masterful colour harmony", "Colours work well together", "Colours with potential"),
        Areas.FRAME to listOf("Perfectly framed", "Well composed", "Good start on framing"),
        Areas.CONFIDENCE to listOf("Radiating confidence", "Warm and assured", "Quiet confidence"),
        Areas.STYLE to listOf("Spot-on for the occasion", "Stylish choice", "Solid style base"),
    )
    private val seen = mapOf(
        Areas.LIGHT to listOf("Light falls evenly across you with soft shadows — exactly what photographers aim for.", "Your light is flattering; a touch more softness would make your skin glow even more.", "The light is a little uneven. A window in front of you will transform this."),
        Areas.SHARP to listOf("Details are crisp, from fabric texture to your features.", "The photo is clear with good detail in the important areas.", "A little softness shows — likely a smudged lens or a slight movement."),
        Areas.COLOR to listOf("Your colours sit together like a curated palette.", "Your colours complement each other nicely.", "There's lots going on colour-wise; anchoring with one neutral will calm it."),
        Areas.FRAME to listOf("You're positioned like a magazine cover — balanced and intentional.", "Good balance in the frame with you as the clear focus.", "A small step back or a more centred position will lift the whole shot."),
        Areas.CONFIDENCE to listOf("Your expression is open and magnetic — it pulls people in.", "You look relaxed and approachable.", "You look calm; a soft smile with your eyes will add sparkle."),
        Areas.STYLE to listOf("Your look fits the mood perfectly, with thoughtful details.", "You've chosen pieces that suit the vibe well.", "Great base — one statement piece would make it unforgettable."),
    )
    private val moves = mapOf(
        Areas.LIGHT to "Shoot facing a window 1–2 hours before sunset for a natural, golden glow.",
        Areas.SHARP to "Clean the lens, use the back camera, and tap to focus on your eyes.",
        Areas.COLOR to "Use the 60-30-10 rule and borrow colours from your personal palette in Studio.",
        Areas.FRAME to "Eyes in the top third, body angled 30°, a little space above your head.",
        Areas.CONFIDENCE to "Exhale, drop your shoulders, think of something that makes you laugh — then shoot.",
        Areas.STYLE to "Add one hero accessory and make sure everything is pressed and fitted.",
    )

    fun of(look: Look): Report {
        val s = look.scores
        val areas = Areas.all.mapNotNull { a ->
            val v = s[a] ?: return@mapNotNull null
            AreaInsight(a, v, headlines.getValue(a)[band(v)], seen.getValue(a)[band(v)], moves.getValue(a))
        }
        val c = s[Areas.CONFIDENCE] ?: 80; val st = s[Areas.STYLE] ?: 80; val col = s[Areas.COLOR] ?: 80; val l = s[Areas.LIGHT] ?: 80
        fun mix(vararg v: Int) = (v.average()).toInt().coerceIn(65, 98)
        val occasions = listOf(
            Occasion("Date night", mix(c, c, col, st)),
            Occasion("Job interview", mix(st, l, c)),
            Occasion("Party", mix(col, col, c, st)),
            Occasion("Wedding / Owambe", mix(st, st, col)),
            Occasion("Social media post", mix(l, l, s[Areas.FRAME] ?: 80, c)),
            Occasion("Everyday", mix(st, c, l, 90)),
        ).sortedByDescending { it.score }

        val base = look.palette.firstOrNull { val h = FloatArray(3); AColor.colorToHSV(it, h); h[1] > 0.2f } ?: look.palette.firstOrNull() ?: AColor.rgb(30, 91, 255)
        val hsv = FloatArray(3).also { AColor.colorToHSV(base, it) }
        fun rot(d: Float, sat: Float = 0.55f, v: Float = 0.8f) = AColor.HSVToColor(floatArrayOf((hsv[0] + d + 360f) % 360f, sat, v))
        val pairColors = listOf(
            rot(180f) to "Complementary — makes your look pop",
            rot(30f) to "Analogous — smooth and harmonious",
            rot(120f, 0.45f) to "Triadic — playful and bold",
            AColor.rgb(28, 46, 90) to "Navy — an elegant neutral anchor",
            AColor.rgb(245, 238, 225) to "Cream — soft and luxurious",
        )
        val sorted = look.scores.entries.sortedBy { it.value }
        val plan = listOf(
            "Day 1 — Find your best light at home and take a test selfie there.",
            "Day 2 — ${moves.getValue(sorted[0].key)}",
            "Day 3 — Try one colour from your pairing palette near your face.",
            "Day 4 — ${moves.getValue(sorted.getOrElse(1) { sorted[0] }.key)}",
            "Day 5 — Refresh your grooming: nails, brows, hairline, lips.",
            "Day 6 — Plan tomorrow's outfit tonight, pressed and ready.",
            "Day 7 — Re-rate the same mode and watch your score climb!",
        )
        val strengths = look.scores.entries.sortedByDescending { it.value }.take(2).map { it.key }
        val summary = "Your strongest areas are ${strengths[0].lowercase()} and ${strengths.getOrElse(1) { strengths[0] }.lowercase()}. " +
            "You already have a ${look.vibe.lowercase()} quality — a couple of small tweaks to ${sorted[0].key.lowercase()} will take you from great to unforgettable."
        return Report(summary, areas, occasions, pairColors, plan, strengths)
    }
}
