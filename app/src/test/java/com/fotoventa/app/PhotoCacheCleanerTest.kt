package com.fotoventa.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** Pruebas de la limpieza de fotos viejas de la caché. */
class PhotoCacheCleanerTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private val now = 1_800_000_000_000L
    private val day = 24L * 60 * 60 * 1000

    private fun photo(name: String, ageMillis: Long): File {
        val file = File(tmp.root, name)
        file.writeText("foto de prueba")
        assertTrue(file.setLastModified(now - ageMillis))
        return file
    }

    @Test
    fun `borra solo las fotos propias mas viejas que el limite`() {
        val vieja = photo("foto_CAR_1.jpg", ageMillis = 8 * day)
        val reciente = photo("foto_CAR_2.jpg", ageMillis = 1 * day)
        val ajenaVieja = photo("otra_cosa.jpg", ageMillis = 30 * day)
        val noFoto = photo("foto_CAR_3.txt", ageMillis = 30 * day)

        val deleted = PhotoCacheCleaner.cleanOldPhotos(tmp.root, nowMillis = now)

        assertEquals(1, deleted)
        assertFalse(vieja.exists())
        assertTrue(reciente.exists())
        assertTrue(ajenaVieja.exists())
        assertTrue(noFoto.exists())
    }

    @Test
    fun `respeta los archivos en keep aunque sean viejos`() {
        val enUso = photo("foto_CAR_1.jpg", ageMillis = 30 * day)

        val deleted = PhotoCacheCleaner.cleanOldPhotos(
            tmp.root, nowMillis = now, keep = setOf(enUso)
        )

        assertEquals(0, deleted)
        assertTrue(enUso.exists())
    }

    @Test
    fun `no entra a subcarpetas`() {
        val sub = File(tmp.root, "sub").apply { mkdirs() }
        val dentro = File(sub, "foto_CAR_1.jpg").apply {
            writeText("foto de prueba")
            assertTrue(setLastModified(now - 30 * day))
        }

        val deleted = PhotoCacheCleaner.cleanOldPhotos(tmp.root, nowMillis = now)

        assertEquals(0, deleted)
        assertTrue(dentro.exists())
    }

    @Test
    fun `carpeta inexistente devuelve cero sin fallar`() {
        val deleted = PhotoCacheCleaner.cleanOldPhotos(
            File(tmp.root, "no-existe"), nowMillis = now
        )
        assertEquals(0, deleted)
    }

    @Test
    fun `una foto con fecha futura no se borra`() {
        val futura = photo("foto_CAR_1.jpg", ageMillis = -1 * day)

        val deleted = PhotoCacheCleaner.cleanOldPhotos(tmp.root, nowMillis = now)

        assertEquals(0, deleted)
        assertTrue(futura.exists())
    }
}
