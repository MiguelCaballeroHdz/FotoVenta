package com.fotoventa.app

import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.fotoventa.app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    lateinit var viewModel: FotoVentaViewModel
    lateinit var limitManager: LimitManager
    lateinit var premiumManager: PremiumManager
    lateinit var adManager: AdManager

    private lateinit var binding: ActivityMainBinding

    /** Evita doble toque en Generar: un anuncio, un registro en el contador. */
    private var generationInProgress = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBarInsets()

        viewModel = ViewModelProvider(this)[FotoVentaViewModel::class.java]
        limitManager = LimitManager(this)
        adManager = AdManager(this).also { it.init() }
        premiumManager = PremiumManager(
            this,
            onPurchaseConfirmed = { refreshAdsVisibility() },
            onError = { message ->
                runOnUiThread {
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                }
            }
        )
        premiumManager.startConnection { refreshAdsVisibility() }

        refreshAdsVisibility()
        if (savedInstanceState == null) {
            // Sesión nueva: ninguna foto está en uso todavía, así que es
            // seguro borrar las fotos viejas de la caché (en segundo plano).
            Thread {
                PhotoCacheCleaner.cleanOldPhotos(java.io.File(cacheDir, "fotos"))
            }.start()
            showFragment(CameraFragment.newInstance(CameraFragment.STEP_CAR), addToBackStack = false)
        }
    }

    /**
     * Target 35+ dibuja edge-to-edge: sin insets, la barra de estado
     * taparía el título de cámara y la barra de navegación taparía
     * el banner y los botones inferiores. El padding va en la raíz,
     * así el fragmento y el banner quedan dentro del área segura
     * sin rediseñar ninguna pantalla.
     */
    private fun applySystemBarInsets() {
        // Edge-to-edge (target 36): sin fijar la apariencia, en modo
        // claro los iconos de la barra de estado salen blancos sobre
        // fondo claro y no se distinguen (hallazgo en el POCO de
        // Miguel, 2026-12-18). Iconos oscuros en claro, claros en
        // oscuro, según el modo vigente; al cambiar el modo la
        // actividad se recrea y esto se reaplica.
        val nightMode = resources.configuration.uiMode and
            Configuration.UI_MODE_NIGHT_MASK
        val lightBars = nightMode != Configuration.UI_MODE_NIGHT_YES
        val controller = WindowCompat.getInsetsController(window, binding.root)
        controller.isAppearanceLightStatusBars = lightBars
        controller.isAppearanceLightNavigationBars = lightBars
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        ViewCompat.requestApplyInsets(binding.root)
    }

    private fun refreshAdsVisibility() {
        // Los callbacks de Billing (conexión lista, compra confirmada)
        // llegan en un hilo de fondo, y tocar la vista o cargar el
        // banner fuera del hilo principal truena en AdMob («#008 Must
        // be called on the main UI thread», hallazgo 2026-12-19).
        // runOnUiThread corre de inmediato si ya estamos en el hilo
        // principal y despacha si no.
        runOnUiThread {
            if (premiumManager.isPremium()) {
                binding.adBanner.visibility = View.GONE
            } else {
                binding.adBanner.visibility = View.VISIBLE
                adManager.loadBanner(binding.adBanner)
            }
        }
    }

    fun showFragment(fragment: Fragment, addToBackStack: Boolean = true) {
        val tx = supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
        if (addToBackStack) tx.addToBackStack(null)
        tx.commit()
    }

    fun goToSheetPhoto() = showFragment(CameraFragment.newInstance(CameraFragment.STEP_SHEET))
    fun goToSpecsPhoto() = showFragment(CameraFragment.newInstance(CameraFragment.STEP_SPECS))
    fun goToTemplate() = showFragment(TemplateFragment())
    fun goToOcr(photoUri: android.net.Uri, target: String) =
        showFragment(OCRFragment.newInstance(photoUri, target))

    /**
     * Generar (SPEC-01 + SPEC-03): si no hay límite, genera directo.
     * Si se llegó al límite en gratis, muestra el interstitial y concede 1 extra.
     */
    fun attemptGenerate() {
        if (generationInProgress) return
        if (!viewModel.hasMinimumToGenerate()) {
            Toast.makeText(this, "Agrega al menos precio o descripción", Toast.LENGTH_SHORT).show()
            return
        }
        generationInProgress = true
        val premium = premiumManager.isPremium()
        if (limitManager.canGenerate(premium)) {
            if (limitManager.tryRecordGeneration(premium)) {
                showFragment(ResultFragment())
            } else {
                generationInProgress = false
                Toast.makeText(
                    this,
                    "No se pudo generar el anuncio, inténtalo de nuevo",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } else {
            adManager.showInterstitial(
                activity = this,
                onShown = {
                    // El ad visto paga 1 anuncio extra (SPEC-03).
                    if (limitManager.tryRecordGenerationAfterAd()) {
                        showFragment(ResultFragment())
                    } else {
                        generationInProgress = false
                        Toast.makeText(
                            this,
                            "No se pudo generar el anuncio, inténtalo de nuevo",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                onNotAvailable = {
                    generationInProgress = false
                    Toast.makeText(
                        this,
                        "No se pudo cargar el anuncio, inténtalo de nuevo",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )
        }
    }

    /** El anuncio ya se mostró: el siguiente Generar vuelve a contar. */
    fun onResultShown() {
        generationInProgress = false
    }

    fun buyPremium() = premiumManager.launchPurchase(this)
}
