package com.fotoventa.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pruebas del texto del anuncio (SPEC-05), incluido el año en el título. */
class AdTextBuilderTest {

    private fun build(
        marcaModelo: String = "",
        anio: String = "",
        precio: String = "",
        ubicacion: String = "",
        km: String = "",
        whatsapp: String = "",
        descripcion: String = "",
        isPremium: Boolean = false
    ): String = AdTextBuilder.build(
        marcaModelo, anio, precio, ubicacion, km, whatsapp, descripcion, isPremium
    )

    @Test
    fun `el anio sale en el titulo junto a marca y modelo`() {
        val text = build(marcaModelo = "Marca Modelo", anio = "2019", precio = "100000")
        assertEquals("🚗 Marca Modelo 2019", text.lineSequence().first())
    }

    @Test
    fun `el anio sale aunque no haya marca ni modelo`() {
        val text = build(anio = "2019", precio = "100000")
        assertEquals("🚗 2019", text.lineSequence().first())
    }

    @Test
    fun `el anio no se duplica si ya va en marca modelo`() {
        val text = build(marcaModelo = "Marca Modelo 2019", anio = "2019")
        assertEquals("🚗 Marca Modelo 2019", text.lineSequence().first())
    }

    @Test
    fun `sin anio el titulo queda como antes`() {
        val text = build(marcaModelo = "Marca Modelo")
        assertEquals("🚗 Marca Modelo", text.lineSequence().first())
    }

    @Test
    fun `los campos vacios no aparecen`() {
        val text = build(marcaModelo = "Marca Modelo", anio = "2019", isPremium = true)
        assertFalse(text.contains("Precio"))
        assertFalse(text.contains("Ubicación"))
        assertFalse(text.contains("Kilometraje"))
        assertFalse(text.contains("WhatsApp"))
        assertFalse(text.contains("\n\n"))
    }

    @Test
    fun `anuncio completo en gratis lleva leyenda y orden SPEC-05`() {
        val text = build(
            marcaModelo = "Marca Modelo",
            anio = "2019",
            precio = "100000",
            ubicacion = "Ciudad",
            km = "80000",
            whatsapp = "5500000000",
            descripcion = "Descripción de prueba"
        )
        assertEquals(
            listOf(
                "🚗 Marca Modelo 2019",
                "💰 Precio: $100000",
                "📍 Ubicación: Ciudad",
                "🛣️ Kilometraje: 80000 km",
                "📱 WhatsApp: 5500000000",
                "",
                "Descripción de prueba",
                "",
                "Hecho con FotoVenta"
            ).joinToString("\n"),
            text
        )
    }

    @Test
    fun `premium no lleva leyenda`() {
        val text = build(marcaModelo = "Marca Modelo", anio = "2019", isPremium = true)
        assertFalse(text.contains("Hecho con FotoVenta"))
        assertTrue(text.contains("2019"))
    }
}
