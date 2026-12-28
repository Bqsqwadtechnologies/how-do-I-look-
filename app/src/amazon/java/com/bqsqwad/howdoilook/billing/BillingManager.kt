package com.bqsqwad.howdoilook.billing

import android.app.Activity
import android.content.Context
import com.amazon.device.iap.PurchasingListener
import com.amazon.device.iap.PurchasingService
import com.amazon.device.iap.model.FulfillmentResult
import com.amazon.device.iap.model.ProductDataResponse
import com.amazon.device.iap.model.PurchaseResponse
import com.amazon.device.iap.model.PurchaseUpdatesResponse
import com.amazon.device.iap.model.Receipt
import com.amazon.device.iap.model.UserDataResponse
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/** Store billing for How Do I Look? Products are listed in [Products]. */
class BillingManager(private val context: Context) : PurchasingListener {



    private val _prices = MutableStateFlow<Map<String, String>>(emptyMap())
    val prices: StateFlow<Map<String, String>> = _prices
    private val _ready = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = _ready
    private val _events = MutableSharedFlow<BillingEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<BillingEvent> = _events

    private var registered = false
    private var available = emptySet<String>()

    fun connect() {
        if (!registered) {
            runCatching { PurchasingService.registerListener(context.applicationContext, this) }
                .onSuccess { registered = true }
        }
        if (registered) {
            PurchasingService.getUserData()
            PurchasingService.getProductData(Products.all.toSet())
            PurchasingService.getPurchaseUpdates(false)
        }
    }

    /** Re-reads all purchases from the Amazon Appstore (Restore purchases). */
    fun restore() {
        if (!registered) { connect(); return }
        PurchasingService.getPurchaseUpdates(true)
    }

    fun launch(activity: Activity, productId: String): Boolean {
        if (!registered || productId !in available) {
            _events.tryEmit(BillingEvent.Failed("Amazon Appstore payments aren't available right now. Check your connection and that the app was installed from the Amazon Appstore."))
            connect(); return false
        }
        PurchasingService.purchase(productId)
        return true
    }

    override fun onUserDataResponse(response: UserDataResponse) {
        _ready.value = response.requestStatus == UserDataResponse.RequestStatus.SUCCESSFUL
    }

    override fun onProductDataResponse(response: ProductDataResponse) {
        if (response.requestStatus != ProductDataResponse.RequestStatus.SUCCESSFUL) return
        val data = response.productData.orEmpty()
        available = data.keys
        _prices.value = data.mapNotNull { (sku, p) -> p.price?.let { sku to it } }.toMap()
    }

    override fun onPurchaseResponse(response: PurchaseResponse) {
        when (response.requestStatus) {
            PurchaseResponse.RequestStatus.SUCCESSFUL -> response.receipt?.let { fulfil(it) }
            PurchaseResponse.RequestStatus.ALREADY_PURCHASED -> PurchasingService.getPurchaseUpdates(false)
            PurchaseResponse.RequestStatus.INVALID_SKU -> _events.tryEmit(BillingEvent.Failed("This unlock isn't available in your region yet."))
            PurchaseResponse.RequestStatus.PENDING -> _events.tryEmit(BillingEvent.Pending)
            else -> _events.tryEmit(BillingEvent.Cancelled)
        }
    }

    /** Delivers consumables bought while the app was closed or interrupted. */
    override fun onPurchaseUpdatesResponse(response: PurchaseUpdatesResponse) {
        if (response.requestStatus != PurchaseUpdatesResponse.RequestStatus.SUCCESSFUL) return
        response.receipts.orEmpty().forEach { fulfil(it) }
        if (response.hasMore()) PurchasingService.getPurchaseUpdates(false)
    }

    private fun fulfil(r: Receipt) {
        if (r.isCanceled) return
        _events.tryEmit(BillingEvent.Unlocked(r.sku))
        PurchasingService.notifyFulfillment(r.receiptId, FulfillmentResult.FULFILLED)
    }
}
