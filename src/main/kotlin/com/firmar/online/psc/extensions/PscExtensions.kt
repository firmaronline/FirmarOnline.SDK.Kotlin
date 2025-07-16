package com.firmar.online.psc.extensions

import com.firmar.online.psc.PscClient
import com.firmar.online.psc.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Extensiones útiles para el SDK PSC que simplifican operaciones comunes.
 */

/**
 * Espera hasta que un sobre alcance un estado específico.
 * 
 * Útil para procesos síncronos donde necesitas esperar a que se complete una operación.
 * 
 * ## Ejemplo:
 * ```kotlin
 * val documentSetId = client.documentSets.createSimpleDocumentSet(documentSet)
 * 
 * // Esperar hasta que esté completado (máximo 5 minutos)
 * val finalInfo = client.waitForStatus(
 *     documentSetId = documentSetId,
 *     targetStatus = DocumentSetStatusCode.COMPLETED,
 *     timeout = 5.minutes
 * )
 * 
 * println("Sobre completado: ${finalInfo.documentSetName}")
 * ```
 * 
 * @param documentSetId ID del sobre a monitorear
 * @param targetStatus Estado objetivo a esperar
 * @param timeout Tiempo máximo de espera
 * @param pollInterval Intervalo entre consultas
 * @return Información del sobre cuando alcanza el estado objetivo
 * @throws TimeoutException si se agota el tiempo de espera
 */
suspend fun PscClient.waitForStatus(
    documentSetId: String,
    targetStatus: DocumentSetStatusCode,
    timeout: Duration = 300.seconds, // 5 minutos por defecto
    pollInterval: Duration = 5.seconds
): DocumentSetInfo {
    val startTime = Clock.System.now()
    
    while (true) {
        val info = documentSets.getDocumentSet(documentSetId)
        
        if (info.statusCode == targetStatus) {
            return info
        }
        
        // Verificar si es un estado final diferente al esperado
        if (info.statusCode in listOf(
            DocumentSetStatusCode.CANCELED,
            DocumentSetStatusCode.EXPIRED,
            DocumentSetStatusCode.COMPLETED
        ) && info.statusCode != targetStatus) {
            throw IllegalStateException(
                "El sobre alcanzó el estado ${info.statusCode} en lugar de $targetStatus"
            )
        }
        
        // Verificar timeout
        if (Clock.System.now() - startTime > timeout) {
            throw IllegalStateException(
                "Timeout esperando estado $targetStatus para sobre $documentSetId"
            )
        }
        
        delay(pollInterval)
    }
}

/**
 * Crea un Flow que emite actualizaciones de estado de un sobre.
 * 
 * Útil para interfaces reactivas que necesitan mostrar el progreso en tiempo real.
 * 
 * ## Ejemplo:
 * ```kotlin
 * client.watchDocumentSetStatus(documentSetId)
 *     .takeWhile { it.statusCode != DocumentSetStatusCode.COMPLETED }
 *     .collect { info ->
 *         println("Estado actual: ${info.statusCode}")
 *         updateUI(info)
 *     }
 * ```
 * 
 * @param documentSetId ID del sobre a monitorear
 * @param pollInterval Intervalo entre consultas
 * @return Flow que emite información actualizada del sobre
 */
fun PscClient.watchDocumentSetStatus(
    documentSetId: String,
    pollInterval: Duration = 10.seconds
): Flow<DocumentSetInfo> = flow {
    while (true) {
        val info = documentSets.getDocumentSet(documentSetId)
        emit(info)
        
        // Parar si alcanza un estado final
        if (info.statusCode in listOf(
            DocumentSetStatusCode.COMPLETED,
            DocumentSetStatusCode.CANCELED,
            DocumentSetStatusCode.EXPIRED
        )) {
            break
        }
        
        delay(pollInterval)
    }
}

/**
 * Obtiene todos los sobres filtrados por estado.
 * 
 * ## Ejemplo:
 * ```kotlin
 * val sobresCompletados = client.getDocumentSetsByStatus(DocumentSetStatusCode.COMPLETED)
 * val sobresPendientes = client.getDocumentSetsByStatus(DocumentSetStatusCode.PENDING)
 * ```
 * 
 * @param status Estado por el cual filtrar
 * @return Lista de sobres en el estado especificado
 */
suspend fun PscClient.getDocumentSetsByStatus(status: DocumentSetStatusCode): List<DocumentSetInfo> {
    return documentSets.listDocumentSets().filter { it.statusCode == status }
}

/**
 * Obtiene sobres creados en un rango de fechas.
 * 
 * ## Ejemplo:
 * ```kotlin
 * val hoy = Clock.System.now()
 * val haceUnaSemana = hoy - 7.days
 * 
 * val sobresRecientes = client.getDocumentSetsByDateRange(haceUnaSemana, hoy)
 * ```
 * 
 * @param from Fecha de inicio (inclusive)
 * @param to Fecha de fin (inclusive)
 * @return Lista de sobres creados en el rango especificado
 */
