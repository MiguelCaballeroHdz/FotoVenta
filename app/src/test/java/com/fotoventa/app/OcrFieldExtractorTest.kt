package com.fotoventa.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Pruebas de la extracción de campos del OCR (SPEC-02).
 * Datos ficticios y genéricos. Requieren la dependencia de pruebas
 * que agrega el PR #1; este PR va después en la fila de fusión.
 */
class OcrFieldExtractorTest {

    @Test
    fun hojaCompleta_extraeLosCuatroCampos() {
        val fields = OcrFieldExtractor.extract(
            "Modelo 2019\nPrecio: \$150,000\n85,000 km\nWhatsApp 550 123 4567"
        )
        assertEquals("150,000", fields.precio)
        assertEquals("85,000", fields.km)
        assertEquals("2019", fields.anio)
        assertEquals("5501234567", fields.whatsapp)
    }

    @Test
    fun kilometrajeNoSeConfundeConPrecio() {
        // Antes el primer número grande salía como precio.
        val fields = OcrFieldExtractor.extract("85,000 km, modelo 2019")
        assertEquals("85,000", fields.km)
        assertNull(fields.precio)
        assertEquals("2019", fields.anio)
    }

    @Test
    fun whatsappNoSeConfundeConPrecio() {
        val fields = OcrFieldExtractor.extract("Informes al 5501234567")
        assertEquals("5501234567", fields.whatsapp)
        assertNull(fields.precio)
    }

    @Test
    fun whatsappConPrefijoYGuiones_seNormalizaADiezDigitos() {
        val fields = OcrFieldExtractor.extract("+52 550-123-4567")
        assertEquals("5501234567", fields.whatsapp)
    }

    @Test
    fun anioFueraDeRango_noSePropone() {
        // SPEC-02: año entre 1980 y 2026.
        assertNull(OcrFieldExtractor.extract("Telefono 1234").anio)
        assertNull(OcrFieldExtractor.extract("Codigo 1975").anio)
    }

    @Test
    fun precioSinEtiqueta_numeroGrandeSuelto() {
        val fields = OcrFieldExtractor.extract("Se vende, 150000 a tratar")
        assertEquals("150000", fields.precio)
    }

    @Test
    fun precioEnPesos() {
        val fields = OcrFieldExtractor.extract("120000 pesos")
        assertEquals("120000", fields.precio)
    }

    @Test
    fun hojaConConfusionesDelOcr_extraeSinCruzarCampos() {
        // La lectura que reportó Miguel: letras cambiadas en la hoja.
        val fields = OcrFieldExtractor.extract(
            "Se vende carro modelo 2O19\nPrecio: \$15O,OOO a tratar\n" +
                "85,0O0 krn, transmision automatica\nInformes al 55O 123 4567"
        )
        assertEquals("150,000", fields.precio)
        assertEquals("85,000", fields.km)
        assertEquals("2019", fields.anio)
        assertEquals("5501234567", fields.whatsapp)
    }

    @Test
    fun precioEnMil_seConvierte() {
        val fields = OcrFieldExtractor.extract("Se vende, 150 mil pesos")
        assertEquals("150,000", fields.precio)
    }

    @Test
    fun whatsappConPuntos_seNormaliza() {
        val fields = OcrFieldExtractor.extract("WhatsApp 550.123.4567")
        assertEquals("5501234567", fields.whatsapp)
    }

    @Test
    fun kilometrajeConEtiquetaConfundida_noSaleComoPrecio() {
        val fields = OcrFieldExtractor.extract("Kil0metraje: 85,000")
        assertEquals("85,000", fields.km)
        assertNull(fields.precio)
    }

    @Test
    fun textoVacioOSinDatos_todoNulo() {
        val vacio = OcrFieldExtractor.extract("")
        assertNull(vacio.precio)
        assertNull(vacio.km)
        assertNull(vacio.anio)
        assertNull(vacio.whatsapp)

        val sinDatos = OcrFieldExtractor.extract("Se vende carro en buen estado")
        assertNull(sinDatos.precio)
        assertNull(sinDatos.km)
        assertNull(sinDatos.anio)
        assertNull(sinDatos.whatsapp)
    }
}

