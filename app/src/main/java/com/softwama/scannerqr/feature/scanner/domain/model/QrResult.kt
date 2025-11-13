package com.softwama.scannerqr.feature.scanner.domain.model
data class QrResult(
    val content: String,
    val tipo: String = "Texto",
    val timestamp: Long = System.currentTimeMillis()
)