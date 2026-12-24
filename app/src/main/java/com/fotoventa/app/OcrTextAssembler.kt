package com.fotoventa.app

/**
 * Arma el texto final desde las líneas que detecta ML Kit (SPEC-02).
 *
 * ML Kit entrega bloques y líneas con su caja (bounding box), pero el
 * orden de los bloques no siempre es el orden de lectura: en una hoja
 * con dos columnas o datos sueltos, `result.text` puede mezclar frases
 * y hacerlas inentendibles. Aquí las líneas se ordenan por posición:
 * primero por renglón (arriba→abajo) y dentro del renglón por columna
 * (izquierda→derecha), y se unen con espacios y saltos de línea.
 *
 * Lógica pura (sin Android) para poder probarla con pruebas automáticas.
 */
object OcrTextAssembler {

    /** Una línea detectada: texto, caja en píxeles y confianza 0..1. */
    data class Line(
        val text: String,
        val left: Int,
        val top: Int,
        val right: Int,
        val bottom: Int,
        val confidence: Float = 0f
    ) {
        val height: Int get() = (bottom - top).coerceAtLeast(1)
        val centerY: Int get() = (top + bottom) / 2
    }

    /**
     * Resultado: texto armado, confianza promedio ponderada por
     * caracteres y los rangos (en el texto final) de las líneas que
     * el reconocedor leyó con baja confianza. Esos rangos se marcan
     * en la pantalla de revisión para que el usuario sepa qué
     * renglones revisar con cuidado (corrección POCO 2026-12-17).
     */
    data class Assembled(
        val text: String,
        val confidence: Float,
        val rangosDudosos: List<IntRange> = emptyList()
    )

    // Bajo esta confianza una línea se considera dudosa (la misma
    // franja que la pantalla ya usaba para avisar «lectura dudosa»).
    private const val CONFIANZA_DUDOSA = 0.70f

    fun assemble(lines: List<Line>): Assembled {
        val limpias = lines
            .map { it.copy(text = it.text.trim()) }
            .filter { it.text.isNotEmpty() }
        if (limpias.isEmpty()) return Assembled("", 0f)

        val renglones = agruparEnRenglones(limpias)
        val texto = StringBuilder()
        val rangosDudosos = mutableListOf<IntRange>()
        var anterior: String? = null
        for (renglon in renglones) {
            val segmentos = renglon.sortedBy { it.left }
            val linea = segmentos.joinToString(" ") { it.text }.trim()
            if (linea.isEmpty()) continue
            val prev = anterior
            if (prev != null) {
                // Palabra partida con guion al final del renglón: se une
                // sin espacio ni guion ("transmi-" + "sión" → "transmisión").
                if (prev.endsWith("-") && linea.firstOrNull()?.isLowerCase() == true) {
                    texto.setLength(texto.length - 1)
                    // El guion borrado acorta el último rango dudoso si
                    // lo incluía, para que siga apuntando a su palabra.
                    val ultimo = rangosDudosos.lastOrNull()
                    if (ultimo != null && ultimo.last >= texto.length) {
                        rangosDudosos[rangosDudosos.lastIndex] =
                            ultimo.first..(ultimo.last - 1)
                    }
                } else {
                    texto.append("\n")
                }
            }
            // Cada segmento conserva su rango en el texto final; los de
            // baja confianza se anotan como dudosos.
            var desplazamiento = texto.length
            for (segmento in segmentos) {
                if (segmento.text.isEmpty()) continue
                val fin = desplazamiento + segmento.text.length - 1
                if (segmento.confidence > 0f && segmento.confidence < CONFIANZA_DUDOSA) {
                    rangosDudosos += desplazamiento..fin
                }
                desplazamiento = fin + 2 // el espacio que une segmentos
            }
            texto.append(linea)
            anterior = linea
        }

        return Assembled(texto.toString().trim(), confianzaPromedio(limpias), rangosDudosos)
    }

    /**
     * Agrupa líneas que comparten renglón: sus centros verticales caen
     * dentro de la altura típica de línea. Dentro del renglón manda la
     * posición horizontal; entre renglones, la vertical.
     */
    private fun agruparEnRenglones(lines: List<Line>): List<List<Line>> {
        val ordenadas = lines.sortedWith(compareBy({ it.centerY }, { it.left }))
        val renglones = mutableListOf<MutableList<Line>>()
        for (linea in ordenadas) {
            val renglon = renglones.lastOrNull()
            val tolerancia = maxOf(linea.height, renglon?.maxOfOrNull { it.height } ?: 0) / 2
            if (renglon != null &&
                kotlin.math.abs(linea.centerY - renglon.map { it.centerY }.average()) <= tolerancia
            ) {
                renglon += linea
            } else {
                renglones += mutableListOf(linea)
            }
        }
        return renglones
    }

    /** Confianza promedio ponderada por longitud; 0 si ML Kit no la da. */
    private fun confianzaPromedio(lines: List<Line>): Float {
        val conConfianza = lines.filter { it.confidence > 0f }
        if (conConfianza.isEmpty()) return 0f
        val totalChars = conConfianza.sumOf { it.text.length }.coerceAtLeast(1)
        val suma = conConfianza.sumOf { (it.confidence * it.text.length).toDouble() }
        return (suma / totalChars).toFloat()
    }
}
