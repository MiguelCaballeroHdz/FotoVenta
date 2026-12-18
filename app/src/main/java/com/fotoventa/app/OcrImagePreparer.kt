package com.fotoventa.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.media.ExifInterface
import android.net.Uri

/**
 * Prepara la foto de la hoja para el OCR (SPEC-02).
 *
 * La guía de ML Kit pide caracteres de al menos 16x16 px, enfoque nítido
 * y la imagen derecha: una foto girada, diminuta o lavada produce las
 * letras cambiadas que reportó Miguel. Aquí la foto se endereza según
 * su orientación EXIF, se lleva a un tamaño útil para leer (ni tan
 * grande que tarde, ni tan chica que las letras se pierdan) y se ofrece
 * una variante de alto contraste para reintentar cuando la primera
 * lectura sale dudosa.
 *
 * Todo es local y en memoria: no se guarda ninguna copia nueva.
 */
object OcrImagePreparer {

    // Lado largo objetivo: una hoja tamaño carta se lee bien desde
    // 720x1280 según la guía de ML Kit; 2000 da margen sin castigar
    // la memoria de un teléfono de gama media.
    private const val LADO_LARGO_OBJETIVO = 2000
    private const val LADO_LARGO_MAXIMO = 2600

    /** Foto lista para OCR: enderezada y a tamaño útil, o null si no se pudo leer. */
    fun prepare(context: Context, uri: Uri): Bitmap? {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        val options = BitmapFactory.Options().apply {
            inSampleSize = calcularMuestreo(bounds.outWidth, bounds.outHeight)
        }
        val decoded = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: return null

        val enderezada = aplicarOrientacion(context, uri, decoded)
        return llevarATamanoUtil(enderezada)
    }

    /**
     * Variante de alto contraste (gris + contraste) para el reintento:
     * rescata hojas con lápiz tenue o foto lavada por la luz. No se usa
     * como primera opción porque en papel de color puede estorbar.
     */
    fun enhanced(source: Bitmap): Bitmap {
        val salida = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(salida)
        val matrix = ColorMatrix().apply {
            setSaturation(0f)
            // Contraste 1.35 con desplazamiento para no quemar los blancos.
            val contraste = 1.35f
            val desplazamiento = (-0.5f * contraste + 0.5f) * 255f
            postConcat(
                ColorMatrix(
                    floatArrayOf(
                        contraste, 0f, 0f, 0f, desplazamiento,
                        0f, contraste, 0f, 0f, desplazamiento,
                        0f, 0f, contraste, 0f, desplazamiento,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
        }
        val paint = Paint().apply { colorFilter = ColorMatrixColorFilter(matrix) }
        canvas.drawBitmap(source, 0f, 0f, paint)
        return salida
    }

    /** Muestra la foto sin pasar del lado máximo, en potencias de dos. */
    private fun calcularMuestreo(ancho: Int, alto: Int): Int {
        var muestreo = 1
        var ladoLargo = maxOf(ancho, alto)
        while (ladoLargo / 2 >= LADO_LARGO_MAXIMO) {
            muestreo *= 2
            ladoLargo /= 2
        }
        return muestreo
    }

    /**
     * Si la foto quedó chica (letras por debajo del mínimo útil), se
     * escala hacia arriba con filtrado; si quedó enorme, baja al tamaño
     * objetivo. Escalar no inventa detalle, pero pone las letras en el
     * rango que el reconocedor espera.
     */
    private fun llevarATamanoUtil(bitmap: Bitmap): Bitmap {
        val ladoLargo = maxOf(bitmap.width, bitmap.height)
        if (ladoLargo in LADO_LARGO_OBJETIVO..LADO_LARGO_MAXIMO) return bitmap
        val escala = LADO_LARGO_OBJETIVO.toFloat() / ladoLargo
        if (escala > 2f && ladoLargo >= 800) return bitmap // no estirar de más
        val nuevoAncho = (bitmap.width * escala).toInt().coerceAtLeast(1)
        val nuevoAlto = (bitmap.height * escala).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, nuevoAncho, nuevoAlto, true)
    }

    /** Endereza la foto según su EXIF: CameraX guarda la orientación ahí. */
    private fun aplicarOrientacion(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
        val orientacion = try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL
        } catch (_: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }
        val matrix = Matrix()
        when (orientacion) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}
