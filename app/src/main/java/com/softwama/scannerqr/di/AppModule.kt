package com.softwama.scannerqr.di

import com.softwama.scannerqr.feature.scanner.presentation.viewmodel.ScannerViewModel
import com.softwama.scannerqr.features.scanner.domain.usecase.ProcessQrCodeUseCase
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { ProcessQrCodeUseCase() }
    viewModel { ScannerViewModel(get()) }
}