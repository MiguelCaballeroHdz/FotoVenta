package com.fotoventa.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pruebas del límite diario gratis de 3 anuncios (SPEC-03). */
class DailyLimitPolicyTest {

    private val today = "2026-12-11"
    private val yesterday = "2026-12-10"

    private fun state(count: Int, extra: Boolean = false, date: String = today) =
        DailyLimitPolicy.State(date = date, count = count, extraUnlocked = extra)

    @Test
    fun `gratis genera tres anuncios y el cuarto se bloquea`() {
        var current = state(0)
        repeat(3) {
            assertTrue(DailyLimitPolicy.canGenerate(current, isPremium = false, today))
            current = DailyLimitPolicy.recordGeneration(current, isPremium = false, today)!!
        }
        assertEquals(3, current.count)
        assertFalse(DailyLimitPolicy.canGenerate(current, isPremium = false, today))
        // La generación bloqueada no suma al contador.
        assertNull(DailyLimitPolicy.recordGeneration(current, isPremium = false, today))
    }

    @Test
    fun `premium nunca se bloquea ni consume contador`() {
        val current = state(3)
        assertTrue(DailyLimitPolicy.canGenerate(current, isPremium = true, today))
        assertNull(DailyLimitPolicy.recordGeneration(current, isPremium = true, today))
    }

    @Test
    fun `al dia siguiente el contador y el extra se reinician`() {
        val current = state(3, extra = true, date = yesterday)
        assertTrue(DailyLimitPolicy.canGenerate(current, isPremium = false, today))
        val recorded = DailyLimitPolicy.recordGeneration(current, isPremium = false, today)!!
        assertEquals(today, recorded.date)
        assertEquals(1, recorded.count)
        assertFalse(recorded.extraUnlocked)
    }

    @Test
    fun `ver el anuncio en el limite desbloquea un solo extra`() {
        var current = state(3)
        current = DailyLimitPolicy.recordGenerationAfterAd(current, today)!!
        assertEquals(4, current.count)
        assertFalse(current.extraUnlocked)
        // El quinto intento vuelve a pedir interstitial.
        assertFalse(DailyLimitPolicy.canGenerate(current, isPremium = false, today))
        // Y cada extra nuevo cuesta otro ad.
        current = DailyLimitPolicy.recordGenerationAfterAd(current, today)!!
        assertEquals(5, current.count)
        assertFalse(DailyLimitPolicy.canGenerate(current, isPremium = false, today))
    }

    @Test
    fun `el extra pendiente solo se consume pasando el limite`() {
        // Estado heredado con extra pendiente antes del límite: el total
        // del día sigue siendo 3 gratis + 1 extra, ni uno más.
        var current = state(2, extra = true)
        current = DailyLimitPolicy.recordGeneration(current, isPremium = false, today)!!
        assertEquals(3, current.count)
        assertTrue(current.extraUnlocked)
        assertTrue(DailyLimitPolicy.canGenerate(current, isPremium = false, today))
        current = DailyLimitPolicy.recordGeneration(current, isPremium = false, today)!!
        assertEquals(4, current.count)
        assertFalse(current.extraUnlocked)
        assertFalse(DailyLimitPolicy.canGenerate(current, isPremium = false, today))
    }

    @Test
    fun `datos danados no bloquean ni regalan anuncios`() {
        // Fecha vacía: se trata como día nuevo.
        val sinFecha = DailyLimitPolicy.State(date = "", count = 3, extraUnlocked = true)
        assertTrue(DailyLimitPolicy.canGenerate(sinFecha, isPremium = false, today))
        // Contador negativo: se trata como 0.
        val negativo = DailyLimitPolicy.recordGeneration(state(-5), isPremium = false, today)!!
        assertEquals(1, negativo.count)
        // Contador pasado del límite sin extra: bloqueado hasta ver el ad.
        assertFalse(DailyLimitPolicy.canGenerate(state(99), isPremium = false, today))
    }
}
