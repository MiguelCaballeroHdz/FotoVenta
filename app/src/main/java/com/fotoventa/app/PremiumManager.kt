package com.fotoventa.app

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams

/**
 * Premium $299 MXN, compra única de por vida (SPEC-04).
 * Es caro a propósito: casi nadie lo compra, casi todos ven ads.
 */
class PremiumManager(
    context: Context,
    private val onPurchaseConfirmed: () -> Unit
) : PurchasesUpdatedListener {

    companion object {
        const val PRODUCT_ID = "fotoventa_premium_299"
        private const val PREFS = "fotoventa_premium"
        private const val KEY_PREMIUM = "premium"
    }

    private val appContext = context.applicationContext

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        // Billing 8+ eliminó enablePendingPurchases() sin argumentos.
        // Premium es compra única, así que se habilitan solo productos
        // de una sola vez; no se habilitan planes prepagados ni
        // suscripciones porque FotoVenta no vende suscripciones.
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .build()

    fun isPremium(): Boolean =
        appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_PREMIUM, false)

    private fun setPremium(value: Boolean) {
        appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_PREMIUM, value).apply()
    }

    fun startConnection(onReady: () -> Unit) {
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    restorePurchases()
                    onReady()
                }
            }

            override fun onBillingServiceDisconnected() = Unit
        })
    }

    fun launchPurchase(activity: Activity) {
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(PRODUCT_ID)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                )
            ).build()
        billingClient.queryProductDetailsAsync(params) { _, queryResult ->
            // Billing 8+ entrega QueryProductDetailsResult; la lista
            // de productos vive dentro de ese resultado.
            val product = queryResult.productDetailsList.firstOrNull()
                ?: return@queryProductDetailsAsync
            val flowParams = BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(
                    listOf(
                        BillingFlowParams.ProductDetailsParams.newBuilder()
                            .setProductDetails(product)
                            .build()
                    )
                ).build()
            billingClient.launchBillingFlow(activity, flowParams)
        }
    }

    /** Restaura Premium al reinstalar con la misma cuenta de Google. */
    fun restorePurchases() {
        billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        ) { _, purchases ->
            val owned = purchases.any { it.isPremiumPurchased() }
            setPremium(owned)
            if (owned) onPurchaseConfirmed()
        }
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: List<Purchase>?) {
        if (result.responseCode != BillingClient.BillingResponseCode.OK) return
        val owned = purchases?.any { it.isPremiumPurchased() } == true
        if (owned) {
            setPremium(true)
            onPurchaseConfirmed()
        }
    }

    private fun Purchase.isPremiumPurchased(): Boolean =
        PremiumPurchaseLogic.isPurchasedProduct(
            productIds = productsList.map { it.productId },
            purchaseState = purchaseState,
            expectedProductId = PRODUCT_ID
        )
}
