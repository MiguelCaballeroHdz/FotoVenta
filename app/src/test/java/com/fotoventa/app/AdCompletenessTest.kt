package com.fotoventa.app

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Pruebas del aviso de anuncio incompleto (corrección POCO
 * 2026-12-17): con campos vacíos la app avisa qué falta antes de
 * generar o enviar, sin bloquear. Datos ficticios.
 */
class AdCompletenessTest {

    @Test
    fun anuncioCompleto_sinFaltantesNiMensaje() {
        val faltantes = AdCompleteness.faltantes(
            marcaModelo = "Carro de ejemplo",
            anio = "2019",
            precio = "150,000",
            whatsapp = "5501234567"
        )
        assertEquals(emptyList<String>(), faltantes)
        assertEquals("", AdCompleteness.mensaje(faltantes))
    }

    @Test
    fun soloAnio_avisaPrecioYWhatsapp() {
        // El caso de la prueba en POCO: solo el año llegó al anuncio.
        val faltantes = AdCompleteness.faltantes(
            marcaModelo = "",
            anio = "2007",
            precio = "",
            whatsapp = ""
        )
        assertEquals(listOf("precio", "WhatsApp"), faltantes)
        assertEquals(
            "Tu anuncio saldrá incompleto: falta precio y WhatsApp. " +
                "Sin WhatsApp, quien lo vea no podrá escribirte.",
            AdCompleteness.mensaje(faltantes)
        )
    }

    @Test
    fun sinTituloNiDatos_avisaLosTres() {
        val faltantes = AdCompleteness.faltantes("", "", "", "")
        assertEquals(
            listOf("marca/modelo o año", "precio", "WhatsApp"),
            faltantes
        )
        assertEquals(
            "Tu anuncio saldrá incompleto: falta marca/modelo o año, precio y WhatsApp. " +
                "Sin WhatsApp, quien lo vea no podrá escribirte.",
            AdCompleteness.mensaje(faltantes)
        )
    }

    @Test
    fun soloFaltaPrecio_mensajeSinNotaDeWhatsapp() {
        val faltantes = AdCompleteness.faltantes(
            marcaModelo = "Carro de ejemplo",
            anio = "",
            precio = "",
            whatsapp = "5501234567"
        )
        assertEquals(listOf("precio"), faltantes)
        assertEquals(
            "Tu anuncio saldrá incompleto: falta precio.",
            AdCompleteness.mensaje(faltantes)
        )
    }

    @Test
    fun espaciosNoCuentanComoDato() {
        val faltantes = AdCompleteness.faltantes("  ", " ", "  ", " ")
        assertEquals(3, faltantes.size)
    }
}
