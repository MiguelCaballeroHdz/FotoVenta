package com.fotoventa.app

import android.app.Activity
import android.content.Context
import android.os.Looper
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

/**
 * AdMob (SPEC-03). Solo IDs de PRUEBA de Google por defecto.
 * Los IDs reales van en local.properties, nunca en el repo.
 */
class AdManager(private val context: Context) {

    companion object {
        const val TEST_BANNER_ID = "ca-app-pub-3940256099942544/1033173712"
        const val TEST_INTERSTITIAL_ID = "ca-app-pub-3940256099942544/4411468910"
    }

    private var interstitial: InterstitialAd? = null
    private var interstitialReady = false
    private var interstitialShowing = false

    fun init() {
        MobileAds.initialize(context)
        loadInterstitial()
    }

    fun loadBanner(adView: AdView) {
        // loadAd exige el hilo principal: si el llamado viene de un
        // callback en segundo plano (Billing avisa así), AdMob truena
        // con «#008 Must be called on the main UI thread» y el banner
        // nunca se pinta (hallazgo en el POCO de Miguel, 2026-12-19).
        // Se despacha al hilo principal siempre que haga falta.
        if (Looper.myLooper() == Looper.getMainLooper()) {
            loadBannerOnMain(adView)
        } else {
            adView.post { loadBannerOnMain(adView) }
        }
    }

    private fun loadBannerOnMain(adView: AdView) {
        // El adUnitId ya viene en activity_main.xml: AdView solo acepta
        // fijarlo una vez y reasignarlo truena al arrancar (arreglo
        // local de opencode del 2026-12-18, aterrizado en la fila).
        // Solo se fija aquí si el layout no trajera ninguno.
        if (adView.adUnitId.isNullOrBlank()) {
            adView.adUnitId = TEST_BANNER_ID
        }
        adView.loadAd(AdRequest.Builder().build())
    }

    fun loadInterstitial() {
        interstitialReady = false
        InterstitialAd.load(
            context,
            TEST_INTERSTITIAL_ID,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitial = ad
                    interstitialReady = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    // Sin anuncio cargado no se regala el extra (SPEC-03):
                    // showInterstitial avisa y el usuario puede reintentar.
                    interstitial = null
                    interstitialReady = false
                }
            }
        )
    }

    /**
     * Muestra el interstitial al llegar al límite. Llama exactamente un
     * callback: onShown si el ad se mostró y se cerró (solo ahí se
     * concede el extra), onNotAvailable si no había ad, si falló al
     * mostrarse o si ya hay uno en pantalla, para que la UI avise
     * «No se pudo cargar el anuncio, inténtalo de nuevo» (SPEC-03).
     */
    fun showInterstitial(activity: Activity, onShown: () -> Unit, onNotAvailable: () -> Unit) {
        val ad = interstitial
        if (ad == null || !interstitialReady || interstitialShowing ||
            activity.isFinishing || activity.isDestroyed
        ) {
            if (!interstitialShowing) loadInterstitial()
            onNotAvailable()
            return
        }
        interstitialShowing = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                finishShowing()
                onShown()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                finishShowing()
                onNotAvailable()
            }
        }
        ad.show(activity)
    }

    /** El interstitial es de un solo uso: se descarta y se precarga otro. */
    private fun finishShowing() {
        interstitial = null
        interstitialReady = false
        interstitialShowing = false
        loadInterstitial()
    }
}
