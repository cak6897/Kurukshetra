package com.kurukshetra.game

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesResponseListener
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams

/**
 * Weekly subscription (₹29/week) via Google Play Billing.
 *
 * Product setup required in Play Console (see README):
 *   Product ID : kurukshetra_weekly_29
 *   Type       : Subscription (auto-renewing)
 *   Base plan  : weekly, ₹29
 *   Offer      : none required
 *
 * Day 1 of the war is free; Days 2–18 require an active subscription.
 */
class BillingManager(
    private val context: Context,
    private val onEntitlementChanged: (Boolean) -> Unit,
) : PurchasesUpdatedListener {

    companion object {
        const val WEEKLY_SUB_ID = "kurukshetra_weekly_29"
        private const val PREFS = "kk_billing"
        private const val KEY_ENTITLED = "entitled"
    }

    private val main = Handler(Looper.getMainLooper())
    private var productDetails: ProductDetails? = null

    private val billingClient: BillingClient = BillingClient.newBuilder(context)
        .setListener(this)
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().build())
        .build()

    var available: Boolean = false
        private set

    fun start() {
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    available = true
                    fetchProduct()
                    checkEntitlement()
                } else {
                    available = false
                }
            }

            override fun onBillingServiceDisconnected() {
                available = false
            }
        })
    }

    private fun fetchProduct() {
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(WEEKLY_SUB_ID)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build()
                )
            )
            .build()
        billingClient.queryProductDetailsAsync(params) { result, detailsList ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                productDetails = detailsList.firstOrNull()
            }
        }
    }

    /** Re-query Play for the live subscription state (authoritative). */
    fun checkEntitlement() {
        billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build()
        ) { result, purchases ->
            val entitled = result.responseCode == BillingClient.BillingResponseCode.OK &&
                purchases.any { it.purchaseState == Purchase.PurchaseState.PURCHASED }
            setEntitled(entitled)
            if (entitled) acknowledgeAll(purchases)
        }
    }

    private fun acknowledgeAll(purchases: List<Purchase>) {
        purchases.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED && !it.isAcknowledged }
            .forEach { p ->
                billingClient.acknowledgePurchase(
                    AcknowledgePurchaseParams.newBuilder().setPurchaseToken(p.purchaseToken).build()
                ) { }
            }
    }

    /** Launch Play's subscription checkout for the weekly plan. */
    fun launchWeeklyCheckout(activity: Activity): Boolean {
        val details = productDetails ?: return false
        val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            ?: return false
        val flow = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(
                listOf(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(details)
                        .setOfferToken(offerToken)
                        .build()
                )
            )
            .build()
        return billingClient.launchBillingFlow(activity, flow).responseCode ==
            BillingClient.BillingResponseCode.OK
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        if (result.responseCode != BillingClient.BillingResponseCode.OK || purchases == null) return
        val entitled = purchases.any {
            it.products.contains(WEEKLY_SUB_ID) && it.purchaseState == Purchase.PurchaseState.PURCHASED
        }
        if (entitled) {
            setEntitled(true)
            acknowledgeAll(purchases)
        }
    }

    fun cachedEntitlement(): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_ENTITLED, false)

    private fun setEntitled(value: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_ENTITLED, value).apply()
        onEntitlementChanged(value)
    }

    fun dispose() = billingClient.endConnection()
}
