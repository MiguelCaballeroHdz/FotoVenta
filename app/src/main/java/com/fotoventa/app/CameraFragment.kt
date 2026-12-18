package com.fotoventa.app

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.Surface
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraControl
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.fotoventa.app.databinding.FragmentCameraBinding
import java.io.File

/**
 * Cámara reutilizable (SPEC-01). Paso CAR obligatorio; SHEET y SPECS opcionales.
 */
class CameraFragment : Fragment() {

    companion object {
        const val STEP_CAR = "CAR"
        const val STEP_SHEET = "SHEET"
        const val STEP_SPECS = "SPECS"
        private const val ARG_STEP = "step"

        fun newInstance(step: String) = CameraFragment().apply {
            arguments = Bundle().apply { putString(ARG_STEP, step) }
        }
    }

    private var _binding: FragmentCameraBinding? = null
    private val binding get() = _binding!!
    private var imageCapture: ImageCapture? = null
    private var cameraControl: CameraControl? = null
    private var photoFile: File? = null
    private var step: String = STEP_CAR

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startCamera() else
            Toast.makeText(requireContext(), "Se necesita la cámara", Toast.LENGTH_SHORT).show()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCameraBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        step = arguments?.getString(ARG_STEP) ?: STEP_CAR
        binding.textStep.text = when (step) {
            STEP_SHEET -> getString(R.string.step_sheet)
            STEP_SPECS -> getString(R.string.step_specs)
            else -> getString(R.string.step_car)
        }
        // Saltar solo existe en las fotos opcionales.
        binding.buttonSkip.visibility = if (step == STEP_CAR) View.GONE else View.VISIBLE

        // Tocar la vista enfoca ahí: una hoja desenfocada es la causa
        // número uno de letras cambiadas en el OCR (SPEC-02).
        binding.previewView.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_UP) focusAt(event.x, event.y)
            true
        }

        binding.buttonSkip.setOnClickListener { onSkip() }
        binding.buttonCapture.setOnClickListener { takePhoto() }
        binding.buttonRetake.setOnClickListener {
            // La foto descartada no se queda ocupando caché.
            photoFile?.delete()
            photoFile = null
            showPreview(false)
        }
        binding.buttonUsePhoto.setOnClickListener { onPhotoConfirmed() }

        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
        ) {
            startCamera()
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun startCamera() {
        val providerFuture = ProcessCameraProvider.getInstance(requireContext())
        providerFuture.addListener({
            val provider = providerFuture.get()
            val preview = Preview.Builder().build()
                .also { it.setSurfaceProvider(binding.previewView.surfaceProvider) }
            // Calidad máxima para leer texto (SPEC-02): la guía de ML Kit
            // pide caracteres de al menos 16x16 px y enfoque nítido; el
            // modo por defecto prioriza latencia y comprime más. Para las
            // hojas (SHEET/SPECS) va JPEG 100 y flash automático; la foto
            // del carro conserva un JPEG alto sin flash forzado.
            val esHoja = step != STEP_CAR
            imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                .setJpegQuality(if (esHoja) 100 else 95)
                .setResolutionSelector(
                    ResolutionSelector.Builder()
                        .setResolutionStrategy(ResolutionStrategy.HIGHEST_AVAILABLE_STRATEGY)
                        .build()
                )
                .setFlashMode(
                    if (esHoja) ImageCapture.FLASH_MODE_AUTO else ImageCapture.FLASH_MODE_OFF
                )
                .setTargetRotation(binding.previewView.display?.rotation ?: Surface.ROTATION_0)
                .build()
            try {
                provider.unbindAll()
                val camera = provider.bindToLifecycle(
                    viewLifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture
                )
                cameraControl = camera.cameraControl
            } catch (_: Exception) {
                Toast.makeText(requireContext(), "No se pudo abrir la cámara", Toast.LENGTH_SHORT).show()
            }
        }, ContextCompat.getMainExecutor(requireContext()))
    }

    private fun focusAt(x: Float, y: Float) {
        val control = cameraControl ?: return
        val point = binding.previewView.meteringPointFactory.createPoint(x, y)
        val action = FocusMeteringAction.Builder(
            point, FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE
        ).setAutoCancelDuration(3, java.util.concurrent.TimeUnit.SECONDS).build()
        control.startFocusAndMetering(action)
    }

    private fun takePhoto() {
        val capture = imageCapture ?: return
        // La orientación puede cambiar entre abrir la cámara y disparar:
        // sin esto la foto sale girada y el OCR lee de lado.
        capture.targetRotation = binding.previewView.display?.rotation ?: Surface.ROTATION_0
        val dir = File(requireContext().cacheDir, "fotos").apply { mkdirs() }
        val file = File(dir, "foto_${step}_${System.currentTimeMillis()}.jpg")
        val output = ImageCapture.OutputFileOptions.Builder(file).build()
        capture.takePicture(
            output,
            ContextCompat.getMainExecutor(requireContext()),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(result: ImageCapture.OutputFileResults) {
                    photoFile = file
                    binding.imagePreview.setImageURI(Uri.fromFile(file))
                    showPreview(true)
                }

                override fun onError(exception: ImageCaptureException) {
                    // No dejar el archivo parcial en la caché.
                    file.delete()
                    Toast.makeText(requireContext(), "No se pudo tomar la foto", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun showPreview(show: Boolean) {
        binding.previewView.visibility = if (show) View.GONE else View.VISIBLE
        binding.imagePreview.visibility = if (show) View.VISIBLE else View.GONE
        binding.buttonCapture.visibility = if (show) View.GONE else View.VISIBLE
        binding.buttonSkip.visibility = if (show) View.GONE else
            if (step == STEP_CAR) View.GONE else View.VISIBLE
        binding.buttonUsePhoto.visibility = if (show) View.VISIBLE else View.GONE
        binding.buttonRetake.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun photoUri(): Uri? = photoFile?.let {
        FileProvider.getUriForFile(requireContext(), "com.fotoventa.app.fileprovider", it)
    }

    private fun onPhotoConfirmed() {
        val activity = requireActivity() as MainActivity
        val uri = photoUri() ?: return
        when (step) {
            STEP_CAR -> {
                activity.viewModel.carPhotoUri = uri
                activity.goToSheetPhoto()
            }
            STEP_SHEET -> {
                activity.viewModel.sheetPhotoUri = uri
                activity.goToOcr(uri, OCRFragment.TARGET_SHEET)
            }
            STEP_SPECS -> {
                activity.viewModel.specsPhotoUri = uri
                activity.goToOcr(uri, OCRFragment.TARGET_SPECS)
            }
        }
    }

    private fun onSkip() {
        val activity = requireActivity() as MainActivity
        when (step) {
            STEP_SHEET -> activity.goToSpecsPhoto()
            STEP_SPECS -> activity.goToTemplate()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

