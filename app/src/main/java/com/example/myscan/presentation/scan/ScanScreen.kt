package com.example.myscan.presentation.scan

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.BrightnessLow
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewModelScope
import com.example.myscan.domain.model.ScannedItem
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@SuppressLint("UnrememberedMutableState")
@Composable
fun ScanScreen(
    onCancel: () -> Unit,
    viewModel: ScanViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Estado del permiso usando la API estándar de Android
    val hasCameraPermission = remember {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    var permissionRequested by remember { mutableStateOf(false) }

    // Solicitar permiso si no está concedido
    LaunchedEffect(Unit) {
        if (!hasCameraPermission && !permissionRequested) {
            permissionRequested = true
            val activity = context as? androidx.activity.ComponentActivity
            activity?.let {
                ActivityCompat.requestPermissions(
                    it,
                    arrayOf(Manifest.permission.CAMERA),
                    100
                )
            }
        }
    }

    // Verificar permiso nuevamente cuando cambia
    val permissionGranted by derivedStateOf {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    if (!permissionGranted) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Permiso de cámara necesario")
                Button(onClick = {
                    val activity = context as? androidx.activity.ComponentActivity
                    activity?.let {
                        ActivityCompat.requestPermissions(
                            it,
                            arrayOf(Manifest.permission.CAMERA),
                            100
                        )
                    }
                }) {
                    Text("Solicitar permiso")
                }
            }
        }
        return
    }

    var previewView by remember { mutableStateOf<PreviewView?>(null) }
    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    var torchEnabled by remember { mutableStateOf(false) }

    val cameraExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }

    var lastScannedContent by remember { mutableStateOf("") }
    var isProcessing by remember { mutableStateOf(false) }

    fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({
            try {
                val provider = cameraProviderFuture.get()
                cameraProvider = provider

                previewView?.let { view ->
                    camera = setupCamera(
                        lifecycleOwner = lifecycleOwner,
                        cameraProvider = provider,
                        previewView = view,
                        cameraExecutor = cameraExecutor,
                        onBarcodeDetected = { barcode ->

                            val content =
                                barcode.rawValue ?: barcode.displayValue ?: ""

                            if (content.isNotEmpty() &&
                                content != lastScannedContent &&
                                !isProcessing
                            ) {
                                isProcessing = true
                                lastScannedContent = content

                                viewModel.viewModelScope.launch {
                                    val saved = viewModel.saveAndNotify(
                                        ScannedItem(
                                            content = content,
                                            format = barcode.format.toString()
                                        )
                                    )

                                    Toast.makeText(
                                        context,
                                        if (saved) "Guardado: $content"
                                        else "Código ya existente",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    delay(600)
                                    cameraProvider?.unbindAll()
                                    onCancel()
                                    isProcessing = false
                                }
                            }
                        }
                    )
                }

            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Error cámara: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }, ContextCompat.getMainExecutor(context))
    }

    LaunchedEffect(previewView) {
        if (previewView != null) startCamera()
    }

    LaunchedEffect(torchEnabled) {
        camera?.cameraControl?.enableTorch(torchEnabled)
    }

    Box(modifier = Modifier.fillMaxSize()) {

        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                    previewView = this
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        IconButton(
            onClick = {
                cameraProvider?.unbindAll()
                onCancel()
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Close, contentDescription = "Cancelar")
        }

        FloatingActionButton(
            onClick = { torchEnabled = !torchEnabled },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = if (torchEnabled)
                    Icons.Default.BrightnessHigh
                else
                    Icons.Default.BrightnessLow,
                contentDescription = "Flash"
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
            cameraProvider?.unbindAll()
        }
    }
}

@SuppressLint("UnsafeOptInUsageError")
private fun setupCamera(
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    cameraProvider: ProcessCameraProvider,
    previewView: PreviewView,
    cameraExecutor: java.util.concurrent.ExecutorService,
    onBarcodeDetected: (com.google.mlkit.vision.barcode.common.Barcode) -> Unit
): Camera {

    val preview = Preview.Builder()
        .setTargetResolution(android.util.Size(640, 480))
        .build()
        .also {
            it.setSurfaceProvider(previewView.surfaceProvider)
        }

    val imageAnalysis = ImageAnalysis.Builder()
        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
        .setTargetResolution(android.util.Size(320, 240))
        .build()

    val barcodeScanner = BarcodeScanning.getClient()

    imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->

        val mediaImage = imageProxy.image

        if (mediaImage == null) {
            imageProxy.close()
            return@setAnalyzer
        }

        val inputImage = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees
        )

        barcodeScanner.process(inputImage)
            .addOnSuccessListener { barcodes ->
                if (barcodes.isNotEmpty()) {
                    onBarcodeDetected(barcodes.first())
                }
            }
            .addOnFailureListener {
                //error
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }

    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

    cameraProvider.unbindAll()

    return try {
        cameraProvider.bindToLifecycle(
            lifecycleOwner,
            cameraSelector,
            preview,
            imageAnalysis
        )
    } catch (e: Exception) {
        e.printStackTrace()
        // Fallback: Solo con Preview
        try {
            cameraProvider.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                preview
            )
        } catch (e2: Exception) {
            // Fallback: Solo con ImageAnalysis
            cameraProvider.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                imageAnalysis
            )
        }
    }
}