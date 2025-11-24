package com.softwama.scannerqr.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.softwama.scannerqr.features.profile.ui.ProfileScreen
import com.softwama.scannerqr.features.scanner.presentation.ui.ScannerScreen
import com.softwama.scannerqr.feature.scanner.presentation.viewmodel.ScannerViewModel
import com.softwama.scannerqr.features.generator.ui.GenerateQrScreen

@Composable
fun AppNavigation(viewModel: ScannerViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "profile"
    ) {

        composable("profile") {
            ProfileScreen(
                onScanClick = { navController.navigate("scanner") },
                onGenerateClick = { navController.navigate("generate") }
            )
        }

        composable("scanner") {
            ScannerScreen(viewModel = viewModel)
        }

        composable("generate") {
            GenerateQrScreen()
        }
    }
}
