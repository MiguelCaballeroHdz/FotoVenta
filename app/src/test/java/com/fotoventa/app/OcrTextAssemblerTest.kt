package com.fotoventa.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas del armado en orden de lectura (SPEC-02): las líneas de
 * ML Kit se ordenan por renglón y columna antes de unirlas.
 * Datos ficticios. Requieren la dependencia de pruebas del PR #1.
 */
class OcrTextAssemblerTest {

    private fun linea(texto: String, left: Int, top: Int, conf: Float = 0.9f) =
        OcrTextAssembler.Line(texto, left, top, left + texto.length * 10, top + 20, conf)

    @Test
    fun lineasDesordenadas_seArmanEnOrdenDeLectura() {
        val resultado = OcrTextAssembler.assemble(
            listOf(
                linea("85,000 km", 10, 60),
                linea("Se vende carro", 10, 10),
                linea("Precio: \$150,000", 10, 35)
            )
        )
        assertEquals(
            "Se vende carro\nPrecio: \$150,000\n85,000 km",
            resultado.text
        )
    }

    @Test
    fun dosColumnasEnElMismoRenglon_seUnenIzquierdaADerecha() {
        val resultado = OcrTextAssembler.assemble(
            listOf(
                linea("2019", 220, 10),
                linea("Modelo:", 10, 10),
                linea("Automático", 220, 40),
                linea("Transmisión:", 10, 40)
            )
        )
        assertEquals("Modelo: 2019\nTransmisión: Automático", resultado.text)
    }

    @Test
    fun palabraPartidaConGuion_seUneSinGuion() {
        val resultado = OcrTextAssembler.assemble(
            listOf(
                linea("Transmi-", 10, 10),
                linea("sión automática", 10, 35)
            )
        )
        assertEquals("Transmisión automática", resultado.text)
    }

    @Test
    fun confianzaSePromediaPonderada() {
        val resultado = OcrTextAssembler.assemble(
            listOf(
                linea("Precio", 10, 10, 1.0f),
                linea("km", 10, 40, 0.5f)
            )
        )
        assertTrue(resultado.confidence in 0.8f..0.9f)
    }

    @Test
    fun lineaDeBajaConfianza_quedaMarcadaDudosa() {
        // Corrección POCO 2026-12-17: la revisión marca los renglones
        // dudosos para que el usuario sepa qué revisar.
        val resultado = OcrTextAssembler.assemble(
            listOf(
                linea("Se vende carro", 10, 10, 0.95f),
                linea("CLIMA", 10, 40, 0.42f),
                linea("Precio: \$150,000", 10, 70, 0.9f)
            )
        )
        assertEquals(1, resultado.rangosDudosos.size)
        assertEquals("CLIMA", resultado.text.substring(resultado.rangosDudosos[0]))
    }

    @Test
    fun confianzaAltaOSinDato_nadaDudoso() {
        val resultado = OcrTextAssembler.assemble(
            listOf(
                linea("Se vende carro", 10, 10, 0.95f),
                linea("Sin confianza del reconocedor", 10, 40, 0f)
            )
        )
        assertEquals(emptyList<IntRange>(), resultado.rangosDudosos)
    }

    @Test
    fun dudosaConGuionDePartida_rangoSigueApuntando() {
        val resultado = OcrTextAssembler.assemble(
            listOf(
                linea("Transmi-", 10, 10, 0.5f),
                linea("sión automática", 10, 35, 0.95f)
            )
        )
        assertEquals("Transmisión automática", resultado.text)
        assertEquals(1, resultado.rangosDudosos.size)
        assertEquals("Transmi", resultado.text.substring(resultado.rangosDudosos[0]))
    }

    @Test
    fun sinLineas_textoVacio() {
        val resultado = OcrTextAssembler.assemble(emptyList())
        assertEquals("", resultado.text)
        assertEquals(0f, resultado.confidence)
    }
}
