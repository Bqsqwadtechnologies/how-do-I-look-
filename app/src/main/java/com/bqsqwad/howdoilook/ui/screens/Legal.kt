package com.bqsqwad.howdoilook.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bqsqwad.howdoilook.ui.components.Aurora
import com.bqsqwad.howdoilook.ui.components.Glass
import com.bqsqwad.howdoilook.ui.components.TopBar
import com.bqsqwad.howdoilook.ui.theme.C

private val privacy = listOf(
    "Your photos stay on your phone" to "How Do I Look? analyses photos entirely on your device using on-device machine learning. Photos are never uploaded to us or anyone else. They are stored privately inside the app until you delete them.",
    "No account" to "There is no sign-up or login. We don't collect your name, email or contacts. The optional first name you enter stays on your device.",
    "Advertising" to "The free version shows ads from Google AdMob. AdMob may use your device's advertising ID and collect usage data to show and measure ads, with your consent where the law requires it. You can change your choice in Me → Ad privacy choices, or remove ads with a purchase.",
    "Purchases" to "Payments are processed by Google Play or the Amazon Appstore. We never see your card details.",
    "Sharing" to "Sharing is a Premium feature. A share card is only created when you tap Share, and you choose whether it includes your photo.",
    "Children" to "The app is intended for people aged 13 and over.",
    "Delete your data" to "Me → Delete all my data removes every look, photo and progress record from your phone. Uninstalling the app also removes everything.",
    "Contact" to "$SUPPORT_EMAIL\nFull policy: $PRIVACY_URL",
)

private val terms = listOf(
    "For fun & inspiration" to "Ratings, vibes and tips are generated automatically for entertainment and style inspiration only. They are not professional, medical or psychological advice and are not a measure of anyone's worth or attractiveness.",
    "Your content" to "Only use photos of yourself, or of people who have given permission. Don't upload content that is illegal, hateful or sexual.",
    "Purchases" to "Premium Lifetime and Remove Ads are one-time purchases tied to your store account. Report credits are used once each. Refunds follow Google Play or Amazon Appstore policies.",
    "Availability" to "We work hard to keep the app running smoothly, but features may change over time.",
    "Ownership" to "The app, its design and content are © BQ Sqwad Technologies. All rights reserved.",
)

@Composable
fun LegalScreen(kind: String, onBack: () -> Unit) {
    val items = if (kind == "terms") terms else privacy
    Aurora {
        Column(Modifier.fillMaxSize()) {
            TopBar(if (kind == "terms") "Terms of Use" else "Privacy Policy", onBack)
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
                items.forEach { (h, b) ->
                    Glass(Modifier.fillMaxWidth().padding(bottom = 10.dp), padding = 16.dp) {
                        Text(h, style = MaterialTheme.typography.titleMedium, color = C.Text)
                        Spacer(Modifier.height(6.dp))
                        Text(b, style = MaterialTheme.typography.bodyMedium, color = C.Muted)
                    }
                }
                Text("Last updated December 2026 · BQ Sqwad Technologies", style = MaterialTheme.typography.bodySmall, color = C.Faint)
                Spacer(Modifier.height(40.dp))
            }
        }
    }
}
