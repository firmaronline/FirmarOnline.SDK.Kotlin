package com.firmar.online.psc.service

import com.firmar.online.psc.config.PscConfig
import com.firmar.online.psc.model.DocumentInfo
import io.ktor.client.*
import kotlinx.serialization.json.Json

/**
 * Servicio para gestión de documentos individuales dentro de sobres.
 * 
 * Este servicio proporciona operaciones específicas para documentos,
 * incluyendo consulta de información, descarga de versiones originales
 * y firmadas, así como acceso a evidencias y pistas de auditoría.
 * 
 * ## Funcionalidades principales:
 * - Consulta de información de documentos
 * - Descarga de documentos originales y firmados
 * - Acceso a evidencias criptográficas
 * - Generación de pistas de auditoría
 * 
 * @param httpClient Cliente HTTP configurado
 * @param config Configuración del servicio PSC
 * @param json Configuración de serialización JSON
 */
class DocumentService(
    httpClient: HttpClient,
    config: PscConfig,
    json: Json
) : BaseService(httpClient, config, json) {
    
    /**
     * Obtiene información detallada de un documento específico.
     * 
     * Devuelve metadatos completos del documento, incluyendo:
     * - Nombre y tipo de archivo
     * - Número de páginas
     * - Estado de firma
     * - Información de widgets de firma
     * 
     * ## Ejemplo:
     * ```kotlin
     * val docInfo = client.documents.getDocument(documentSetId, documentId)
     * println("Documento: ${docInfo.name}")
     * println("Páginas: ${docInfo.pages}")
     * println("Estado: ${docInfo.status}")
     * ```
     * 
     * @param documentSetId ID único del sobre que contiene el documento
     * @param documentId ID único del documento
     * @return Información completa del documento
     * @throws PscApiException si el documento no existe
     * @throws PscNetworkException si hay problemas de conectividad
     * @see DocumentInfo
     */
    suspend fun getDocument(documentSetId: String, documentId: String): DocumentInfo {
        return get("/PSC/v40/DocumentSet/Document/$documentSetId/$documentId")
    }
    
    /**
     * Obtiene información de todos los documentos de un sobre.
     * 
     * Devuelve una lista con la información de todos los documentos
     * incluidos en el sobre especificado.
     * 
     * ## Ejemplo:
     * ```kotlin
     * val documentos = client.documents.getDocuments(documentSetId)
     * documentos.forEach { doc ->
     *     println("${doc.name} - ${doc.pages} páginas")
     * }
     * ```
     * 
     * @param documentSetId ID único del sobre
     * @return Lista de información de documentos
     * @throws PscApiException si el sobre no existe
     * @throws PscNetworkException si hay problemas de conectividad
     */
    suspend fun getDocuments(documentSetId: String): List<DocumentInfo> {
        return get("/PSC/v40/DocumentSet/Document/$documentSetId")
    }
    
    /**
     * Descarga la versión original de un documento.
     * 
     * Devuelve el documento tal como fue subido originalmente,
     * sin firmas ni modificaciones.
     * 
     * ## Ejemplo:
     * ```kotlin
     * val originalBytes = client.documents.downloadOriginalDocument(
     *     documentSetId, documentId
     * )
     * File("documento_original.pdf").writeBytes(originalBytes)
     * ```
     * 
     * @param documentSetId ID único del sobre
     * @param documentId ID único del documento
     * @return Contenido del documento original como array de bytes
     * @throws PscApiException si el documento no existe
     * @throws PscNetworkException si hay problemas de conectividad
     */
    suspend fun downloadOriginalDocument(documentSetId: String, documentId: String): ByteArray {
        return downloadBytes("/PSC/v40/DocumentSet/Document/Original/$documentSetId/$documentId")
    }
    
    /**
     * Descarga la versión firmada de un documento.
     * 
     * Devuelve el documento con todas las firmas aplicadas y
     * certificados embebidos. Solo disponible para sobres completados.
     * 
     * ## Ejemplo:
     * ```kotlin
     * val signedBytes = client.documents.downloadSignedDocument(
     *     documentSetId, documentId
     * )
     * File("documento_firmado.pdf").writeBytes(signedBytes)
     * ```
     * 
     * @param documentSetId ID único del sobre
     * @param documentId ID único del documento
     * @return Contenido del documento firmado como array de bytes
     * @throws PscApiException si el documento no está firmado o no existe
     * @throws PscNetworkException si hay problemas de conectividad
     */
    suspend fun downloadSignedDocument(documentSetId: String, documentId: String): ByteArray {
        return downloadBytes("/PSC/v40/DocumentSet/Document/Signed/$documentSetId/$documentId")
    }
    
    /**
     * Descarga las evidencias criptográficas del sobre.
     * 
     * Las evidencias incluyen:
     * - Certificados digitales utilizados
     * - Timestamps criptográficos
     * - Hashes de documentos
     * - Metadatos de firma
     * 
     * ## Ejemplo:
     * ```kotlin
     * val evidences = client.documents.downloadEvidences(documentSetId)
     * File("evidencias.zip").writeBytes(evidences)
     * ```
     * 
     * @param documentSetId ID único del sobre
     * @return Archivo ZIP con evidencias como array de bytes
     * @throws PscApiException si el sobre no tiene evidencias disponibles
     * @throws PscNetworkException si hay problemas de conectividad
     */
    suspend fun downloadEvidences(documentSetId: String): ByteArray {
        return downloadBytes("/PSC/v40/DocumentSet/Evidences/$documentSetId")
    }
    
    /**
     * Descarga la pista de auditoría técnica del sobre.
     * 
     * La pista de auditoría contiene un registro detallado de todas
     * las acciones técnicas realizadas durante el proceso de firma:
     * - Timestamps de cada acción
     * - Direcciones IP de acceso
     * - Información del navegador/dispositivo
     * - Eventos de sistema
     * 
     * ## Ejemplo:
     * ```kotlin
     * val auditTrail = client.documents.downloadAuditTrail(documentSetId)
     * File("pista_auditoria.pdf").writeBytes(auditTrail)
     * ```
     * 
     * @param documentSetId ID único del sobre
     * @return Pista de auditoría en formato PDF como array de bytes
     * @throws PscApiException si el sobre no existe
     * @throws PscNetworkException si hay problemas de conectividad
     */
    suspend fun downloadAuditTrail(documentSetId: String): ByteArray {
        return downloadBytes("/PSC/v40/DocumentSet/AuditTrail/$documentSetId")
    }
    
    /**
     * Descarga la pista de auditoría legal del sobre.
     * 
     * La pista de auditoría legal es un documento con valor probatorio
     * que incluye:
     * - Resumen ejecutivo del proceso
     * - Información legal de los firmantes
     * - Certificación del proceso de firma
     * - Cumplimiento normativo (eIDAS, etc.)
     * 
     * **Nota**: Este documento tiene valor legal y puede ser utilizado
     * como evidencia en procesos judiciales.
     * 
     * ## Ejemplo:
     * ```kotlin
     * val legalAudit = client.documents.downloadLegalAuditTrail(documentSetId)
     * File("pista_auditoria_legal.pdf").writeBytes(legalAudit)
     * ```
     * 
     * @param documentSetId ID único del sobre
     * @return Pista de auditoría legal en formato PDF como array de bytes
     * @throws PscApiException si el sobre no está completado
     * @throws PscNetworkException si hay problemas de conectividad
     */
    suspend fun downloadLegalAuditTrail(documentSetId: String): ByteArray {
        return downloadBytes("/PSC/v40/DocumentSet/LegalAuditTrail/$documentSetId")
    }
}