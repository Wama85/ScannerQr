package com.softwama.scannerqr.feature.scanner.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.softwama.scannerqr.feature.scanner.domain.model.QrResult

import com.softwama.scannerqr.features.scanner.domain.usecase.ProcessQrCodeUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ScannerViewModel(
    private val processQrCode: ProcessQrCodeUseCase
) : ViewModel() {

    private val _result = MutableStateFlow<QrResult?>(null)
    val result = _result.asStateFlow()

    fun onQrScanned(content: String) {
        viewModelScope.launch {
            _result.value = processQrCode(content)
        }
    }
}