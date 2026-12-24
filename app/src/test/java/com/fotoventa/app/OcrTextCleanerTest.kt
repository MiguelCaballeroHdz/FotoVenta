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
    fun fraseDeHojaAntesYDespues() {
        val leido = "Se vende carro modelo 2O19\nPrecio: \$15O,OOO a tratar\n" +
            "85,0O0 krn, transmision automatica\nInformes al 55O 123 4567"
        val limpio = "Se vende carro modelo 2019\nPrecio: \$150,000 a tratar\n" +
            "85,000 km, transmisión automática\nInformes al 550 123 4567"
        assertEquals(limpio, OcrTextCleaner.clean(leido))
    }
}
