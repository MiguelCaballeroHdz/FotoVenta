package com.fotoventa.app

import android.net.Uri
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.BackgroundColorSpan
import android.text.style.UnderlineSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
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
 *
 * Revisión editable (corrección POCO 2026-12-17): el texto mostrado
 * es el literal que leyó el OCR, sin sustituciones silenciosas. Los
 * renglones de baja confianza se marcan en amarillo y las
 * correcciones probables se ofrecen como sugerencias que el usuario
 * aplica con un toque o descarta; el teléfono detectado solo entra
 * al anuncio si el usuario confirma usarlo. Lo que el usuario deje
 * escrito es lo que sigue en el flujo.
 */
class OCRFragment : Fragment() {

    companion object {
        const val TARGET_SHEET = "SHEET"
        const val TARGET_SPECS = "SPECS"
        private const val ARG_URI = "uri"
        private const val ARG_TARGET = "target"

        // Con este puntaje la primera pasada basta y no se reintenta.
        private const val PUNTAJE_SUFICIENTE = 1.6f

        // Marcas de revisión: amarillo para renglones dudosos y
        // celeste para palabras con sugerencia de corrección.
        private const val COLOR_DUDOSO = 0xFFFFF59D.toInt()
        private const val COLOR_SUGERENCIA = 0xFFBBDEFB.toInt()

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

    /** Texto literal tal como salió del OCR, para saber si ya se revisó. */
    private var textoLiteral: String = ""

    /** Rangos de renglones dudosos en el texto literal. */
    private var rangosDudosos: List<IntRange> = emptyList()

    /** Teléfono detectado en la foto, en espera de confirmación. */
    private var whatsappPropuesto: String? = null

    /** El usuario ya confirmó usar el teléfono detectado. */
    private var whatsappConfirmado: Boolean = false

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
            confirmarRevision()
        }
        binding.buttonWhatsappUsar.setOnClickListener {
            val propuesto = whatsappPropuesto ?: return@setOnClickListener
            val activity = activity as? MainActivity ?: return@setOnClickListener
            activity.viewModel.whatsapp = propuesto
            whatsappConfirmado = true
            binding.containerWhatsapp.visibility = View.GONE
            Toast.makeText(
                requireContext(),
                "WhatsApp agregado al anuncio",
                Toast.LENGTH_SHORT
            ).show()
        }
        binding.buttonWhatsappNo.setOnClickListener {
            // Sin confirmación el teléfono detectado no entra al anuncio.
            whatsappPropuesto = null
            binding.containerWhatsapp.visibility = View.GONE
        }
    }

    /**
     * Lee la hoja en dos pasadas como máximo (SPEC-02):
     * 1) la foto enderezada y a tamaño útil;
     * 2) si esa lectura sale vacía o dudosa, la variante de alto contraste.
     * Gana la lectura con mejor puntaje (confianza del reconocedor,
     * campos detectados y palabras del vocabulario de la hoja).
     * El texto ganador se muestra literal y editable: nada se corrige
     * sin que el usuario lo vea y lo pida.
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
            .addOnFailureListener { alTerminar(Lectura("", 0f, emptyList())) }
            .addOnCompleteListener { recognizer.close() }
    }

    /**
     * Arma el texto en orden de lectura, literal: sin limpieza que
     * sustituya palabras. Las correcciones probables se ofrecen
     * después como sugerencias visibles.
     */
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
        return Lectura(armado.text, armado.confidence, armado.rangosDudosos)
    }

    private fun mostrarLectura(lectura: Lectura) {
        // Si el usuario ya salió de la pantalla, no tocar la vista.
        val currentBinding = _binding ?: return
        if (lectura.text.isBlank()) {
            onOcrFailed()
            return
        }
        textoLiteral = lectura.text
        rangosDudosos = lectura.rangosDudosos
        val sugerencias = OcrTextCleaner.sugerencias(lectura.text)
        currentBinding.textOcrStatus.text = when {
            rangosDudosos.isNotEmpty() ->
                "Revisa el texto: lo marcado en amarillo salió dudoso"
            lectura.confidence in 0.01f..0.69f ->
                "La lectura salió dudosa: revisa el texto con cuidado"
            else -> "Revisa el texto antes de generar"
        }
        currentBinding.textAyudaOcr.visibility = View.VISIBLE
        ponerTextoConMarcas(lectura.text, sugerencias)
        mostrarSugerencias(sugerencias)
        extractFields(lectura.text)
    }

    /** Pinta el texto literal con las marcas de revisión. */
    private fun ponerTextoConMarcas(
        texto: String,
        sugerencias: List<OcrTextCleaner.Sugerencia>
    ) {
        val marcado = SpannableStringBuilder(texto)
        for (rango in rangosDudosos) {
            if (rango.first in texto.indices && rango.last in texto.indices) {
                marcado.setSpan(
                    BackgroundColorSpan(COLOR_DUDOSO),
                    rango.first, rango.last + 1,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                marcado.setSpan(
                    UnderlineSpan(),
                    rango.first, rango.last + 1,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }
        for (sugerencia in sugerencias) {
            val rango = sugerencia.rango
            if (rango.first in texto.indices && rango.last in texto.indices) {
                marcado.setSpan(
                    BackgroundColorSpan(COLOR_SUGERENCIA),
                    rango.first, rango.last + 1,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }
        binding.editOcrText.setText(marcado)
    }

    /**
     * Lista de correcciones propuestas: cada una se aplica solo si
     * el usuario toca «Usar». Al aplicar una, las demás se recalculan
     * sobre el texto nuevo para que los rangos sigan exactos.
     */
    private fun mostrarSugerencias(sugerencias: List<OcrTextCleaner.Sugerencia>) {
        val contenedor = binding.containerSugerencias
        contenedor.removeAllViews()
        if (sugerencias.isEmpty()) {
            contenedor.visibility = View.GONE
            return
        }
        contenedor.visibility = View.VISIBLE
        val titulo = TextView(requireContext()).apply {
            text = "Correcciones posibles (tú decides):"
        }
        contenedor.addView(titulo)
        for (sugerencia in sugerencias) {
            val fila = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            val etiqueta = TextView(requireContext()).apply {
                text = "«${sugerencia.original}» → «${sugerencia.sugerida}»"
                layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
                )
            }
            val boton = Button(requireContext()).apply {
                text = "Usar"
                setOnClickListener { aplicarSugerencia(sugerencia) }
            }
            fila.addView(etiqueta)
            fila.addView(boton)
            contenedor.addView(fila)
        }
    }

    private fun aplicarSugerencia(sugerencia: OcrTextCleaner.Sugerencia) {
        val editable = binding.editOcrText.text ?: return
        val rango = sugerencia.rango
        // Solo se reemplaza si el texto sigue siendo el que se leyó
        // en ese rango; si el usuario ya editó ahí, su texto manda.
        if (rango.last >= editable.length) return
        if (editable.substring(rango) != sugerencia.original) return
        editable.replace(rango.first, rango.last + 1, sugerencia.sugerida)
        // Si la corrección cambió el largo, los rangos dudosos que
        // van después se recorren igual para seguir en su palabra.
        val delta = sugerencia.sugerida.length - sugerencia.original.length
        if (delta != 0) {
            rangosDudosos = rangosDudosos.map { dudoso ->
                when {
                    dudoso.first > rango.last ->
                        (dudoso.first + delta)..(dudoso.last + delta)
                    dudoso.last > rango.last ->
                        dudoso.first..(dudoso.last + delta)
                    else -> dudoso
                }
            }
        }
        // Recalcular marcas y sugerencias sobre el texto ya corregido.
        val textoNuevo = editable.toString()
        val nuevas = OcrTextCleaner.sugerencias(textoNuevo)
        ponerTextoConMarcas(textoNuevo, nuevas)
        mostrarSugerencias(nuevas)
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

    private data class Lectura(
        val text: String,
        val confidence: Float,
        val rangosDudosos: List<IntRange>
    )

    private fun onOcrFailed() {
        val currentBinding = _binding ?: return
        val currentContext = context ?: return
        currentBinding.textOcrStatus.text = getString(R.string.ocr_failed)
        currentBinding.editOcrText.setText("")
        Toast.makeText(currentContext, getString(R.string.ocr_failed), Toast.LENGTH_SHORT).show()
    }

    /**
     * Propone precio/km/año desde el texto leído (SPEC-02) y resume
     * qué se detectó y qué no, para que el usuario vea los huecos
     * antes de seguir. Solo llena campos vacíos: lo ya escrito por
     * el usuario manda. El teléfono detectado no se llena aquí: se
     * propone y entra solo si el usuario confirma usarlo.
     * La lógica vive en [OcrFieldExtractor] para poder probarla.
     */
    private fun extractFields(text: String) {
        val activity = activity as? MainActivity ?: return
        val vm = activity.viewModel
        val fields = OcrFieldExtractor.extract(text)
        if (vm.precio.isBlank()) fields.precio?.let { vm.precio = it }
        if (vm.km.isBlank()) fields.km?.let { vm.km = it }
        if (vm.anio.isBlank()) fields.anio?.let { vm.anio = it }
        if (vm.descripcion.isBlank()) vm.descripcion = text

        val detectados = mutableListOf<String>()
        fields.precio?.let { detectados += "precio" }
        fields.km?.let { detectados += "kilometraje" }
        fields.anio?.let { detectados += "año $it" }
        val noDetectados = mutableListOf<String>()
        if (fields.precio == null) noDetectados += "precio"
        if (fields.km == null) noDetectados += "kilometraje"
        if (fields.anio == null) noDetectados += "año"
        if (fields.whatsapp == null) noDetectados += "WhatsApp"

        val resumen = StringBuilder()
        if (detectados.isNotEmpty()) {
            resumen.append("Detecté: ${detectados.joinToString(", ")}.")
        }
        if (noDetectados.isNotEmpty()) {
            if (resumen.isNotEmpty()) resumen.append(" ")
            resumen.append(
                "No detecté: ${noDetectados.joinToString(", ")}; " +
                    "puedes escribirlo en la siguiente pantalla."
            )
        }
        if (resumen.isNotEmpty()) {
            binding.textCamposDetectados.text = resumen.toString()
            binding.textCamposDetectados.visibility = View.VISIBLE
        }

        val telefono = fields.whatsapp
        if (telefono != null && vm.whatsapp.isBlank() && !whatsappConfirmado) {
            whatsappPropuesto = telefono
            binding.textWhatsappPropuesto.text =
                "Detecté este teléfono en la foto: ${formatearTelefono(telefono)}. " +
                    "¿Usarlo como WhatsApp del anuncio?"
            binding.containerWhatsapp.visibility = View.VISIBLE
        }
    }

    /** 5501234567 → "550 123 4567", solo para mostrarlo en pantalla. */
    private fun formatearTelefono(digitos: String): String =
        if (digitos.length == 10) {
            "${digitos.substring(0, 3)} ${digitos.substring(3, 6)} ${digitos.substring(6)}"
        } else {
            digitos
        }

    /**
     * «El texto está bien»: si el texto sigue literal y quedan
     * renglones dudosos o sugerencias sin aplicar, se avisa antes
     * de seguir. Si el usuario editó el texto, ya revisó: sigue
     * directo. Nunca bloquea el flujo.
     */
    private fun confirmarRevision() {
        val textoActual = binding.editOcrText.text.toString().trim()
        val sinRevisar = textoActual == textoLiteral.trim() &&
            (rangosDudosos.isNotEmpty() ||
                OcrTextCleaner.sugerencias(textoActual).isNotEmpty())
        if (!sinRevisar) {
            applyTextAndContinue()
            return
        }
        val pendientes = rangosDudosos.size +
            OcrTextCleaner.sugerencias(textoActual).size
        AlertDialog.Builder(requireContext())
            .setMessage(
                "Quedan $pendientes marcas sin revisar (renglones dudosos " +
                    "o correcciones posibles). El texto se usará tal cual " +
                    "está escrito. ¿Seguir así?"
            )
            .setPositiveButton("Seguir así") { _, _ -> applyTextAndContinue() }
            .setNegativeButton("Revisar", null)
            .show()
    }

    private fun applyTextAndContinue() {
        val activity = requireActivity() as MainActivity
        val vm = activity.viewModel
        // El texto corregido por el usuario es el que llega al anuncio
        // (SPEC-02): si corrigió un dato en el texto, el campo sigue
        // al texto corregido, no a la lectura original. El WhatsApp
        // es la excepción: solo entra si el usuario confirmó usar
        // el teléfono detectado o lo escribió en la plantilla.
        val corrected = binding.editOcrText.text.toString().trim()
        val fields = OcrFieldExtractor.extract(corrected)
        fields.precio?.let { vm.precio = it }
        fields.km?.let { vm.km = it }
        fields.anio?.let { vm.anio = it }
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
