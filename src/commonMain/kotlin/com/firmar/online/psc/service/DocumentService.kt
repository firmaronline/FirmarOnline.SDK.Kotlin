package com.firmar.online.psc.service

import com.firmar.online.psc.config.PscConfig
import com.firmar.online.psc.exception.PscApiException
import com.firmar.online.psc.exception.PscNetworkException
import com.firmar.online.psc.model.Document
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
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
     * Obtiene información de un documento
     * 
     * @param documentId ID del documento
     * @return Información del documento
     */
    suspend fun getDocument(documentId: String): Document {
        return get("api/v1/documents/$documentId")
    }

    /**
     * Descarga un documento original
     * 
     * @param documentId ID del documento
     * @return Bytes del documento
     */
    suspend fun downloadOriginalDocument(documentId: String): ByteArray {
        return downloadDocument(documentId, "original")
    }

    /**
     * Descarga un documento firmado
     * 
     * @param documentId ID del documento
     * @return Bytes del documento
     */
    suspend fun downloadSignedDocument(documentId: String): ByteArray {
        return downloadDocument(documentId, "signed")
    }
    
    /**
     * Descarga un documento de evidencias
     * 
     * @param documentId ID del documento
     * @return Bytes del documento
     */
    suspend fun downloadEvidenceDocument(documentId: String): ByteArray {
        return downloadDocument(documentId, "evidence")
    }
    
    /**
     * Descarga un documento
     * 
     * @param documentId ID del documento
     * @param type Tipo de documento (original, signed, evidence)
     * @return Bytes del documento
     */
    private suspend fun downloadDocument(documentId: String, type: String): ByteArray {
        try {
            val response = httpClient.get("$baseUrl/api/v1/documents/$documentId/download/$type") {
                header("Authorization", authHeader)
            }
            
            if (response.status.isSuccess()) {
                return response.readBytes()
            } else {
                val errorBody = response.bodyAsText()
                throw PscApiException(
                    "Error HTTP ${response.status.value}: ${response.status.description}",
                    response.status.value,
                    errorBody
                )
            }
        } catch (e: Exception) {
            when (e) {
                is PscApiException -> throw e
                else -> throw PscNetworkException("Error al descargar el documento: ${e.message}", e)
            }
        }
    }
}