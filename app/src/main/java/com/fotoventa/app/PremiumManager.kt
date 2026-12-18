package com.fotoventa.app

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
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
 *
 * Errores: ningún fallo de compra es silencioso. Cancelar avisa
 * «Compra cancelada» y sigue en gratis; sin internet o sin producto
 * disponible avisa y sigue en gratis. El flag solo se apaga cuando
 * Play Billing confirma que la compra no existe, nunca por un error
 * de red al verificar.
 */
class PremiumManager(
    context: Context,
    private val onPurchaseConfirmed: () -> Unit,
    private val onError: (String) -> Unit = {}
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

    fun isPremium(): Boolean = try {
        appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_PREMIUM, false)
    } catch (_: ClassCastException) {
        false
    }

    private fun setPremium(value: Boolean) {
        // commit() síncrono: cerrar la app no debe perder el flag.
        appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_PREMIUM, value).commit()
    }

    fun startConnection(onReady: () -> Unit) {
        if (billingClient.isReady) {
            restorePurchases()
            onReady()
            return
        }
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    restorePurchases()
                }
                // Aunque Billing falle (sin internet), la UI sigue con
                // el flag guardado; no se apaga Premium por un error.
                onReady()
            }

            override fun onBillingServiceDisconnected() = Unit
        })
    }

    fun launchPurchase(activity: Activity) {
        if (!billingClient.isReady) {
            // Reconectar una vez y reintentar; si no, avisar (SPEC-04:
            // sin internet no se puede comprar, avisar y seguir gratis).
            startConnection {
                if (billingClient.isReady) {
                    queryAndLaunch(activity)
                } else {
                    onError("No se pudo conectar con Google Play, inténtalo de nuevo")
                }
            }
            return
        }
        queryAndLaunch(activity)
    }

    private fun queryAndLaunch(activity: Activity) {
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(PRODUCT_ID)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                )
            ).build()
        billingClient.queryProductDetailsAsync(params) { result, queryResult ->
            // Billing 8+ entrega QueryProductDetailsResult; la lista
            // de productos vive dentro de ese resultado.
            val product = queryResult.productDetailsList.firstOrNull()
            if (result.responseCode != BillingClient.BillingResponseCode.OK || product == null) {
                onError("No se pudo cargar la compra, inténtalo de nuevo")
                return@queryProductDetailsAsync
            }
            val flowParams = BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(
                    listOf(
                        BillingFlowParams.ProductDetailsParams.newBuilder()
                            .setProductDetails(product)
                            .build()
                    )
                ).build()
            val launchResult = billingClient.launchBillingFlow(activity, flowParams)
            if (launchResult.responseCode != BillingClient.BillingResponseCode.OK) {
                onError("No se pudo abrir la compra, inténtalo de nuevo")
            }
        }
    }

    /** Restaura Premium al reinstalar con la misma cuenta de Google. */
    fun restorePurchases() {
        billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        ) { result, purchases ->
            // Un error de verificación no es «no es Premium»: el flag
            // guardado se respeta hasta que Billing responda bien.
            if (result.responseCode != BillingClient.BillingResponseCode.OK) {
                return@queryPurchasesAsync
            }
            val owned = purchases.filter { it.isPremiumPurchased() }
            setPremium(owned.isNotEmpty())
            owned.forEach { acknowledgeIfNeeded(it) }
            if (owned.isNotEmpty()) onPurchaseConfirmed()
        }
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: List<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                val owned = purchases.orEmpty().filter { it.isPremiumPurchased() }
                val pending = purchases.orEmpty().any {
                    it.productsList.any { product -> product.productId == PRODUCT_ID } &&
                        it.purchaseState == Purchase.PurchaseState.PENDING
                }
                when {
                    owned.isNotEmpty() -> {
                        setPremium(true)
                        owned.forEach { acknowledgeIfNeeded(it) }
                        onPurchaseConfirmed()
                    }
                    pending -> onError("Compra pendiente de confirmación")
                    // OK sin compra nuestra: no se activa nada.
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED ->
                onError("Compra cancelada")
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED ->
                restorePurchases()
            else ->
                onError("No se pudo completar la compra, inténtalo de nuevo")
        }
    }

    private fun Purchase.isPremiumPurchased(): Boolean =
        PremiumPurchaseLogic.isPurchasedProduct(
            productIds = productsList.map { it.productId },
            purchaseState = purchaseState,
            expectedProductId = PRODUCT_ID
        )

    /**
     * Play exige reconocer la compra única; sin reconocimiento, Google
     * la reembolsa. Si el reconocimiento falla, Premium ya quedó
     * activo y se reintenta al restaurar en el siguiente arranque.
     */
    private fun acknowledgeIfNeeded(purchase: Purchase) {
        if (purchase.isAcknowledged) return
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        billingClient.acknowledgePurchase(params) { /* ver nota arriba */ }
    }
}
