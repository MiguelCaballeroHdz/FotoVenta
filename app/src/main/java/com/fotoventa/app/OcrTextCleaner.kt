package com.fotoventa.app

import java.text.Normalizer

/**
 * Sugerencias de corrección sobre el texto que devuelve el OCR (SPEC-02).
 *
 * El texto que ve y edita el usuario es el literal que leyó el OCR:
 * aquí ya no se sustituye ninguna palabra en silencio (corrección de
 * la prueba en POCO del 2026-12-17: «los textos no los pone como
 * son»). Las reglas de siempre (confusiones típicas de la lectura
 * automática) ahora producen sugerencias visibles que el usuario
 * aplica o descarta en la pantalla de revisión; lo que el usuario
 * deje escrito manda.
 *
 * Reglas para sugerir (las mismas de la limpieza prudente):
 * 1. Tokens numéricos con letras confundidas (la O por el 0, la l por
 *    el 1) se normalizan solo si el token ya trae dígitos suficientes
 *    para que la lectura sea inequívoca ("15O,OOO" → "150,000").
 * 2. Palabras del vocabulario de la hoja y de autos: se restaura el
 *    acento y se deshacen confusiones de dígitos por letras
 *    ("kil0metraje" → "kilometraje", "transrnision" → "transmisión").
 * 3. Todo lo demás queda tal cual lo leyó el OCR, sin sugerencia.
 *
 * [clean] sigue existiendo solo como herramienta interna de la
 * extracción de campos (proponer precio/km/año), nunca para cambiar
 * el texto mostrado. Lógica pura (sin Android) para poder probarla
 * con pruebas automáticas.
 */
object OcrTextCleaner {

    // Vocabulario de la hoja y de autos: forma sin acento → forma correcta.
    private val DICCIONARIO: Map<String, String> = mapOf(
        "kilometros" to "kilómetros", "ubicacion" to "ubicación", "transmision" to "transmisión", "automatico" to "automático", 
        "automatica" to "automática", "estandar" to "estándar", "mecanico" to "mecánico", "electrico" to "eléctrico", 
        "electricos" to "eléctricos", "ano" to "año", "dueno" to "dueño", "unico" to "único", 
        "unica" to "única", "verificacion" to "verificación", "circulacion" to "circulación", "direccion" to "dirección", 
        "hidraulica" to "hidráulica", "suspension" to "suspensión", "bateria" to "batería", "diesel" to "diésel", 
        "hibrido" to "híbrido", "sedan" to "sedán", "telefono" to "teléfono", "garantia" to "garantía", 
        "dias" to "días", "manana" to "mañana", "precio" to "precio", "kilometraje" to "kilometraje", 
        "vidrios" to "vidrios", "seguros" to "seguros", "espejos" to "espejos", "rines" to "rines", 
        "llantas" to "llantas", "motor" to "motor", "modelo" to "modelo", "marca" to "marca", 
        "factura" to "factura", "original" to "original", "agencia" to "agencia", "refacturado" to "refacturado", 
        "papeles" to "papeles", "tenencia" to "tenencia", "placas" to "placas", "tarjeta" to "tarjeta", 
        "aire" to "aire", "acondicionado" to "acondicionado", "frenos" to "frenos", "alternador" to "alternador", 
        "marcha" to "marcha", "clutch" to "clutch", "velocidades" to "velocidades", "cilindros" to "cilindros", 
        "gasolina" to "gasolina", "millas" to "millas", "trato" to "trato", "tratar" to "tratar", 
        "vende" to "vende", "venta" to "venta", "carro" to "carro", "auto" to "auto", 
        "camioneta" to "camioneta", "pickup" to "pickup", "hatchback" to "hatchback", "informes" to "informes", 
        "whatsapp" to "whatsapp", "celular" to "celular", "contacto" to "contacto", "zona" to "zona", 
        "ciudad" to "ciudad", "estado" to "estado", "negociable" to "negociable", "firme" to "firme", 
        "urge" to "urge", "oportunidad" to "oportunidad", "excelente" to "excelente", "bueno" to "bueno", 
        "buen" to "buen", "impecable" to "impecable", "seminuevo" to "seminuevo", "usado" to "usado", 
        "nuevo" to "nuevo", "meses" to "meses", "semana" to "semana", "se" to "se", 
        "en" to "en", "de" to "de", "con" to "con", "sin" to "sin", 
        "por" to "por", "para" to "para", "muy" to "muy", "todo" to "todo", 
        "todos" to "todos", "pagado" to "pagado", "corriente" to "corriente", "listo" to "listo", 
        "lista" to "lista", "centrica" to "céntrica", "centro" to "centro",
        "cerca" to "cerca", "metro" to "metro"
    )

    // Etiquetas que el OCR confunde seguido junto a un número.
    private val ETIQUETAS = mapOf(
        "krn" to "km", "kn" to "km", "krr" to "km", "km." to "km"
    )

