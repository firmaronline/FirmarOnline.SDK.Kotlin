package com.firmar.online.psc.service

import com.firmar.online.psc.config.PscConfig
import com.firmar.online.psc.model.DocumentSet
import com.firmar.online.psc.model.DocumentSetInfo
import com.firmar.online.psc.model.SimpleDocumentSet
import io.ktor.client.*
import kotlinx.serialization.json.Json

/**
 * Servicio para gestión completa de sobres de documentos.
 * 
 * Este servicio proporciona todas las operaciones necesarias para el ciclo de vida
 * completo de un sobre de documentos, desde su creación hasta su finalización.
 * 
 * ## Operaciones principales:
 * - Creación de sobres simples y complejos
 * - Consulta de estado y información detallada
 * - Gestión del ciclo de vida (cancelar, recordatorios, purga)
 * - Descarga de documentos firmados
 * 
 * @param httpClient Cliente HTTP configurado
 * @param config Configuración del servicio PSC
 * @param json Configuración de serialización JSON
 */
class DocumentSetService(
    httpClient: HttpClient,
    config: PscConfig,
    json: Json
) : BaseService(httpClient, config, json) {
    
    /**
     * Crea un sobre de documentos completo con múltiples destinatarios y documentos.
     * 
     * Este método permite crear sobres complejos con configuraciones avanzadas,
     * múltiples documentos y destinatarios con diferentes tipos de acciones.
     * 
     * ## Ejemplo:
     * ```kotlin
     * val documentSet = DocumentSet(
     *     documentSetName = "Contrato Complejo",
     *     documents = listOf(documento1, documento2),
     *     recipients = listOf(destinatario1, destinatario2)
     * )
     * val documentSetId = client.documentSets.createDocumentSet(documentSet)
     * ```
     * 
     * @param documentSet Configuración completa del sobre de documentos
     * @return ID único del sobre creado
     * @throws PscApiException si hay errores en la API
     * @throws PscNetworkException si hay problemas de conectividad
     * @see DocumentSet
     */
    suspend fun createDocumentSet(documentSet: DocumentSet): String {
        val response: String = post("/PSC/v40/DocumentSet", documentSet)
        return response.trim('"')
    }
    
    /**
     * Crea un sobre simple con un único documento y destinatario.
     * 
     * Este es el método más común para crear sobres de firma. Ideal para
     * casos de uso simples donde se necesita que una persona firme un documento.
     * 
     * ## Ejemplo con DSL:
     * ```kotlin
     * val documentSet = simpleDocumentSet {
     *     documentSetName = "Mi Contrato"
     *     senderMail = "empresa@example.com"
     *     
     *     document {
     *         name = "contrato.pdf"
     *         b64PDFContent = base64Content
     *     }
     *     
     *     recipient {
     *         name = "Juan Pérez"
     *         email = "juan@example.com"
     *         actionType = RecipientActionType.BIO_SIGNATURE
     *     }
     * }
     * val documentSetId = client.documentSets.createSimpleDocumentSet(documentSet)
     * ```
     * 
     * @param simpleDocumentSet Configuración del sobre simple
     * @return ID único del sobre creado
     * @throws PscApiException si hay errores de validación o API
     * @throws PscNetworkException si hay problemas de conectividad
     * @see SimpleDocumentSet
     */
    suspend fun createSimpleDocumentSet(simpleDocumentSet: SimpleDocumentSet): String {
        val response: String = post("/PSC/v40/DocumentSet/Simple", simpleDocumentSet)
        return response.trim('"')
    }
    
    /**
     * Obtiene información completa de un sobre de documentos.
     * 
     * Devuelve toda la información disponible del sobre, incluyendo:
     * - Estado actual y fechas importantes
     * - Lista de documentos incluidos
     * - Información de destinatarios y sus acciones
     * - Metadatos del sobre
     * 
     * ## Ejemplo:
     * ```kotlin
     * val info = client.documentSets.getDocumentSet(documentSetId)
     * println("Estado: ${info.statusCode}")
     * println("Creado: ${info.creationDate}")
     * 
     * info.recipients?.forEach { recipient ->
     *     println("Destinatario: ${recipient.name} - ${recipient.email}")
     * }
     * ```
     * 
     * @param documentSetId ID único del sobre a consultar
     * @return Información completa del sobre
     * @throws PscApiException si el sobre no existe o hay errores de API
     * @throws PscNetworkException si hay problemas de conectividad
     * @see DocumentSetInfo
     */
    suspend fun getDocumentSet(documentSetId: String): DocumentSetInfo {
        return get("/PSC/v40/DocumentSet/$documentSetId")
    }
    
    /**
     * Lista todos los sobres de documentos del usuario.
     * 
     * Devuelve un historial de todos los sobres creados por el usuario,
     * ordenados por fecha de creación (más recientes primero).
     * 
     * ## Ejemplo:
     * ```kotlin
     * val sobres = client.documentSets.listDocumentSets()
     * sobres.forEach { sobre ->
     *     println("${sobre.documentSetName} - ${sobre.statusCode}")
     * }
     * ```
     * 
     * @return Lista de información de sobres
     * @throws PscApiException si hay errores de API
     * @throws PscNetworkException si hay problemas de conectividad
     */
    suspend fun listDocumentSets(): List<DocumentSetInfo> {
        return get("/PSC/v40/History")
    }
    
    /**
     * Cancela un sobre de documentos pendiente.
     * 
     * Solo se pueden cancelar sobres que estén en estado PENDING o CREATED.
     * Una vez cancelado, el sobre no puede ser firmado ni reactivado.
     * 
     * ## Ejemplo:
     * ```kotlin
     * try {
     *     client.documentSets.cancelDocumentSet(documentSetId)
     *     println("Sobre cancelado exitosamente")
     * } catch (e: PscApiException) {
     *     println("No se pudo cancelar: ${e.message}")
     * }
     * ```
     * 
     * @param documentSetId ID único del sobre a cancelar
     * @throws PscApiException si el sobre no se puede cancelar o no existe
     * @throws PscNetworkException si hay problemas de conectividad
     */
    suspend fun cancelDocumentSet(documentSetId: String) {
        put<Unit>("/PSC/v40/DocumentSet/Cancel/$documentSetId")
    }
    
    /**
     * Envía un recordatorio a los destinatarios pendientes.
     * 
     * Reenvía las notificaciones de firma a todos los destinatarios que
     * aún no han completado sus acciones requeridas.
     * 
     * ## Ejemplo:
     * ```kotlin
     * client.documentSets.sendReminder(documentSetId)
     * println("Recordatorio enviado")
     * ```
     * 
     * @param documentSetId ID único del sobre
     * @throws PscApiException si hay errores de API
     * @throws PscNetworkException si hay problemas de conectividad
     */
    suspend fun sendReminder(documentSetId: String) {
        put<Unit>("/PSC/v40/DocumentSet/Resend/$documentSetId")
    }
    
    /**
     * Obtiene únicamente el estado numérico de un sobre.
     * 
     * Método optimizado para consultas rápidas de estado cuando no se
     * necesita toda la información del sobre.
     * 
     * ## Estados comunes:
     * - 1: CREATED (Creado)
     * - 2: PENDING (Pendiente)
     * - 3: COMPLETED (Completado)
     * - 4: CANCELED (Cancelado)
     * - 5: EXPIRED (Expirado)
     * 
     * ## Ejemplo:
     * ```kotlin
     * val status = client.documentSets.getDocumentSetStatus(documentSetId)
     * when (status) {
     *     3 -> println("Sobre completado")
     *     2 -> println("Sobre pendiente")
     *     else -> println("Estado: $status")
     * }
     * ```
     * 
     * @param documentSetId ID único del sobre
     * @return Código numérico del estado
     * @throws PscApiException si el sobre no existe
     * @throws PscNetworkException si hay problemas de conectividad
     * @see DocumentSetStatusCode
     */
    suspend fun getDocumentSetStatus(documentSetId: String): Int {
        return get("/PSC/v40/DocumentSet/Status/$documentSetId")
    }
    
    /**
     * Obtiene la URL pública del sobre para acceso directo.
     * 
     * Esta URL permite a los destinatarios acceder directamente al sobre
     * sin necesidad de autenticación adicional.
     * 
     * ## Ejemplo:
     * ```kotlin
     * val url = client.documentSets.getDocumentSetUrl(documentSetId)
     * println("URL del sobre: $url")
     * // Enviar URL por email, SMS, etc.
     * ```
     * 
     * @param documentSetId ID único del sobre
     * @return URL pública del sobre
     * @throws PscApiException si el sobre no existe
     * @throws PscNetworkException si hay problemas de conectividad
     */
    suspend fun getDocumentSetUrl(documentSetId: String): String {
        return get("/PSC/v40/DocumentSet/Url/$documentSetId")
    }
    
    /**
     * Purga permanentemente un sobre completado.
     * 
     * **ATENCIÓN**: Esta operación es irreversible. Una vez purgado,
     * el sobre y todos sus documentos se eliminan permanentemente.
     * 
     * Solo se pueden purgar sobres en estado COMPLETED o CANCELED.
     * 
     * ## Ejemplo:
     * ```kotlin
     * // Verificar que el sobre esté completado
     * val info = client.documentSets.getDocumentSet(documentSetId)
     * if (info.statusCode == DocumentSetStatusCode.COMPLETED) {
     *     client.documentSets.purgeDocumentSet(documentSetId)
     *     println("Sobre purgado permanentemente")
     * }
     * ```
     * 
     * @param documentSetId ID único del sobre a purgar
     * @throws PscApiException si el sobre no se puede purgar
     * @throws PscNetworkException si hay problemas de conectividad
     */
    suspend fun purgeDocumentSet(documentSetId: String) {
        put<Unit>("/PSC/v40/DocumentSet/Purge/$documentSetId")
    }
    
    /**
     * Descarga el sobre completo firmado como archivo ZIP.
     * 
     * El archivo ZIP contiene todos los documentos firmados, certificados
     * de firma y metadatos del proceso de firma.
     * 
     * ## Ejemplo:
     * ```kotlin
     * val zipBytes = client.documentSets.downloadSignedDocumentSet(documentSetId)
     * File("sobre_firmado.zip").writeBytes(zipBytes)
     * ```
     * 
     * @param documentSetId ID único del sobre
     * @return Contenido del archivo ZIP como array de bytes
     * @throws PscApiException si el sobre no está completado
     * @throws PscNetworkException si hay problemas de conectividad
     */
    suspend fun downloadSignedDocumentSet(documentSetId: String): ByteArray {
        return downloadBytes("/PSC/v40/DocumentSet/Download/$documentSetId")
    }
}