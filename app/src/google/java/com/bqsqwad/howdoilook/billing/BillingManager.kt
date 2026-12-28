package com.bqsqwad.howdoilook.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.consumePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Store billing for How Do I Look? Products are listed in [Products]. */
class BillingManager(context: Context) : PurchasesUpdatedListener {


    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _prices = MutableStateFlow<Map<String, String>>(emptyMap())
    /** Localised price per product ID, once loaded from Google Play. */
    val prices: StateFlow<Map<String, String>> = _prices
    private val _ready = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = _ready
    private val _events = MutableSharedFlow<BillingEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<BillingEvent> = _events

    private var details: Map<String, ProductDetails> = emptyMap()

    private val client = BillingClient.newBuilder(context)
        .setListener(this)
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .build()

    fun connect() {
        if (client.isReady) return
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    _ready.value = true
                    scope.launch { loadProduct(); recoverPurchases() }
                }
            }
            override fun onBillingServiceDisconnected() { _ready.value = false }
        })
    }

    private suspend fun loadProduct() {
        val params = QueryProductDetailsParams.newBuilder().setProductList(
            Products.all.map {
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(it)
                    .setProductType(BillingClient.ProductType.INAPP).build()
            }
        ).build()
        val res = client.queryProductDetails(params)
        details = res.productDetailsList.orEmpty().associateBy { it.productId }
        _prices.value = details.mapNotNull { (id, d) -> d.oneTimePurchaseOfferDetails?.formattedPrice?.let { id to it } }.toMap()
    }

    /** Consumes purchases that completed while the app was closed (e.g. pending payments). */
    private suspend fun recoverPurchases() {
        val res = client.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()
        )
        res.purchasesList.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }.forEach { handle(it) }
    }

    /** Re-reads owned purchases from Google Play (Restore purchases). */
    fun restore() {
        if (!client.isReady) { connect(); return }
        scope.launch { recoverPurchases() }
    }

    fun launch(activity: Activity, productId: String): Boolean {
        val d = details[productId]
        if (!client.isReady || d == null) {
            _events.tryEmit(BillingEvent.Failed("Google Play payments aren't available right now. Check your connection and that the app was installed from Google Play."))
            connect(); return false
        }
        val flow = BillingFlowParams.newBuilder().setProductDetailsParamsList(
            listOf(BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(d).build())
        ).build()
        client.launchBillingFlow(activity, flow)
        return true
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> purchases?.forEach { p -> scope.launch { handle(p) } }
            BillingClient.BillingResponseCode.USER_CANCELED -> _events.tryEmit(BillingEvent.Cancelled)
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> scope.launch { recoverPurchases() }
            else -> _events.tryEmit(BillingEvent.Failed(result.debugMessage.ifBlank { "Payment failed. Please try again." }))
        }
    }

    private suspend fun handle(p: Purchase) {
        when (p.purchaseState) {
            Purchase.PurchaseState.PURCHASED -> {
                val ent = p.products.firstOrNull { it in Products.entitlements }
                if (ent != null) {
                    if (!p.isAcknowledged) {
                        client.acknowledgePurchase(AcknowledgePurchaseParams.newBuilder().setPurchaseToken(p.purchaseToken).build()) {}
                    }
                    _events.emit(BillingEvent.Unlocked(ent)); return
                }
                val consumed = client.consumePurchase(ConsumeParams.newBuilder().setPurchaseToken(p.purchaseToken).build())
                val product = p.products.firstOrNull() ?: return
                if (consumed.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    _events.emit(BillingEvent.Unlocked(product))
                } else if (!p.isAcknowledged) {
                    client.acknowledgePurchase(AcknowledgePurchaseParams.newBuilder().setPurchaseToken(p.purchaseToken).build()) {}
                    _events.emit(BillingEvent.Unlocked(product))
                }
            }
            Purchase.PurchaseState.PENDING -> _events.emit(BillingEvent.Pending)
            else -> Unit
        }
    }
}
