package com.softwama.scannerqr.features.profile.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ProfileScreen(
    onScanClick: () -> Unit,
    onGenerateClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Mi Perfil", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(28.dp))

        // CARD 1 - Escanear
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onScanClick() },
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text("📷 Escanear QR", style = MaterialTheme.typography.titleLarge)
                Text("Abrir cámara para escanear códigos QR")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // CARD 2 - Generar
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onGenerateClick() },
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text("🔧 Generar QR", style = MaterialTheme.typography.titleLarge)
                Text("Crear tu propio código QR")
            }
        }
    }
}
