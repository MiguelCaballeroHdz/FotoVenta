package com.fotoventa.app

/**
 * Texto del anuncio, formato exacto de SPEC-05. Campos vacíos no aparecen.
 * Lógica pura (sin Android) para poder probarla con pruebas automáticas.
 */
object AdTextBuilder {

    fun build(
        marcaModelo: String,
        anio: String,
        precio: String,
        ubicacion: String,
        km: String,
        whatsapp: String,
        descripcion: String,
        isPremium: Boolean
    ): String {
        val lines = mutableListOf<String>()
        titleLine(marcaModelo, anio)?.let { lines += it }
        if (precio.isNotBlank()) lines += "💰 Precio: $${precio.trim()}"
        if (ubicacion.isNotBlank()) lines += "📍 Ubicación: ${ubicacion.trim()}"
        if (km.isNotBlank()) lines += "🛣️ Kilometraje: ${km.trim()} km"
        if (whatsapp.isNotBlank()) lines += "📱 WhatsApp: ${whatsapp.trim()}"
        if (descripcion.isNotBlank()) {
            lines += ""
            lines += descripcion.trim()
        }
        if (!isPremium) {
            lines += ""
            lines += "Hecho con FotoVenta"
        }
        return lines.joinToString("\n")
    }

    /**
     * Título SPEC-05: "🚗 [Marca / modelo / año]".
     * El año sale aunque no haya marca/modelo, y no se duplica si el
     * usuario ya lo escribió dentro de marca/modelo.
     */
    private fun titleLine(marcaModelo: String, anio: String): String? {
        val marca = marcaModelo.trim()
        val year = anio.trim()
        return when {
            marca.isEmpty() && year.isEmpty() -> null
            marca.isEmpty() -> "🚗 $year"
            year.isEmpty() -> "🚗 $marca"
            marca.split(Regex("\\s+")).contains(year) -> "🚗 $marca"
            else -> "🚗 $marca $year"
        }
    }
}
