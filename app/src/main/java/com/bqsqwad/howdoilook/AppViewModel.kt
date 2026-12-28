package com.bqsqwad.howdoilook

import android.app.Activity
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bqsqwad.howdoilook.ads.Ads
import com.bqsqwad.howdoilook.analysis.LookAnalyzer
import com.bqsqwad.howdoilook.billing.BillingEvent
import com.bqsqwad.howdoilook.billing.BillingManager
import com.bqsqwad.howdoilook.billing.Products
import com.bqsqwad.howdoilook.data.Look
import com.bqsqwad.howdoilook.data.Mode
import com.bqsqwad.howdoilook.data.Prefs
import com.bqsqwad.howdoilook.data.Repository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(app: Application) : AndroidViewModel(app) {
    val repo = Repository(app)
    private val analyzer = LookAnalyzer(app)
    val billing = BillingManager(app)

    val prefs: StateFlow<Prefs?> = repo.prefs.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val looks: StateFlow<List<Look>> = repo.looks.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val badges: StateFlow<Set<String>> = repo.badges.stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())
    val prices get() = billing.prices

    sealed interface Analysis {
        data object Idle : Analysis
        data class Running(val uri: Uri, val mode: Mode) : Analysis
        data class Done(val id: String, val newBadges: List<String>) : Analysis
        data class Failed(val message: String) : Analysis
    }
    val analysis = MutableStateFlow<Analysis>(Analysis.Idle)

    private val _toast = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toast = _toast.asSharedFlow()
    fun say(msg: String) { _toast.tryEmit(msg) }

    /** Look waiting for a Deep Report payment to finish. */
    private var pendingDeep: String? = null

    init {
        billing.connect()
        viewModelScope.launch {
            billing.events.collect { e ->
                when (e) {
                    is BillingEvent.Unlocked -> onUnlocked(e.productId)
                    is BillingEvent.Failed -> say(e.message)
                    BillingEvent.Pending -> say("Payment pending — we'll unlock it as soon as it completes.")
                    BillingEvent.Cancelled -> Unit
                }
            }
        }
        viewModelScope.launch { repo.prefs.collect { Ads.adFree = it.adFree } }
    }

    private suspend fun onUnlocked(product: String) {
        when (product) {
            Products.PREMIUM -> { repo.setPremium(); say("Welcome to Premium! Everything is unlocked. 👑") }
            Products.REMOVE_ADS -> { repo.setRemoveAds(); say("Ads removed. Enjoy the calm ✨") }
            Products.DEEP_REPORT -> {
                val id = pendingDeep
                repo.addShares(1)
                if (id != null) { repo.updateLook(id) { it.copy(deep = true) }; pendingDeep = null; say("Deep Style Report unlocked! You can share 1 look.") }
                else { repo.addCredits(1); say("1 report credit and 1 share added.") }
            }
            Products.REPORT_PACK_5 -> { repo.addCredits(5); repo.addShares(5); say("5 report credits and 5 shares added!") }
        }
    }

    /** Premium shares freely; report buyers use one of the shares their purchase included. */
    fun share(context: android.content.Context, look: Look, withPhoto: Boolean) = viewModelScope.launch {
        val p = repo.prefs.first()
        if (p.premium || repo.consumeShare()) com.bqsqwad.howdoilook.ui.ShareCard.share(context, look, withPhoto)
        else say("You have no shares left. Buy a report pack or go Premium to share.")
    }

    fun buy(activity: Activity, product: String) { billing.launch(activity, product) }
    fun restore() { billing.restore(); say("Restoring your purchases…") }

    fun startAnalysis(uri: Uri, mode: Mode) { analysis.value = Analysis.Running(uri, mode) }

    /** Runs the on-device analysis (the Analyzing screen calls this while it animates). */
    suspend fun runAnalysis(uri: Uri, mode: Mode) {
        analysis.value = runCatching {
            val look = analyzer.analyze(uri, mode)
            val badges = repo.addLook(look)
            Analysis.Done(look.id, badges)
        }.getOrElse { Analysis.Failed(it.message ?: "Something went wrong. Please try another photo.") }
    }

    fun resetAnalysis() { analysis.value = Analysis.Idle }

    fun canUsePro(mode: Mode): Boolean {
        val p = prefs.value ?: return false
        return !mode.pro || p.premium || mode.name in p.proTrials
    }

    fun unlockProWithAd(activity: Activity, mode: Mode, then: () -> Unit) {
        Ads.showRewarded(activity, onReward = {
            viewModelScope.launch { repo.useTrial(mode.name); then() }
        }, onUnavailable = { say("No video available right now — try again in a moment, or go Premium.") })
    }

    fun unlockDeep(activity: Activity, look: Look, how: String) {
        viewModelScope.launch {
            when (how) {
                "credit" -> if (repo.consumeCredit()) { repo.updateLook(look.id) { it.copy(deep = true) }; say("Deep Style Report unlocked!") }
                "ad" -> Ads.showRewarded(activity, onReward = {
                    viewModelScope.launch { repo.updateLook(look.id) { it.copy(deep = true) }; say("Deep Style Report unlocked!") }
                }, onUnavailable = { say("No video available right now — try again shortly.") })
                else -> { pendingDeep = look.id; buy(activity, Products.DEEP_REPORT) }
            }
        }
    }

    fun toggleFavorite(id: String) = viewModelScope.launch { repo.updateLook(id) { it.copy(favorite = !it.favorite) } }
    fun setNote(id: String, note: String) = viewModelScope.launch { repo.updateLook(id) { it.copy(note = note) } }
    fun delete(id: String) = viewModelScope.launch { repo.deleteLook(id) }
    fun finishOnboarding(name: String) = viewModelScope.launch { repo.setOnboarded(name) }
    fun setName(name: String) = viewModelScope.launch { repo.setName(name) }
    fun setStyleType(id: String) = viewModelScope.launch { repo.setStyleType(id) }
    fun setUndertone(id: String) = viewModelScope.launch { repo.setUndertone(id) }
    fun toggleChallenge() = viewModelScope.launch { repo.toggleChallenge(System.currentTimeMillis() / 86_400_000L) }
    fun compared() = viewModelScope.launch { repo.addBadge("compare") }
    fun setReminders(on: Boolean) = viewModelScope.launch {
        repo.setReminders(on)
        Reminders.schedule(getApplication(), on)
    }
    fun clearAll() = viewModelScope.launch { repo.clearAll(); say("All looks and progress deleted.") }
    suspend fun look(id: String) = looks.value.firstOrNull { it.id == id } ?: repo.look(id)
    suspend fun awaitPrefs() = repo.prefs.first()
}