suspend fun PscClient.getDocumentSetsByDateRange(from: Instant, to: Instant): List<DocumentSetInfo> {
    return documentSets.listDocumentSets().filter { info ->
        info.creationDate?.let { creationDate ->
            creationDate >= from && creationDate <= to
        } ?: false
    }
}

/**
 * Verifica si un sobre está listo para descargar.
 * 
 * Un sobre está listo cuando está completado y todos los documentos han sido firmados.
 * 
 * ## Ejemplo:
 * ```kotlin
 * if (client.isDocumentSetReadyForDownload(documentSetId)) {
 *     val signedZip = client.documentSets.downloadSignedDocumentSet(documentSetId)
 *     // Procesar archivo descargado
 * }
 * ```
 * 
 * @param documentSetId ID del sobre a verificar
 * @return true si el sobre está listo para descargar
 */
suspend fun PscClient.isDocumentSetReadyForDownload(documentSetId: String): Boolean {
    val info = documentSets.getDocumentSet(documentSetId)
    return info.statusCode == DocumentSetStatusCode.COMPLETED
}

/**
 * Obtiene un resumen estadístico de todos los sobres del usuario.
 * 
 * ## Ejemplo:
 * ```kotlin
 * val stats = client.getDocumentSetStatistics()
 * println("Total: ${stats.total}")
 * println("Completados: ${stats.completed}")
 * println("Pendientes: ${stats.pending}")
 * ```
 * 
 * @return Estadísticas de sobres
 */
suspend fun PscClient.getDocumentSetStatistics(): DocumentSetStatistics {
    val allSets = documentSets.listDocumentSets()
    
    return DocumentSetStatistics(
        total = allSets.size,
        created = allSets.count { it.statusCode == DocumentSetStatusCode.CREATED },
        pending = allSets.count { it.statusCode == DocumentSetStatusCode.PENDING },
        completed = allSets.count { it.statusCode == DocumentSetStatusCode.COMPLETED },
        canceled = allSets.count { it.statusCode == DocumentSetStatusCode.CANCELED },
        expired = allSets.count { it.statusCode == DocumentSetStatusCode.EXPIRED }
    )
}

/**
 * Estadísticas de sobres de documentos.
 */
data class DocumentSetStatistics(
    val total: Int,
    val created: Int,
    val pending: Int,
    val completed: Int,
    val canceled: Int,
    val expired: Int
) {
    /**
     * Porcentaje de sobres completados.
     */
    val completionRate: Double
        get() = if (total > 0) (completed.toDouble() / total) * 100 else 0.0
    
    /**
     * Sobres activos (no finalizados).
     */
    val active: Int
        get() = created + pending
}

/**
 * Extensiones para DocumentSetInfo que añaden funcionalidades útiles.
 */

/**
 * Verifica si el sobre ha expirado.
 */
val DocumentSetInfo.isExpired: Boolean
    get() = statusCode == DocumentSetStatusCode.EXPIRED || 
            (expirationDate?.let { it < Clock.System.now() } ?: false)

/**
 * Verifica si el sobre está activo (puede ser firmado).
 */
val DocumentSetInfo.isActive: Boolean
    get() = statusCode in listOf(DocumentSetStatusCode.CREATED, DocumentSetStatusCode.PENDING)

/**
 * Verifica si el sobre está finalizado.
 */
val DocumentSetInfo.isFinalized: Boolean
    get() = statusCode in listOf(
        DocumentSetStatusCode.COMPLETED,
        DocumentSetStatusCode.CANCELED,
        DocumentSetStatusCode.EXPIRED
    )

/**
 * Obtiene el progreso de firma como porcentaje.
 */
val DocumentSetInfo.signatureProgress: Double
    get() {
        val totalActions = recipients?.sumOf { it.recipientActions?.size ?: 0 } ?: 0
        if (totalActions == 0) return 0.0
        
        val completedActions = recipients?.sumOf { recipient ->
            recipient.recipientActions?.count { action ->
                action.actionStatus == RecipientActionStatusCode.SIGNED ||
                action.actionStatus == RecipientActionStatusCode.ACCEPTED
            } ?: 0
        } ?: 0
        
        return (completedActions.toDouble() / totalActions) * 100
    }

/**
 * Obtiene los destinatarios pendientes de firma.
 */
val DocumentSetInfo.pendingRecipients: List<RecipientInfo>
    get() = recipients?.filter { recipient ->
        recipient.recipientActions?.any { action ->
            action.actionStatus == RecipientActionStatusCode.PENDING ||
            action.actionStatus == RecipientActionStatusCode.CREATED
        } ?: false
    } ?: emptyList()

/**
 * Obtiene los destinatarios que ya han firmado.
 */
val DocumentSetInfo.completedRecipients: List<RecipientInfo>
    get() = recipients?.filter { recipient ->
        recipient.recipientActions?.any { action ->
            action.actionStatus == RecipientActionStatusCode.SIGNED ||
            action.actionStatus == RecipientActionStatusCode.ACCEPTED
        } ?: false
    } ?: emptyList()