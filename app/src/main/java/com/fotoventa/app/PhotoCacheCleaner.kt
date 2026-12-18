package com.fotoventa.app

import java.io.File

/**
 * Limpieza de fotos viejas de la caché interna (cacheDir/fotos).
 *
 * Solo borra archivos propios de la app (foto_*.jpg, el patrón que crea
 * CameraFragment) más viejos que [maxAgeMillis]. Nunca entra a
 * subcarpetas, nunca toca otros archivos y respeta los archivos en [keep].
 * Lógica pura sobre java.io.File para poder probarla con pruebas automáticas.
 */
object PhotoCacheCleaner {

    /** Una semana: tiempo de sobra para terminar y compartir un anuncio. */
    const val DEFAULT_MAX_AGE_MILLIS: Long = 7L * 24 * 60 * 60 * 1000

    /**
     * Borra las fotos viejas de [dir]. Devuelve cuántas borró.
     * Si la carpeta no existe o no se puede leer, devuelve 0 sin fallar.
     */
    fun cleanOldPhotos(
        dir: File,
        nowMillis: Long = System.currentTimeMillis(),
        maxAgeMillis: Long = DEFAULT_MAX_AGE_MILLIS,
        keep: Set<File> = emptySet()
    ): Int {
        val files = dir.listFiles() ?: return 0
        val keepPaths = keep.map { it.canonicalPath }.toSet()
        var deleted = 0
        for (file in files) {
            if (!file.isFile) continue
            if (!file.name.startsWith("foto_") || !file.name.endsWith(".jpg")) continue
            if (file.canonicalPath in keepPaths) continue
            val ageMillis = nowMillis - file.lastModified()
            if (ageMillis > maxAgeMillis && file.delete()) deleted++
        }
        return deleted
    }
}
