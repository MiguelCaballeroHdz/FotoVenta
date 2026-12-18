package com.fotoventa.app

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Pruebas de la limpieza prudente del texto OCR (SPEC-02).
 * Datos ficticios y genéricos. Requieren la dependencia de pruebas
 * que agrega el PR #1; este PR va después en la fila de fusión.
 */
class OcrTextCleanerTest {

    @Test
    fun precioConLetrasConfundidas_seNormaliza() {
        assertEquals("Precio: \$150,000", OcrTextCleaner.clean("Precio: \$15O,OOO"))
        assertEquals("85,000 km", OcrTextCleaner.clean("85,0O0 km"))
    }

    @Test
    fun anioConOConfundida_seNormaliza() {
        assertEquals("Modelo 2019", OcrTextCleaner.clean("Modelo 2O19"))
    }

    @Test
    fun whatsappConOConfundida_seNormaliza() {
        assertEquals("550 123 4567", OcrTextCleaner.clean("55O 123 4567"))
    }

    @Test
    fun acentosDelVocabulario_seRestauran() {
        assertEquals(
            "Transmisión automática, ubicación céntrica",
            OcrTextCleaner.clean("Transmision automatica, ubicacion centrica")
        )
    }

    @Test
    fun digitosPorLetrasEnPalabras_seDeshacen() {
        assertEquals("Kilometraje", OcrTextCleaner.clean("Kil0metraje"))
        assertEquals("transmisión", OcrTextCleaner.clean("transrnision"))
    }

    @Test
    fun etiquetaKmConfundida_seCorrige() {
        assertEquals("85,000 km", OcrTextCleaner.clean("85,000 krn"))
    }

    @Test
    fun palabraDesconocida_quedaIntacta() {
        // Sin certeza no se toca: el usuario corrige en pantalla.
        assertEquals("Xochimilco 123", OcrTextCleaner.clean("Xochimilco 123"))
        assertEquals("O", OcrTextCleaner.clean("O"))
    }

    @Test
    fun sugerencias_noTocanElTextoLiteral() {
        // Corrección POCO 2026-12-17: nada se sustituye en silencio.
        // Las sugerencias nombran la palabra leída, la propuesta y su
        // rango en el texto literal; aplicarlas es decisión del usuario.
        val literal = "Precio: \$15O,OOO, transmision automatica"
        val sugerencias = OcrTextCleaner.sugerencias(literal)
        assertEquals(3, sugerencias.size)
        assertEquals("\$15O,OOO,", sugerencias[0].original)
        assertEquals("\$150,000,", sugerencias[0].sugerida)
        assertEquals("transmision", sugerencias[1].original)
        assertEquals("transmisión", sugerencias[1].sugerida)
        assertEquals("automatica", sugerencias[2].original)
        assertEquals("automática", sugerencias[2].sugerida)
        // Cada rango apunta a la palabra original dentro del literal.
        for (sugerencia in sugerencias) {
            assertEquals(sugerencia.original, literal.substring(sugerencia.rango))
        }
    }

    @Test
    fun sugerencias_textoLimpioSinPropuestas() {
        assertEquals(
            emptyList<OcrTextCleaner.Sugerencia>(),
            OcrTextCleaner.sugerencias("Se vende carro, precio firme")
        )
        assertEquals(
            emptyList<OcrTextCleaner.Sugerencia>(),
            OcrTextCleaner.sugerencias("")
        )
    }

    @Test
    fun sugerencias_palabraDesconocidaNoSePropone() {
        // Lo que no es del vocabulario queda literal: el usuario
        // decide en la revisión si era otra palabra.
        assertEquals(
            emptyList<OcrTextCleaner.Sugerencia>(),
            OcrTextCleaner.sugerencias("Xochimilco 123")
        )
    }

    @Test
    fun fraseDeHojaAntesYDespues() {
        val leido = "Se vende carro modelo 2O19\nPrecio: \$15O,OOO a tratar\n" +
            "85,0O0 krn, transmision automatica\nInformes al 55O 123 4567"
        val limpio = "Se vende carro modelo 2019\nPrecio: \$150,000 a tratar\n" +
            "85,000 km, transmisión automática\nInformes al 550 123 4567"
        assertEquals(limpio, OcrTextCleaner.clean(leido))
    }
}
