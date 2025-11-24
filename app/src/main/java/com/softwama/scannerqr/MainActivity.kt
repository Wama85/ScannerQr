package com.softwama.scannerqr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.softwama.scannerqr.features.scanner.domain.usecase.ProcessQrCodeUseCase
import com.softwama.scannerqr.feature.scanner.presentation.viewmodel.ScannerViewModel
import com.softwama.scannerqr.features.scanner.presentation.ui.ScannerScreen
import com.softwama.scannerqr.navigation.AppNavigation


import com.softwama.scannerqr.ui.theme.ScannerQrTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // ✅ Crear ViewModel manualmente (sin Koin, para mantenerlo simple)
        val viewModel = ScannerViewModel(ProcessQrCodeUseCase())

        setContent {
            ScannerQrTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // ✅ Llamar a la pantalla del escáner
                    AppNavigation(viewModel = viewModel)
                }
            }
        }
    }
}
