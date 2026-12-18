package com.fotoventa.app

/**
 * Extracción de campos desde el texto OCR de la hoja (SPEC-02).
 *
 * Lógica pura (sin Android) para poder probarla con pruebas automáticas.
 * Solo propone valores: si algo no se detecta con confianza, devuelve null
 * y el usuario lo escribe a mano en la plantilla. Nunca bloquea el flujo.
 *
 * Orden de detección: WhatsApp y kilometraje primero, porque sus números
 * son los que antes se confundían con precio o año (un teléfono de 10
 * dígitos o un "85,000 km" salían como precio). Cada número ya asignado
 * queda "ocupado" y no se reutiliza para otro campo.
 */
object OcrFieldExtractor {

    data class Fields(
        val precio: String? = null,
        val km: String? = null,
        val anio: String? = null,
        val whatsapp: String? = null
    )

    // SPEC-02: año de 4 dígitos entre 1980 y 2026.
    private const val ANIO_MIN = 1980
    private const val ANIO_MAX = 2026

    // Número con separadores de miles opcionales: 85000, 85,000, 85.000
    private const val NUM = """\d{1,3}(?:[.,]\d{3})+|\d+"""

    // WhatsApp: 10 dígitos seguidos, agrupados 3-3-4 con espacio, guion
    // o punto, con prefijo +52 opcional. No debe ser parte de un número
    // más largo.
    private val WHATSAPP = Regex(
        """(?<!\d)(?:\+?52[\s.-]?)?(\d{3})[\s.-](\d{3})[\s.-](\d{4})(?!\d)""" +
            """|(?<!\d)(?:\+?52)?(\d{10})(?!\d)"""
    )

    // Kilometraje: número seguido de km/kms (o "krn", la confusión típica
    // del OCR), o etiqueta kilometraje/km.
    private val KM = Regex(
        """(?i)(?<!\d)($NUM)\s*(?:km|krn|kms|kilometros|kilómetros)\b""" +
            """|(?i)(?:kilometraje|km|krn)\s*[:\-]?\s*($NUM)(?!\d)"""
    )

    // Precio en "mil": "150 mil" o "150 mil pesos" es explícito en la
    // hoja; se convierte a 150,000 sin inventar nada.
    private val PRECIO_MIL = Regex(
        """(?i)(?<!\d)(\d{1,3})\s*mil\b(?:\s*(?:pesos|mxn))?"""
    )

    // Precio con señal clara: signo $, etiqueta precio, o pesos/mxn.
    private val PRECIO_ETIQUETADO = Regex(
        """(?i)\$\s*($NUM)(?!\d)""" +
            """|(?i)precio\s*[:\-]?\s*\$?\s*($NUM)(?!\d)""" +
            """|(?i)(?<!\d)($NUM)\s*(?:pesos|mxn)\b"""
    )

    // Precio sin etiqueta: número grande suelto (5 a 7 dígitos, con o sin
    // separadores). Un año tiene 4 dígitos y un WhatsApp 10, así que no
    // se confunden; el kilometraje ya quedó ocupado antes.
    private val PRECIO_SUELTO = Regex("""(?<!\d)($NUM)(?!\d)""")

    private val ANIO = Regex("""(?<!\d)(\d{4})(?!\d)""")

    fun extract(textoOriginal: String): Fields {
        if (textoOriginal.isBlank()) return Fields()
        // La extracción trabaja sobre el texto con las confusiones
        // típicas del OCR ya deshechas (O por 0 en tokens numéricos,
        // "kil0metraje", acentos del vocabulario). El texto que ve el
        // usuario no cambia por esto: solo se proponen campos.
        val text = OcrTextCleaner.clean(textoOriginal)
        val ocupados = mutableListOf<IntRange>()

        val whatsapp = WHATSAPP.find(text)?.let { match ->
            ocupados += match.range
            val digitos = match.value.filter { it.isDigit() }
            // Quita el prefijo de país si vino incluido.
            if (digitos.length == 12 && digitos.startsWith("52")) {
                digitos.drop(2)
            } else {
                digitos
            }
        }

        val km = KM.find(text)?.let { match ->
            ocupados += match.range
            primerGrupo(match)
        }

        val precio = buscarPrecio(text, ocupados)

        val anio = ANIO.findAll(text)
            .firstOrNull { match ->
                val valor = match.groupValues[1].toIntOrNull() ?: 0
                valor in ANIO_MIN..ANIO_MAX && !traslapa(match.range, ocupados)
            }
            ?.also { ocupados += it.range }
            ?.groupValues?.get(1)

        return Fields(precio = precio, km = km, anio = anio, whatsapp = whatsapp)
    }

    private fun buscarPrecio(text: String, ocupados: MutableList<IntRange>): String? {
        PRECIO_MIL.findAll(text).firstOrNull { !traslapa(it.range, ocupados) }
            ?.let { match ->
                ocupados += match.range
                val miles = match.groupValues[1].toLongOrNull() ?: return@let null
                return formatearMiles(miles * 1000)
            }
        PRECIO_ETIQUETADO.findAll(text).firstOrNull { !traslapa(it.range, ocupados) }
            ?.let { match ->
                ocupados += match.range
                return primerGrupo(match)
            }
        // Sin etiqueta: el número suelto más grande de 5 a 7 dígitos.
        return PRECIO_SUELTO.findAll(text)
            .filter { match ->
                val digitos = match.groupValues[1].count { it.isDigit() }
                digitos in 5..7 && !traslapa(match.range, ocupados)
            }
            .maxByOrNull { it.groupValues[1].filter { c -> c.isDigit() }.toLongOrNull() ?: 0L }
            ?.also { ocupados += it.range }
            ?.groupValues?.get(1)
    }

    /** 150000 → "150,000", el formato que ya usa la hoja y la plantilla. */
    private fun formatearMiles(valor: Long): String =
        valor.toString().reversed().chunked(3).joinToString(",").reversed()

    private fun primerGrupo(match: MatchResult): String? =
        match.groupValues.drop(1).firstOrNull { it.isNotEmpty() }

    private fun traslapa(rango: IntRange, ocupados: List<IntRange>): Boolean =
        ocupados.any { rango.first <= it.last && it.first <= rango.last }
}

