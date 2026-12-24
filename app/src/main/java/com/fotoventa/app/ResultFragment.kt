package com.fotoventa.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.fotoventa.app.databinding.FragmentResultBinding

/**
 * Anuncio final (SPEC-05): foto grande arriba, texto abajo.
 *
 * Antes de compartir, copiar o guardar, si el anuncio está
 * incompleto se avisa qué falta y el usuario decide si sigue así
 * (corrección POCO 2026-12-17). Nunca bloquea el envío.
 */
class ResultFragment : Fragment() {

    private var _binding: FragmentResultBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentResultBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val activity = requireActivity() as MainActivity
        activity.onResultShown()
        val vm = activity.viewModel
        val isPremium = activity.premiumManager.isPremium()
        val adText = vm.buildAdText(isPremium)

        binding.imageCar.setImageURI(vm.carPhotoUri)
        binding.textAd.text = adText

        binding.buttonShareWhatsapp.setOnClickListener {
            conAvisoSiIncompleto(vm) {
                val shared = ShareHelper.shareToWhatsApp(requireContext(), vm.carPhotoUri, adText)
                if (!shared) {
                    // SPEC-05: avisar y ofrecer Copiar.
                    AlertDialog.Builder(requireContext())
                        .setMessage("WhatsApp no está instalado")
                        .setPositiveButton("Copiar") { _, _ ->
                            ShareHelper.copyText(requireContext(), adText)
                        }
                        .setNegativeButton("Cancelar", null)
                        .show()
                }
            }
        }
        binding.buttonCopy.setOnClickListener {
            conAvisoSiIncompleto(vm) {
                ShareHelper.copyText(requireContext(), adText)
            }
        }
        binding.buttonSaveImage.setOnClickListener {
            conAvisoSiIncompleto(vm) {
                val name = "fotoventa_${System.currentTimeMillis()}.png"
                ShareHelper.saveAdImage(requireContext(), binding.layoutResult, name)
            }
        }
    }

    /**
     * Corre la acción directo si el anuncio está completo; si falta
     * un dato esencial, avisa primero y el usuario decide.
     */
    private fun conAvisoSiIncompleto(vm: FotoVentaViewModel, accion: () -> Unit) {
        val faltantes = AdCompleteness.faltantes(
            marcaModelo = vm.marcaModelo,
            anio = vm.anio,
            precio = vm.precio,
            whatsapp = vm.whatsapp
        )
        if (faltantes.isEmpty()) {
            accion()
            return
        }
        AlertDialog.Builder(requireContext())
            .setMessage(AdCompleteness.mensaje(faltantes))
            .setPositiveButton("Seguir así") { _, _ -> accion() }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
