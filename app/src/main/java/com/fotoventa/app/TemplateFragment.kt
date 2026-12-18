package com.fotoventa.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.fotoventa.app.databinding.FragmentTemplateBinding

/**
 * Plantilla genérica con campos vacíos (SPEC-01).
 *
 * Al generar, si falta un dato esencial (título, precio o
 * WhatsApp) se avisa antes y el usuario decide: generar así o
 * volver a llenar (corrección POCO 2026-12-17). Nunca bloquea.
 */
class TemplateFragment : Fragment() {

    private var _binding: FragmentTemplateBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTemplateBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val activity = requireActivity() as MainActivity
        val vm = activity.viewModel
        binding.editMarca.setText(vm.marcaModelo)
        binding.editPrecio.setText(vm.precio)
        binding.editKm.setText(vm.km)
        binding.editAnio.setText(vm.anio)
        binding.editUbicacion.setText(vm.ubicacion)
        binding.editWhatsapp.setText(vm.whatsapp)
        binding.editDescripcion.setText(vm.descripcion)

        binding.buttonGenerate.setOnClickListener {
            vm.marcaModelo = binding.editMarca.text.toString().trim()
            vm.precio = binding.editPrecio.text.toString().trim()
            vm.km = binding.editKm.text.toString().trim()
            vm.anio = binding.editAnio.text.toString().trim()
            vm.ubicacion = binding.editUbicacion.text.toString().trim()
            vm.whatsapp = binding.editWhatsapp.text.toString().trim()
            vm.descripcion = binding.editDescripcion.text.toString().trim()
            val faltantes = AdCompleteness.faltantes(
                marcaModelo = vm.marcaModelo,
                anio = vm.anio,
                precio = vm.precio,
                whatsapp = vm.whatsapp
            )
            if (faltantes.isEmpty()) {
                activity.attemptGenerate()
            } else {
                AlertDialog.Builder(requireContext())
                    .setMessage(AdCompleteness.mensaje(faltantes))
                    .setPositiveButton("Generar así") { _, _ ->
                        activity.attemptGenerate()
                    }
                    .setNegativeButton("Volver a llenar", null)
                    .show()
            }
        }

        binding.buttonPremium.setOnClickListener {
            if (activity.premiumManager.isPremium()) {
                Toast.makeText(requireContext(), "Ya tienes Premium", Toast.LENGTH_SHORT).show()
            } else {
                activity.buyPremium()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
