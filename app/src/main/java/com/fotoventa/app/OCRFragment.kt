package com.fotoventa.app

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.fotoventa.app.databinding.FragmentOcrBinding
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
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

        // Con este puntaje la primera pasada basta y no se reintenta.
        private const val PUNTAJE_SUFICIENTE = 1.6f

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

    /**
     * Lee la hoja en dos pasadas como máximo (SPEC-02):
     * 1) la foto enderezada y a tamaño útil;
     * 2) si esa lectura sale vacía o dudosa, la variante de alto contraste.
     * Gana la lectura con mejor puntaje (confianza del reconocedor,
     * campos detectados y palabras del vocabulario de la hoja).
     * El texto ganador se muestra editable: nada se da por definitivo
     * sin que el usuario lo vea.
     */
    private fun runOcr(uri: Uri) {
        val contexto = context ?: return
        val preparada = try {
            OcrImagePreparer.prepare(contexto, uri)
        } catch (_: Exception) {
            null
        }
        if (preparada == null) {
            // Sin preparación posible, la ruta directa de siempre.
            val image = try {
                InputImage.fromFilePath(contexto, uri)
            } catch (_: Exception) {
                onOcrFailed()
                return
            }
            procesarUnaPasada(image, alTerminar = { lectura ->
                mostrarLectura(lectura)
            })
            return
        }

        procesarUnaPasada(InputImage.fromBitmap(preparada, 0), alTerminar = { primera ->
            val puntajePrimera = puntaje(primera)
            if (primera.text.isNotBlank() && puntajePrimera >= PUNTAJE_SUFICIENTE) {
                mostrarLectura(primera)
            } else {
                val mejorada = OcrImagePreparer.enhanced(preparada)
                procesarUnaPasada(InputImage.fromBitmap(mejorada, 0), alTerminar = { segunda ->
                    mostrarLectura(
                        if (puntaje(segunda) > puntajePrimera) segunda else primera
                    )
                })
            }
        })
    }

    /** Una pasada del reconocedor latino (español) sobre una imagen. */
    private fun procesarUnaPasada(image: InputImage, alTerminar: (Lectura) -> Unit) {
        // El reconocedor latino por defecto es el correcto para español:
        // cubre el alfabeto latino con acentos y la ñ, sin internet.
        val recognizer: TextRecognizer =
            TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val task: Task<Text> = recognizer.process(image)
        task.addOnSuccessListener { result -> alTerminar(armarLectura(result)) }
            .addOnFailureListener { alTerminar(Lectura("", 0f)) }
            .addOnCompleteListener { recognizer.close() }
    }

    /** Arma el texto en orden de lectura y lo limpia con reglas prudentes. */
    private fun armarLectura(result: Text): Lectura {
        val lineas = result.textBlocks.flatMap { bloque ->
            bloque.lines.map { linea ->
                val caja = linea.boundingBox
                OcrTextAssembler.Line(
                    text = linea.text,
                    left = caja?.left ?: 0,
                    top = caja?.top ?: 0,
                    right = caja?.right ?: 0,
                    bottom = caja?.bottom ?: 0,
                    confidence = linea.confidence
                )
            }
        }
        val armado = if (lineas.isEmpty()) {
            OcrTextAssembler.Assembled(result.text.trim(), 0f)
        } else {
            OcrTextAssembler.assemble(lineas)
        }
        return Lectura(OcrTextCleaner.clean(armado.text), armado.confidence)
    }

    private fun mostrarLectura(lectura: Lectura) {
        // Si el usuario ya salió de la pantalla, no tocar la vista.
        val currentBinding = _binding ?: return
        if (lectura.text.isBlank()) {
            onOcrFailed()
            return
        }
        currentBinding.textOcrStatus.text = if (lectura.confidence in 0.01f..0.69f) {
            "La lectura salió dudosa: revisa el texto con cuidado"
        } else {
            "Revisa el texto antes de generar"
        }
        currentBinding.editOcrText.setText(lectura.text)
        extractFields(lectura.text)
    }

    /**
     * Puntaje de una lectura para elegir entre pasadas: confianza del
     * reconocedor, campos de la hoja detectados y cantidad de texto.
     */
    private fun puntaje(lectura: Lectura): Float {
        if (lectura.text.isBlank()) return 0f
        val campos = OcrFieldExtractor.extract(lectura.text)
        val camposDetectados = listOf(
            campos.precio, campos.km, campos.anio, campos.whatsapp
        ).count { it != null }
        val confianza = if (lectura.confidence > 0f) lectura.confidence else 0.5f
        return confianza * 2f + camposDetectados * 0.25f +
            minOf(lectura.text.length, 400) / 400f * 0.5f
    }

    private data class Lectura(val text: String, val confidence: Float)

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

