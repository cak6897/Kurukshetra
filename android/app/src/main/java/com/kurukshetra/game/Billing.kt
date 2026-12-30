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
 * LIFETIME unlock (₹299, one-time) via Google Play Billing.
 *
 * Product setup required in Play Console (see README):
 *   Product ID : kurukshetra_lifetime_299
 *   Type       : In-app product (one-time purchase, non-consumable)
 *   Price      : ₹299
 *
 * No free look: the full 18-day war — every day, every commander — is
 * unlocked by this single purchase and never expires. There is no
 * subscription and nothing renews.
 */
class BillingManager(
    private val context: Context,
    private val onEntitlementChanged: (Boolean) -> Unit,
) : PurchasesUpdatedListener {

    companion object {
        const val LIFETIME_IAP_ID = "kurukshetra_lifetime_299"
        private const val PREFS = "kk_billing"
        private const val KEY_ENTITLED = "entitled"
        private const val KEY_ENTITLED_DEVICE = "entitled_device"
    }

    private val main = Handler(Looper.getMainLooper())
    private var productDetails: ProductDetails? = null
    private var reconnectPosted = false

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
                // Play drops the billing service occasionally (doze, Play
                // Store update). Without a retry the paywall would keep
                // saying "Billing not available" until the app restarts.
                if (!reconnectPosted) {
                    reconnectPosted = true
                    main.postDelayed({
                        reconnectPosted = false
                        if (!available) start()
                    }, 3000)
                }
            }
        })
    }

    private fun fetchProduct() {
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(LIFETIME_IAP_ID)
                        .setProductType(BillingClient.ProductType.INAPP)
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

    /** Re-query Play for the live purchase state (authoritative). */
    fun checkEntitlement() {
        billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()
        ) { result, purchases ->
            if (result.responseCode != BillingClient.BillingResponseCode.OK) {
                // Transient error (network, service disconnect) — keep the
                // cached entitlement. The authoritative state is re-queried
                // on every resume; wiping the cache here would falsely
                // lock out a paying player on a flaky connection.
                return@queryPurchasesAsync
            }
            // Entitlement is scoped to OUR product only — any other in-app
            // purchase on the account must never unlock the war.
            val ours = purchases.filter { it.products.contains(LIFETIME_IAP_ID) }
            val entitled = ours.any { it.purchaseState == Purchase.PurchaseState.PURCHASED }
            setEntitled(entitled)
            if (entitled) acknowledgeAll(ours)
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

    /** Launch Play's one-time purchase checkout for the lifetime unlock. */
    fun launchLifetimeCheckout(activity: Activity): Boolean {
        val details = productDetails ?: return false
        val flow = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(
                listOf(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(details)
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
            it.products.contains(LIFETIME_IAP_ID) && it.purchaseState == Purchase.PurchaseState.PURCHASED
        }
        if (entitled) {
            setEntitled(true)
            acknowledgeAll(purchases)
        }
    }

    /**
     * Cached offline entitlement — valid ONLY on the device that earned it.
     * A copied preferences file yields no free play on another device; the
     * authoritative check is always Google Play (checkEntitlement), which
     * itself only reports purchases of the signed-in Google account.
     */
    fun cachedEntitlement(): Boolean {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return p.getBoolean(KEY_ENTITLED, false) &&
            p.getString(KEY_ENTITLED_DEVICE, null) == Auth.deviceId(context)
    }

    private fun setEntitled(value: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENTITLED, value)
            .putString(KEY_ENTITLED_DEVICE, if (value) Auth.deviceId(context) else null)
            .apply()
        onEntitlementChanged(value)
    }

    fun dispose() = billingClient.endConnection()
}
