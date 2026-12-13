package com.fotoventa.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas de la lógica pura de Premium con datos ficticios.
 * La dependencia JUnit la introduce el PR #1; este PR va sexto,
 * así que al fusionar en orden la dependencia ya existe.
 */
class PremiumPurchaseLogicTest {

    private val premiumProductId = "premium_ficticio"

    @Test
    fun compraCompradaDelProductoPremiumCuentaComoPremium() {
        assertTrue(
            PremiumPurchaseLogic.isPurchasedProduct(
                productIds = listOf("otro_ficticio", premiumProductId),
                purchaseState = PremiumPurchaseLogic.PURCHASE_STATE_PURCHASED,
                expectedProductId = premiumProductId
            )
        )
    }

    @Test
    fun compraPendienteNoCuentaComoComprada() {
        assertFalse(
            PremiumPurchaseLogic.isPurchasedProduct(
                productIds = listOf(premiumProductId),
                purchaseState = PremiumPurchaseLogic.PURCHASE_STATE_PENDING,
                expectedProductId = premiumProductId
            )
        )
        assertTrue(
            PremiumPurchaseLogic.isPendingProduct(
                productIds = listOf(premiumProductId),
                purchaseState = PremiumPurchaseLogic.PURCHASE_STATE_PENDING,
                expectedProductId = premiumProductId
            )
        )
    }

    @Test
    fun otroProductoCompradoNoCuentaComoPremium() {
        assertFalse(
            PremiumPurchaseLogic.isPurchasedProduct(
                productIds = listOf("producto_ajeno_ficticio"),
                purchaseState = PremiumPurchaseLogic.PURCHASE_STATE_PURCHASED,
                expectedProductId = premiumProductId
            )
        )
    }

    @Test
    fun sinProductosNoCuentaComoPremium() {
        assertFalse(
            PremiumPurchaseLogic.isPurchasedProduct(
                productIds = emptyList(),
                purchaseState = PremiumPurchaseLogic.PURCHASE_STATE_PURCHASED,
                expectedProductId = premiumProductId
            )
        )
    }
}
