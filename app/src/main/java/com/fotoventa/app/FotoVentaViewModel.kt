package com.fotoventa.app

import android.net.Uri
import androidx.lifecycle.ViewModel

/** Estado compartido del flujo. Nada se guarda en la nube. */
class FotoVentaViewModel : ViewModel() {
    var carPhotoUri: Uri? = null
    var sheetPhotoUri: Uri? = null
    var specsPhotoUri: Uri? = null

    var marcaModelo: String = ""
    var precio: String = ""
    var km: String = ""
    var anio: String = ""
    var ubicacion: String = ""
    var whatsapp: String = ""
    var descripcion: String = ""

    /** Texto del anuncio, formato exacto de SPEC-05 (ver AdTextBuilder). */
    fun buildAdText(isPremium: Boolean): String = AdTextBuilder.build(
        marcaModelo = marcaModelo,
        anio = anio,
        precio = precio,
        ubicacion = ubicacion,
        km = km,
        whatsapp = whatsapp,
        descripcion = descripcion,
        isPremium = isPremium
    )

    fun hasMinimumToGenerate(): Boolean =
        precio.isNotBlank() || descripcion.isNotBlank() || marcaModelo.isNotBlank()
}
