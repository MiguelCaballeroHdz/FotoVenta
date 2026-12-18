package com.fotoventa.app

/**
 * Revisión de completitud del anuncio antes de generar o enviar.
 *
 * Corrección de la prueba en POCO del 2026-12-17: con los campos
 * vacíos salió un anuncio incompleto («2007» y texto suelto) sin
 * ningún aviso. SPEC-05 dice que los campos vacíos no aparecen en
 * el anuncio; eso se conserva. Lo nuevo es avisar antes: si falta
 * un dato esencial, la app lo dice y el usuario decide si genera
 * así o vuelve a llenar. Nunca bloquea (SPEC-02: sin validación
 * que bloquee).
 *
 * Esenciales: título (marca/modelo o año), precio y WhatsApp.
 * Kilometraje, ubicación y descripción son opcionales.
 *
 * Lógica pura (sin Android) para poder probarla con pruebas
 * automáticas.
 */
object AdCompleteness {

    /** Nombres de los datos esenciales que faltan, en orden de aviso. */
    fun faltantes(
        marcaModelo: String,
        anio: String,
        precio: String,
        whatsapp: String
    ): List<String> {
        val faltan = mutableListOf<String>()
        if (marcaModelo.isBlank() && anio.isBlank()) faltan += "marca/modelo o año"
        if (precio.isBlank()) faltan += "precio"
        if (whatsapp.isBlank()) faltan += "WhatsApp"
        return faltan
    }

    /** Aviso para el usuario, con la consecuencia de cada hueco. */
    fun mensaje(faltantes: List<String>): String {
        if (faltantes.isEmpty()) return ""
        val lista = when (faltantes.size) {
            1 -> faltantes[0]
            else -> faltantes.dropLast(1).joinToString(", ") + " y " + faltantes.last()
        }
        val base = "Tu anuncio saldrá incompleto: falta $lista."
        return if ("WhatsApp" in faltantes) {
            base + " Sin WhatsApp, quien lo vea no podrá escribirte."
        } else {
            base
        }
    }
}