    private val TOKEN = Regex("""\S+""")
    private val NUMERICO_CONFUNDIDO = Regex("""^[\d.,]*[OoIl|][\dOoIl|.,]*$""")

    /**
     * Una corrección propuesta sobre el texto literal: la palabra tal
     * como salió del OCR, la forma sugerida y dónde está en el texto.
     * Nada se aplica sin que el usuario lo pida en la revisión.
     */
    data class Sugerencia(
        val original: String,
        val sugerida: String,
        val rango: IntRange
    )

    /**
     * Sugerencias sobre el texto literal, en orden de aparición.
     * El rango apunta al texto recibido, sin recortes ni reacomodos:
     * aplicar una sugerencia reemplaza exactamente ese rango.
     */
    fun sugerencias(text: String): List<Sugerencia> {
        if (text.isBlank()) return emptyList()
        val resultado = mutableListOf<Sugerencia>()
        for (match in TOKEN.findAll(text)) {
            val corregido = limpiarToken(match.value)
            if (corregido != match.value) {
                resultado += Sugerencia(match.value, corregido, match.range)
            }
        }
        return resultado
    }

    /**
     * Texto con las sugerencias aplicadas. Solo para uso interno de
     * la extracción de campos; el texto que ve el usuario es el
     * literal y cambia únicamente con su mano o con su «Usar».
     */
    fun clean(text: String): String {
        if (text.isBlank()) return text
        return text.lineSequence().joinToString("\n") { linea ->
            TOKEN.replace(linea) { match -> limpiarToken(match.value) }
        }.replace(Regex("""[ \t]{2,}"""), " ").trim()
    }

    private fun limpiarToken(token: String): String {
        // Separa la puntuación pegada para corregir solo el núcleo.
        val inicio = token.indexOfFirst { it.isLetterOrDigit() || it == '$' }
        if (inicio < 0) return token
        val fin = token.indexOfLast { it.isLetterOrDigit() }
        if (fin < inicio) return token
        val prefijo = token.substring(0, inicio)
        val nucleo = token.substring(inicio, fin + 1)
        val sufijo = token.substring(fin + 1)
        return prefijo + corregirNucleo(nucleo) + sufijo
    }

    private fun corregirNucleo(nucleo: String): String {
        // 1) Token numérico con letras confundidas: solo si ya trae al
        //    menos dos dígitos reales, para no inventar cifras. El signo
        //    $ pegado al precio no estorba ("$15O,OOO" → "$150,000").
        val sinSigno = nucleo.removePrefix("$")
        if (NUMERICO_CONFUNDIDO.matches(sinSigno) && sinSigno.count { it.isDigit() } >= 2) {
            val normalizado = sinSigno.map { c ->
                when (c) {
                    'O', 'o' -> '0'
                    'I', 'l', '|' -> '1'
                    else -> c
                }
            }.joinToString("")
            return if (nucleo.startsWith("$")) "$" + normalizado else normalizado
        }

        val minuscula = nucleo.lowercase()
        ETIQUETAS[minuscula]?.let { return it }

        // 2) Palabra del vocabulario, con o sin acento en la lectura.
        val sinAcento = sinAcentos(minuscula)
        DICCIONARIO[sinAcento]?.let { return respetarMayuscula(nucleo, it) }

        // 3) Confusiones de dígitos por letras dentro de una palabra:
        //    solo se acepta si el resultado es una palabra del vocabulario.
        for (candidata in candidatas(minuscula)) {
            DICCIONARIO[sinAcentos(candidata)]?.let { return respetarMayuscula(nucleo, it) }
        }
        return nucleo
    }

    /** Variantes de una palabra deshaciendo confusiones típicas del OCR. */
    private fun candidatas(palabra: String): List<String> {
        val variantes = mutableSetOf<String>()
        val conLetras = palabra.map { c ->
            when (c) {
                '0' -> 'o'
                '1' -> 'l'
                '5' -> 's'
                '8' -> 'b'
                '3' -> 'e'
                else -> c
            }
        }.joinToString("")
        if (conLetras != palabra) variantes += conLetras
        // "rn" se lee seguido donde va una "m" (y al revés en manuscrita).
        if (palabra.contains("rn")) variantes += palabra.replace("rn", "m")
        if (conLetras.contains("rn")) variantes += conLetras.replace("rn", "m")
        // La i y la l se confunden en letra manuscrita.
        if (palabra.contains('1')) variantes += palabra.replace('1', 'i')
        return variantes.toList()
    }

    private fun respetarMayuscula(original: String, corregida: String): String =
        if (original.firstOrNull()?.isUpperCase() == true) {
            corregida.replaceFirstChar { it.uppercaseChar() }
        } else {
            corregida
        }

    private fun sinAcentos(texto: String): String =
        Normalizer.normalize(texto, Normalizer.Form.NFD)
            .replace(Regex("""\p{Mn}+"""), "")
}
