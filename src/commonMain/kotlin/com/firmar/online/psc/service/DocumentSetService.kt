package com.firmar.online.psc.service

import com.firmar.online.psc.config.PscConfig
import com.firmar.online.psc.model.DocumentSet
import com.firmar.online.psc.model.SimpleDocumentSet
import io.ktor.client.*
import kotlinx.serialization.json.Json

/**
 * Servicio para gestión de sobres de documentos
 */
class DocumentSetService(
    httpClient: HttpClient,
    config: PscConfig,
    json: Json
) : BaseService(httpClient, config, json) {

    /**
     * Crea un sobre simple con un documento y un destinatario
     * 
     * @param documentSet Datos del sobre a crear
     * @return ID del sobre creado
     */
    suspend fun createSimpleDocumentSet(documentSet: SimpleDocumentSet): String {
        return post<SimpleDocumentSet, String>("api/v1/document-sets/simple", documentSet)
    }
    
    /**
     * Obtiene información de un sobre
     * 
     * @param documentSetId ID del sobre
     * @return Información del sobre
     */
    suspend fun getDocumentSet(documentSetId: String): DocumentSet {
        return get("api/v1/document-sets/$documentSetId")
    }
    
    /**
     * Cancela un sobre
     * 
     * @param documentSetId ID del sobre
     * @return true si se canceló correctamente
     */
    suspend fun cancelDocumentSet(documentSetId: String): Boolean {
        return post<Unit, Boolean>("api/v1/document-sets/$documentSetId/cancel", Unit)
    }
    
    /**
     * Obtiene el enlace de acceso para un destinatario
     * 
     * @param documentSetId ID del sobre
     * @param recipientId ID del destinatario
     * @return URL de acceso
     */
    suspend fun getRecipientAccessUrl(documentSetId: String, recipientId: String): String {
        return get("api/v1/document-sets/$documentSetId/recipients/$recipientId/access-url")
    }
    
    /**
     * Reenvía la notificación a un destinatario
     * 
     * @param documentSetId ID del sobre
     * @param recipientId ID del destinatario
     * @return true si se reenvió correctamente
     */
    suspend fun resendNotification(documentSetId: String, recipientId: String): Boolean {
        return post<Unit, Boolean>("api/v1/document-sets/$documentSetId/recipients/$recipientId/resend", Unit)
    }
    
    /**
     * Obtiene la lista de sobres
     * 
     * @param page Número de página
     * @param pageSize Tamaño de página
     * @param status Estado de los sobres (opcional)
     * @return Lista de sobres
     */
    suspend fun listDocumentSets(page: Int = 1, pageSize: Int = 20, status: String? = null): List<DocumentSet> {
        val endpoint = buildString {
            append("api/v1/document-sets?page=$page&pageSize=$pageSize")
            if (status != null) {
                append("&status=$status")
            }
        }
        return get(endpoint)
    }
}