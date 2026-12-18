package com.fotoventa.app

import android.content.Context
import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Límite gratis: 3 anuncios generados por día, contador local (SPEC-03).
 * Reinicia a medianoche, hora local del dispositivo. Cerrar la app no
 * resetea el contador: cada cambio se guarda con commit() síncrono.
 * La lógica vive en DailyLimitPolicy para poder probarla sin Android.
 */
class LimitManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("fotoventa_limites", Context.MODE_PRIVATE)

    companion object {
        const val FREE_LIMIT_PER_DAY = DailyLimitPolicy.FREE_LIMIT_PER_DAY
        private const val KEY_DATE = "fecha"
        private const val KEY_COUNT = "contador"
        private const val KEY_EXTRA = "extra_desbloqueado"
    }

    private fun today(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    /** Lee el estado; si un valor guardado está dañado, se parte de cero. */
    private fun readState(): DailyLimitPolicy.State = try {
        DailyLimitPolicy.State(
            date = prefs.getString(KEY_DATE, "") ?: "",
            count = prefs.getInt(KEY_COUNT, 0),
            extraUnlocked = prefs.getBoolean(KEY_EXTRA, false)
        )
    } catch (_: ClassCastException) {
        DailyLimitPolicy.State(date = "", count = 0, extraUnlocked = false)
    }

    /** Guarda síncrono; false si el guardado falló y no se debe generar. */
    private fun persist(state: DailyLimitPolicy.State): Boolean =
        prefs.edit()
            .putString(KEY_DATE, state.date)
            .putInt(KEY_COUNT, state.count)
            .putBoolean(KEY_EXTRA, state.extraUnlocked)
            .commit()

    fun canGenerate(isPremium: Boolean): Boolean =
        DailyLimitPolicy.canGenerate(readState(), isPremium, today())

    /**
     * Registra una generación si el límite lo permite. Devuelve false
     * si está bloqueada por el límite o si no se pudo guardar el
     * contador (en ese caso no se genera, para no regalar anuncios
     * que el contador no registró). Premium siempre devuelve true.
     */
    fun tryRecordGeneration(isPremium: Boolean): Boolean {
        if (isPremium) return true
        val next = DailyLimitPolicy.recordGeneration(readState(), isPremium = false, today())
            ?: return false
        return persist(next)
    }

    /**
     * Registra la generación extra tras ver el interstitial del límite
     * (SPEC-03). Devuelve false solo si no se pudo guardar el contador.
     */
    fun tryRecordGenerationAfterAd(): Boolean {
        val next = DailyLimitPolicy.recordGenerationAfterAd(readState(), today())
            ?: return false
        return persist(next)
    }
}
