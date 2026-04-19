package com.naeneun.librarycard.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.naeneun.librarycard.R
import com.naeneun.librarycard.data.LibraryCard
import com.naeneun.librarycard.data.LibraryCardDatabase
import com.naeneun.librarycard.data.LibraryCardRepository
import com.naeneun.librarycard.databinding.ActivityAddCardBinding
import com.naeneun.librarycard.util.CardColorPalette
import kotlinx.coroutines.launch
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class AddCardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddCardBinding
    private lateinit var repository: LibraryCardRepository
    private lateinit var cameraExecutor: ExecutorService

    private val barcodeScanner by lazy {
        BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(
                    Barcode.FORMAT_CODE_128,
                    Barcode.FORMAT_CODE_39,
                    Barcode.FORMAT_CODABAR
                )
                .build()
        )
    }

    private var cameraProvider: ProcessCameraProvider? = null
    @Volatile
    private var isProcessingFrame = false
    @Volatile
    private var hasScannedValue = false
    private var lastCandidateValue: String? = null
    private var stableHitCount = 0

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            openScanner()
        } else {
            Toast.makeText(this, R.string.camera_permission_denied, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddCardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = LibraryCardRepository(
            LibraryCardDatabase.getInstance(applicationContext).libraryCardDao()
        )
        cameraExecutor = Executors.newSingleThreadExecutor()

        binding.topAppBar.setNavigationOnClickListener { finish() }
        binding.scanButton.setOnClickListener { handleScanClick() }
        binding.closeScannerButton.setOnClickListener { stopScanner() }
        binding.saveButton.setOnClickListener { saveCard() }
    }

    override fun onDestroy() {
        stopScanner()
        barcodeScanner.close()
        cameraExecutor.shutdown()
        super.onDestroy()
    }

    private fun handleScanClick() {
        if (hasCameraPermission()) {
            openScanner()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun openScanner() {
        hasScannedValue = false
        lastCandidateValue = null
        stableHitCount = 0
        binding.scannerPanel.visibility = View.VISIBLE
        binding.contentScroll.post {
            binding.contentScroll.smoothScrollTo(0, binding.scannerPanel.bottom)
        }
        startCamera()
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            runCatching {
                val provider = cameraProviderFuture.get()
                cameraProvider = provider
                provider.unbindAll()

                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(binding.cameraPreview.surfaceProvider)
                }

                val analyzer = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { analysis ->
                        analysis.setAnalyzer(cameraExecutor, BarcodeAnalyzer(::onBarcodeScanned))
                    }

                provider.bindToLifecycle(
                    this,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    analyzer
                )
            }.onFailure {
                binding.scannerPanel.visibility = View.GONE
                Toast.makeText(this, R.string.scanner_failed, Toast.LENGTH_SHORT).show()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun stopScanner() {
        binding.scannerPanel.visibility = View.GONE
        cameraProvider?.unbindAll()
        isProcessingFrame = false
    }

    private fun onBarcodeScanned(rawValue: String) {
        if (hasScannedValue) return
        hasScannedValue = true

        val memberNumber = rawValue.trim().uppercase()
        runOnUiThread {
            binding.memberNumberInput.editText?.setText(memberNumber)
            stopScanner()
            Toast.makeText(this, R.string.scanner_success, Toast.LENGTH_SHORT).show()
        }
    }

    private fun hasCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun saveCard() {
        val libraryName = binding.libraryNameInput.editText?.text?.toString()?.trim().orEmpty()
        val memberName = binding.memberNameInput.editText?.text?.toString()?.trim().orEmpty()
        val memberNumber = binding.memberNumberInput.editText?.text?.toString()?.trim().orEmpty()

        var hasError = false
        if (libraryName.isBlank()) {
            binding.libraryNameInput.error = getString(R.string.required_message)
            hasError = true
        } else {
            binding.libraryNameInput.error = null
        }
        if (memberName.isBlank()) {
            binding.memberNameInput.error = getString(R.string.required_message)
            hasError = true
        } else {
            binding.memberNameInput.error = null
        }
        if (memberNumber.isBlank()) {
            binding.memberNumberInput.error = getString(R.string.required_message)
            hasError = true
        } else {
            binding.memberNumberInput.error = null
        }
        if (hasError) return

        val palette = CardColorPalette.pickFor(
            libraryName = libraryName,
            memberName = memberName,
            memberNumber = memberNumber
        )

        lifecycleScope.launch {
            repository.insert(
                LibraryCard(
                    libraryName = libraryName,
                    memberName = memberName,
                    memberNumber = memberNumber,
                    themeColorHex = palette.cardColorHex,
                    accentColorHex = palette.barcodeColorHex
                )
            )
            finish()
        }
    }

    private inner class BarcodeAnalyzer(
        private val onScanned: (String) -> Unit
    ) : ImageAnalysis.Analyzer {

        @ExperimentalGetImage
        override fun analyze(imageProxy: ImageProxy) {
            val mediaImage = imageProxy.image
            if (mediaImage == null || isProcessingFrame || hasScannedValue) {
                imageProxy.close()
                return
            }

            isProcessingFrame = true
            val image = InputImage.fromMediaImage(
                mediaImage,
                imageProxy.imageInfo.rotationDegrees
            )

            barcodeScanner.process(image)
                .addOnSuccessListener { barcodes ->
                    barcodes.bestStableValue()?.let { candidate ->
                        if (candidate == lastCandidateValue) {
                            stableHitCount += 1
                        } else {
                            lastCandidateValue = candidate
                            stableHitCount = 1
                        }

                        if (stableHitCount >= REQUIRED_STABLE_HITS) {
                            onScanned(candidate)
                        }
                    } ?: run {
                        lastCandidateValue = null
                        stableHitCount = 0
                    }
                }
                .addOnCompleteListener {
                    isProcessingFrame = false
                    imageProxy.close()
                }
        }

        private fun List<Barcode>.bestStableValue(): String? {
            return asSequence()
                .mapNotNull { barcode ->
                    barcode.rawValue
                        ?.trim()
                        ?.uppercase()
                        ?.replace(" ", "")
                        ?.takeIf { value ->
                            value.length in MIN_MEMBER_NUMBER_LENGTH..MAX_MEMBER_NUMBER_LENGTH &&
                                value.all { it.isLetterOrDigit() } &&
                                value.any { it.isDigit() } &&
                                value.any { it.isLetter() }
                        }
                }
                .sortedByDescending { it.length }
                .firstOrNull()
        }
    }

    companion object {
        private const val REQUIRED_STABLE_HITS = 3
        private const val MIN_MEMBER_NUMBER_LENGTH = 4
        private const val MAX_MEMBER_NUMBER_LENGTH = 20
    }
}
