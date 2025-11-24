package com.softwama.scannerqr.features.generator.ui

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import java.io.File
import java.io.FileOutputStream

@Composable
fun GenerateQrScreen() {
    val context = LocalContext.current
    var texto by remember { mutableStateOf("") }
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedColor by remember { mutableStateOf(Color.BLACK) } // Color QR
    var backgroundColor by remember { mutableStateOf(Color.WHITE) } // Fondo QR

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("Generar QR", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = texto,
            onValueChange = { texto = it },
            label = { Text("Ingrese texto o enlace") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Colores del QR
        Text("Color del QR:")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ColorCircle(Color.BLACK) { selectedColor = Color.BLACK }
            ColorCircle(Color.BLUE) { selectedColor = Color.BLUE }
            ColorCircle(Color.RED) { selectedColor = Color.RED }
            ColorCircle(Color.GREEN) { selectedColor = Color.GREEN }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text("Color de fondo:")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ColorCircle(Color.WHITE) { backgroundColor = Color.WHITE }
            ColorCircle(Color.YELLOW) { backgroundColor = Color.YELLOW }
            ColorCircle(Color.CYAN) { backgroundColor = Color.CYAN }
            ColorCircle(Color.LTGRAY) { backgroundColor = Color.LTGRAY }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (texto.isNotEmpty()) {
                    qrBitmap = generarQrBitmap(texto, selectedColor, backgroundColor)
                }
            }
        ) {
            Text("Generar QR")
        }

        Spacer(modifier = Modifier.height(25.dp))

        qrBitmap?.let { bmp ->
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = "QR generado",
                modifier = Modifier
                    .size(250.dp)
                    .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(10.dp))
                    .padding(10.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(onClick = {
                compartirQr(context, bmp)
            }) {
                Text("📤 Compartir QR")
            }
        }
    }
}

@Composable
fun ColorCircle(color: Int, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(35.dp)
            .background(androidx.compose.ui.graphics.Color(color), RoundedCornerShape(50))
            .clickable { onClick() }
    )
}

/* 🧠 Generador de QR con colores personalizados */
fun generarQrBitmap(texto: String, colorQR: Int, colorFondo: Int): Bitmap {
    val size = 500
    val bits = QRCodeWriter().encode(texto, BarcodeFormat.QR_CODE, size, size)

    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)

    for (x in 0 until size) {
        for (y in 0 until size) {
            bmp.setPixel(
                x,
                y,
                if (bits.get(x, y)) colorQR else colorFondo
            )
        }
    }

    return bmp
}

/* 📤 Compartir QR generado */
fun compartirQr(context: android.content.Context, bitmap: Bitmap) {
    val archivo = File(context.cacheDir, "qr_compartido.png")
    FileOutputStream(archivo).use {
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
    }

    val uri: Uri = FileProvider.getUriForFile(
        context,
        context.packageName + ".provider",
        archivo
    )

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    context.startActivity(Intent.createChooser(intent, "Compartir QR"))
}
