package com.softwama.scannerqr.features.scanner.domain.usecase

import com.softwama.scannerqr.feature.scanner.domain.model.QrResult

class ProcessQrCodeUseCase {
    operator fun invoke(content: String): QrResult {
        // Detectar tipo de contenido
        val tipo = when {
            content.startsWith("http://") || content.startsWith("https://") -> "Enlace web"
            content.startsWith("WIFI:") -> "Red WiFi"
            content.startsWith("mailto:") -> "Correo electrónico"
            content.startsWith("SMSTO:") -> "Mensaje SMS"
            content.startsWith("TEL:") -> "Teléfono"
            content.startsWith("BEGIN:VCARD") -> "Contacto"
            else -> "Texto"
        }

        return QrResult(content = content, tipo = tipo)
    }
}
