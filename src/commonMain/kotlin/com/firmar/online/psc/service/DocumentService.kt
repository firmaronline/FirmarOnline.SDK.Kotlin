package com.firmar.online.psc.service

import com.firmar.online.psc.config.PscConfig
import io.ktor.client.*
import kotlinx.serialization.json.Json

/**
 * Servicio para gestión de documentos
 */
class DocumentService(
    httpClient: HttpClient,
    config: PscConfig,
    json: Json
) : BaseService(httpClient, config, json) {

    /**
     * Descarga un documento firmado
     * 
     * @param documentId ID del documento
     * @return Bytes del documento
     */
    suspend fun downloadSignedDocument(documentId: String): ByteArray {
        // Implementación simulada
        return ByteArray(0)
    }
}