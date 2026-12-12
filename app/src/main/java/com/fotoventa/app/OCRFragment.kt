package com.fotoventa.app

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.fotoventa.app.databinding.FragmentOcrBinding
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

/**
 * OCR con ML Kit on-device (SPEC-02). Si falla, edición manual; nunca bloquea.
 */
class OCRFragment : Fragment() {

    companion object {
        const val TARGET_SHEET = "SHEET"
        const val TARGET_SPECS = "SPECS"
        private const val ARG_URI = "uri"
        private const val ARG_TARGET = "target"

        fun newInstance(uri: Uri, target: String) = OCRFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_URI, uri.toString())
                putString(ARG_TARGET, target)
            }
        }
    }

    private var _binding: FragmentOcrBinding? = null
    private val binding get() = _binding!!
    private var target: String = TARGET_SHEET

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOcrBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        target = arguments?.getString(ARG_TARGET) ?: TARGET_SHEET
        val uriString = arguments?.getString(ARG_URI) ?: return
        val uri = Uri.parse(uriString)
        // Una foto ilegible no debe tumbar la pantalla: el OCR avisará
        // y el campo manual sigue disponible (SPEC-02).
        try {
            binding.imageSheet.setImageURI(uri)
        } catch (_: Exception) {
            // Sin vista previa; el flujo manual continúa igual.
        }
        runOcr(uri)

        binding.buttonOcrOk.setOnClickListener {
            applyTextAndContinue()
        }
    }

    private fun runOcr(uri: Uri) {
        val image = try {
            InputImage.fromFilePath(requireContext(), uri)
        } catch (_: Exception) {
            onOcrFailed()
            return
        }
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        recognizer.process(image)
            .addOnSuccessListener { result ->
                // Si el usuario ya salió de la pantalla, no tocar la vista.
                val currentBinding = _binding ?: return@addOnSuccessListener
                val text = result.text.trim()
                if (text.isEmpty()) {
                    onOcrFailed()
                } else {
                    currentBinding.textOcrStatus.text = "Revisa el texto antes de generar"
                    currentBinding.editOcrText.setText(text)
                    extractFields(text)
                }
            }
            .addOnFailureListener { onOcrFailed() }
            .addOnCompleteListener { recognizer.close() }
    }

    private fun onOcrFailed() {
        val currentBinding = _binding ?: return
        val currentContext = context ?: return
        currentBinding.textOcrStatus.text = getString(R.string.ocr_failed)
        currentBinding.editOcrText.setText("")
        Toast.makeText(currentContext, getString(R.string.ocr_failed), Toast.LENGTH_SHORT).show()
    }

    /**
     * Propone precio/km/año/WhatsApp desde el texto leído (SPEC-02).
     * Solo llena campos vacíos: lo ya escrito por el usuario manda.
     * La lógica vive en [OcrFieldExtractor] para poder probarla.
     */
    private fun extractFields(text: String) {
        val activity = activity as? MainActivity ?: return
        val vm = activity.viewModel
        val fields = OcrFieldExtractor.extract(text)
        if (vm.precio.isBlank()) fields.precio?.let { vm.precio = it }
        if (vm.km.isBlank()) fields.km?.let { vm.km = it }
        if (vm.anio.isBlank()) fields.anio?.let { vm.anio = it }
        if (vm.whatsapp.isBlank()) fields.whatsapp?.let { vm.whatsapp = it }
        if (vm.descripcion.isBlank()) vm.descripcion = text
    }

    private fun applyTextAndContinue() {
        val activity = requireActivity() as MainActivity
        val vm = activity.viewModel
        // El texto corregido por el usuario es el que llega al anuncio
        // (SPEC-02): si corrigió un dato en el texto, el campo sigue
        // al texto corregido, no a la lectura original.
        val corrected = binding.editOcrText.text.toString().trim()
        val fields = OcrFieldExtractor.extract(corrected)
        fields.precio?.let { vm.precio = it }
        fields.km?.let { vm.km = it }
        fields.anio?.let { vm.anio = it }
        fields.whatsapp?.let { vm.whatsapp = it }
        // La segunda hoja suma a la descripción; no borra la primera.
        vm.descripcion = when {
            corrected.isBlank() -> vm.descripcion
            target == TARGET_SHEET -> corrected
            vm.descripcion.isBlank() || vm.descripcion == corrected -> corrected
            vm.descripcion.contains(corrected) -> vm.descripcion
            else -> vm.descripcion.trim() + "\n" + corrected
        }
        if (target == TARGET_SHEET) activity.goToSpecsPhoto() else activity.goToTemplate()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
