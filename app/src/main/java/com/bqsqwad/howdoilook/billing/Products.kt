package com.bqsqwad.howdoilook.billing

/** Product IDs, identical in Google Play Console and the Amazon Developer Console. */
object Products {
    /** Non-consumable / entitlement: no ads, all Pro modes, unlimited Deep Reports. */
    const val PREMIUM = "premium_lifetime"
    /** Non-consumable / entitlement: removes all ads. */
    const val REMOVE_ADS = "remove_ads"
    /** Consumable: unlocks one Deep Style Report. */
    const val DEEP_REPORT = "deep_report"
    /** Consumable: five Deep Style Report credits. */
    const val REPORT_PACK_5 = "report_pack_5"
    val entitlements = setOf(PREMIUM, REMOVE_ADS)
    val all = listOf(PREMIUM, REMOVE_ADS, DEEP_REPORT, REPORT_PACK_5)
    val fallbackPrices = mapOf(PREMIUM to "$9.99", REMOVE_ADS to "$2.99", DEEP_REPORT to "$0.99", REPORT_PACK_5 to "$2.99")
}

sealed interface BillingEvent {
    data class Unlocked(val productId: String) : BillingEvent
    data class Failed(val message: String) : BillingEvent
    data object Pending : BillingEvent
    data object Cancelled : BillingEvent
}
