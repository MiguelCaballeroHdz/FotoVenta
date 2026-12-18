package com.fotoventa.app

/**
 * Lógica pura del límite diario gratis (SPEC-03), separada de
 * SharedPreferences para poder probarla sin Android.
 *
 * Gratis: 3 anuncios generados por día, reinicia a medianoche local
 * (la fecha la calcula quien llama, en hora local del dispositivo).
 * Al llegar al límite, ver el interstitial desbloquea 1 anuncio extra
 * ese día; cada extra cuesta otro interstitial. Premium: sin límite.
 */
object DailyLimitPolicy {

    const val FREE_LIMIT_PER_DAY = 3

    data class State(
        val date: String,
        val count: Int,
        val extraUnlocked: Boolean
    )

    /**
     * Estado válido para [today]: si la fecha guardada es de otro día
     * (o está vacía o dañada), el contador y el extra se reinician.
     * Un contador negativo (dato dañado) se trata como 0.
     */
    fun normalized(state: State, today: String): State =
        if (state.date != today) {
            State(date = today, count = 0, extraUnlocked = false)
        } else {
            state.copy(count = state.count.coerceAtLeast(0))
        }

    fun canGenerate(state: State, isPremium: Boolean, today: String): Boolean {
        if (isPremium) return true
        val current = normalized(state, today)
        return current.count < FREE_LIMIT_PER_DAY || current.extraUnlocked
    }

    /**
     * Registra una generación. Devuelve el estado nuevo a guardar, o
     * null si no hay nada que guardar: Premium no consume contador y
     * una generación bloqueada por el límite no suma.
     *
     * El extra desbloqueado solo se consume cuando la generación pasa
     * del límite gratis; antes de eso suma al contador normal, así el
     * total del día nunca pasa de 3 + extras vistos.
     */
    fun recordGeneration(state: State, isPremium: Boolean, today: String): State? {
        if (isPremium) return null
        val current = normalized(state, today)
        if (current.count >= FREE_LIMIT_PER_DAY && !current.extraUnlocked) return null
        return if (current.count < FREE_LIMIT_PER_DAY) {
            current.copy(count = current.count + 1)
        } else {
            current.copy(count = current.count + 1, extraUnlocked = false)
        }
    }

    /**
     * Registra la generación que sigue a ver el interstitial del
     * límite (SPEC-03): ese anuncio extra se genera en el momento,
     * sin dejar un extra pendiente que se pueda reutilizar.
     * Devuelve null solo si el estado ya no permite generar.
     */
    fun recordGenerationAfterAd(state: State, today: String): State? {
        val current = normalized(state, today)
        return when {
            // Todavía había cupo gratis o un extra pendiente: registro normal.
            current.count < FREE_LIMIT_PER_DAY || current.extraUnlocked ->
                recordGeneration(current, isPremium = false, today = today)
            // En el límite y sin extra: el ad visto paga esta generación.
            else -> current.copy(count = current.count + 1, extraUnlocked = false)
        }
    }
}
