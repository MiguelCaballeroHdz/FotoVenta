package com.fotoventa.app

/**
 * Lógica pura para decidir si una compra de Play Billing corresponde
 * a Premium. Recibe los IDs ya extraídos de la compra para poder
 * probarla sin Android ni BillingClient.
 *
 * Los estados numéricos espejan Purchase.PurchaseState de Billing:
 * PURCHASED = 1 y PENDING = 2.
 */
internal object PremiumPurchaseLogic {

    const val PURCHASE_STATE_PURCHASED = 1
    const val PURCHASE_STATE_PENDING = 2

    fun hasProduct(productIds: Iterable<String>, expectedProductId: String): Boolean =
        productIds.any { it == expectedProductId }

    fun isPurchasedProduct(
        productIds: Iterable<String>,
        purchaseState: Int,
        expectedProductId: String
    ): Boolean =
        purchaseState == PURCHASE_STATE_PURCHASED &&
            hasProduct(productIds, expectedProductId)

    fun isPendingProduct(
        productIds: Iterable<String>,
        purchaseState: Int,
        expectedProductId: String
    ): Boolean =
        purchaseState == PURCHASE_STATE_PENDING &&
            hasProduct(productIds, expectedProductId)
}
