package com.softwama.scannerqr.features.scanner.presentation.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.zxing.*
import com.google.zxing.common.HybridBinarizer
import com.softwama.scannerqr.feature.scanner.presentation.viewmodel.ScannerViewModel

import java.nio.ByteBuffer
import java.util.concurrent.Executors

@Composable
fun ScannerScreen(viewModel: ScannerViewModel) {
    val context = LocalContext.current
    var permisoConcedido by remember { mutableStateOf(false) }

    val permisoCamara = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        permisoConcedido = it
    }

    // 📸 Lanzador para seleccionar imagen de galería
    val galeriaLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { analizarImagenDesdeGaleria(it, context, viewModel) }
    }

    // Pedir permiso de cámara
    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED
        ) {
            permisoCamara.launch(Manifest.permission.CAMERA)
        } else {
            permisoConcedido = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        if (permisoConcedido) {
            val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val cameraExecutor = Executors.newSingleThreadExecutor()

                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = androidx.camera.core.Preview.Builder().build()
                            .also { it.setSurfaceProvider(previewView.surfaceProvider) }

                        val imageAnalyzer = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()
                            .also { analysis ->
                                analysis.setAnalyzer(cameraExecutor) { image ->
                                    scanBarcodeFromImage(image, viewModel)
                                }
                            }

                        try {
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                ctx as androidx.lifecycle.LifecycleOwner,
                                androidx.camera.core.CameraSelector.DEFAULT_BACK_CAMERA,
                                preview,
                                imageAnalyzer
                            )
                        } catch (exc: Exception) {
                            Log.e("CameraX", "Error al iniciar la cámara", exc)
                        }
                    }, ContextCompat.getMainExecutor(ctx))

                    previewView
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 📁 Botón para abrir galería
            Button(
                onClick = { galeriaLauncher.launch("image/*") },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("📁 Escanear desde galería")
            }

            Spacer(modifier = Modifier.height(16.dp))

            val resultado by viewModel.result.collectAsState()
            resultado?.let { qr ->
                val texto = qr.content

                Text(
                    text = "🔍 Tipo: ${qr.tipo}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(top = 16.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                when (qr.tipo) {
                    "Enlace web" -> {
                        Text(
                            text = texto,
                            color = MaterialTheme.colorScheme.primary,
                            textDecoration = TextDecoration.Underline,
                            modifier = Modifier.clickable {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(texto))
                                context.startActivity(intent)
                            }
                        )
                    }

                    "Teléfono" -> {
                        val phone = texto.removePrefix("TEL:")
                        Text(
                            text = "📞 Llamar al: $phone",
                            color = MaterialTheme.colorScheme.primary,
                            textDecoration = TextDecoration.Underline,
                            modifier = Modifier.clickable {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                                context.startActivity(intent)
                            }
                        )
                    }

                    "Correo electrónico" -> {
                        val email = texto.removePrefix("mailto:")
                        Text(
                            text = "📧 Enviar correo a: $email",
                            color = MaterialTheme.colorScheme.primary,
                            textDecoration = TextDecoration.Underline,
                            modifier = Modifier.clickable {
                                val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email"))
                                context.startActivity(intent)
                            }
                        )
                    }

                    "Red WiFi" -> {
                        val ssid = Regex("S:(.*?);").find(texto)?.groupValues?.get(1) ?: "Desconocido"
                        val pass = Regex("P:(.*?);").find(texto)?.groupValues?.get(1) ?: "Sin contraseña"
                        Column {
                            Text("📡 Red WiFi detectada:")
                            Text("SSID: $ssid")
                            Text("Contraseña: $pass")
                        }
                    }

                    else -> {
                        Text(
                            text = texto,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        } else {
            Text("🔒 Se necesita permiso de cámara", modifier = Modifier.padding(16.dp))
        }
    }
}

/* ✅ Escaneo en vivo con CameraX */
private fun scanBarcodeFromImage(image: ImageProxy, viewModel: ScannerViewModel) {
    val buffer: ByteBuffer = image.planes[0].buffer
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)

    val width = image.width
    val height = image.height
    val source = PlanarYUVLuminanceSource(bytes, width, height, 0, 0, width, height, false)
    val bitmap = BinaryBitmap(HybridBinarizer(source))

    try {
        val hints = mapOf(DecodeHintType.POSSIBLE_FORMATS to BarcodeFormat.values().toList())
        val reader = MultiFormatReader().apply { setHints(hints) }
        val result = reader.decode(bitmap)
        result?.text?.let {
            Log.d("QR", "Detectado: $it")
            viewModel.onQrScanned(it)
        }
    } catch (_: NotFoundException) {
        // Ningún QR detectado en este frame
    } finally {
        image.close()
    }
}

/* 🖼️ Escaneo desde imagen seleccionada */
private fun analizarImagenDesdeGaleria(uri: Uri, context: android.content.Context, viewModel: ScannerViewModel) {
    try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val bitmap = BitmapFactory.decodeStream(inputStream)
        inputStream?.close()

        val intArray = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(intArray, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        val source = RGBLuminanceSource(bitmap.width, bitmap.height, intArray)
        val binaryBitmap = BinaryBitmap(HybridBinarizer(source))

        val reader = MultiFormatReader()
        val result = reader.decode(binaryBitmap)

        result?.text?.let {
            Log.d("QR", "Desde galería: $it")
            viewModel.onQrScanned(it)
        }
    } catch (e: Exception) {
        Log.e("QR", "Error al leer imagen: ${e.message}")
    }
}
