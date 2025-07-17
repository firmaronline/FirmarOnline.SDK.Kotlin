package com.firmar.online.psc.java

import com.firmar.online.psc.PscClient
import com.firmar.online.psc.config.PscConfig
import com.firmar.online.psc.model.*
import kotlinx.coroutines.runBlocking
import java.util.concurrent.CompletableFuture
import java.util.function.Function

/**
 * Adaptador Java para PscClient que convierte las funciones suspendidas en CompletableFuture
 * para facilitar su uso desde código Java.
 *
 * Esta clase envuelve un PscClient de Kotlin y expone sus métodos como CompletableFuture
 * para permitir un uso más natural desde Java.
 *
 * ## Ejemplo de uso desde Java:
 * ```java
 * // Crear cliente
 * PscClientJava client = PscClientJava.production("tu-api-key");
 *
 * // Llamar a métodos que devuelven CompletableFuture
 * client.createSimpleDocumentSet(documentSet)
 *     .thenAccept(documentSetId -> {
 *         System.out.println("Documento creado: " + documentSetId);
 *     })
 *     .exceptionally(ex -> {
 *         System.err.println("Error: " + ex.getMessage());
 *         return null;
 *     });
 * ```
 */
class PscClientJava(private val client: PscClient) : AutoCloseable {

    /**
     * Servicio para gestión de sobres de documentos.
     */
    val documentSets = DocumentSetServiceJava(client)

    /**
     * Servicio para gestión de documentos individuales.
     */
    val documents = DocumentServiceJava(client)

    /**
     * Servicio para gestión de dispositivos de usuario.
     */
    val devices = DeviceServiceJava(client)

    /**
     * Cierra el cliente y libera todos los recursos asociados.
     */
    override fun close() {
        client.close()
    }

    companion object {
        /**
         * Crea un cliente configurado desde variables de entorno.
         *
         * @return Cliente PSC configurado desde variables de entorno
         * @throws IllegalArgumentException si no se encuentra PSC_API_KEY
         */
        @JvmStatic
        fun fromEnvironment(): PscClientJava {
            return PscClientJava(PscClient.fromEnvironment())
        }

        /**
         * Crea un cliente preconfigurado para el entorno de sandbox/desarrollo.
         *
         * @param apiKey Tu API key para el entorno de sandbox
         * @return Cliente PSC configurado para sandbox
         */
        @JvmStatic
        fun sandbox(apiKey: String): PscClientJava {
            return PscClientJava(PscClient.sandbox(apiKey))
        }

        /**
         * Crea un cliente preconfigurado para el entorno de producción.
         *
         * @param apiKey Tu API key para el entorno de producción
         * @return Cliente PSC configurado para producción
         */
        @JvmStatic
        fun production(apiKey: String): PscClientJava {
            return PscClientJava(PscClient.production(apiKey))
        }

        /**
         * Crea un cliente con una configuración personalizada.
         *
         * @param config Configuración del cliente
         * @return Cliente PSC configurado
         */
        @JvmStatic
        fun create(config: PscConfig): PscClientJava {
            return PscClientJava(PscClient(config))
        }
    }
}

/**
 * Adaptador Java para DocumentSetService
 */
class DocumentSetServiceJava(private val client: PscClient) {

    /**
     * Crea un sobre de documentos simple.
     *
     * @param documentSet Sobre de documentos a crear
     * @return CompletableFuture con el ID del sobre creado
     */
    fun createSimpleDocumentSet(documentSet: SimpleDocumentSet): CompletableFuture<String> {
        return runAsync { client.documentSets.createSimpleDocumentSet(documentSet) }
    }

    /**
     * Crea un sobre de documentos complejo.
     *
     * @param documentSet Sobre de documentos a crear
     * @return CompletableFuture con el ID del sobre creado
     */
    fun createDocumentSet(documentSet: DocumentSet): CompletableFuture<String> {
        return runAsync { client.documentSets.createDocumentSet(documentSet) }
    }

    /**
     * Obtiene información de un sobre de documentos.
     *
     * @param documentSetId ID del sobre de documentos
     * @return CompletableFuture con la información del sobre
     */
    fun getDocumentSet(documentSetId: String): CompletableFuture<DocumentSetInfo> {
        return runAsync { client.documentSets.getDocumentSet(documentSetId) }
    }

    /**
     * Obtiene el estado de un sobre de documentos.
     *
     * @param documentSetId ID del sobre de documentos
     * @return CompletableFuture con el estado del sobre
     */
    fun getDocumentSetStatus(documentSetId: String): CompletableFuture<Int> {
        return runAsync { client.documentSets.getDocumentSetStatus(documentSetId) }
    }

    /**
     * Obtiene la URL de acceso a un sobre de documentos.
     *
     * @param documentSetId ID del sobre de documentos
     * @return CompletableFuture con la URL del sobre
     */
    fun getDocumentSetUrl(documentSetId: String): CompletableFuture<String> {
        return runAsync { client.documentSets.getDocumentSetUrl(documentSetId) }
    }

    /**
     * Lista los sobres de documentos.
     *
     * @return CompletableFuture con la lista de sobres
     */
    fun listDocumentSets(): CompletableFuture<List<DocumentSetInfo>> {
        return runAsync { client.documentSets.listDocumentSets() }
    }

    /**
     * Cancela un sobre de documentos.
     *
     * @param documentSetId ID del sobre de documentos
     * @return CompletableFuture con el resultado de la operación
     */
    fun cancelDocumentSet(documentSetId: String): CompletableFuture<Unit> {
        return runAsync { client.documentSets.cancelDocumentSet(documentSetId) }
    }

    /**
     * Elimina un sobre de documentos.
     *
     * @param documentSetId ID del sobre de documentos
     * @return CompletableFuture con el resultado de la operación
     */
    fun purgeDocumentSet(documentSetId: String): CompletableFuture<Unit> {
        return runAsync { client.documentSets.purgeDocumentSet(documentSetId) }
    }

    /**
     * Envía un recordatorio a los destinatarios pendientes.
     *
     * @param documentSetId ID del sobre de documentos
     * @return CompletableFuture con el resultado de la operación
     */
    fun sendReminder(documentSetId: String): CompletableFuture<Unit> {
        return runAsync { client.documentSets.sendReminder(documentSetId) }
    }
}

/**
 * Adaptador Java para DocumentService
 */
class DocumentServiceJava(private val client: PscClient) {

    /**
     * Obtiene información de un documento.
     *
     * @param documentSetId ID del sobre de documentos
     * @param documentId ID del documento
     * @return CompletableFuture con la información del documento
     */
    fun getDocument(documentSetId: String, documentId: String): CompletableFuture<DocumentInfo> {
        return runAsync { client.documents.getDocument(documentSetId, documentId) }
    }

    /**
     * Obtiene la lista de documentos de un sobre.
     *
     * @param documentSetId ID del sobre de documentos
     * @return CompletableFuture con la lista de documentos
     */
    fun getDocuments(documentSetId: String): CompletableFuture<List<DocumentInfo>> {
        return runAsync { client.documents.getDocuments(documentSetId) }
    }

    /**
     * Descarga la versión original de un documento.
     *
     * @param documentSetId ID del sobre de documentos
     * @param documentId ID del documento
     * @return CompletableFuture con los bytes del documento
     */
    fun downloadOriginalDocument(documentSetId: String, documentId: String): CompletableFuture<ByteArray> {
        return runAsync { client.documents.downloadOriginalDocument(documentSetId, documentId) }
    }

    /**
     * Descarga un documento firmado en formato binario.
     *
     * @param documentSetId ID del sobre de documentos
     * @param documentId ID del documento
     * @return CompletableFuture con los bytes del documento firmado
     */
    fun downloadSignedDocument(documentSetId: String, documentId: String): CompletableFuture<ByteArray> {
        return runAsync { client.documents.downloadSignedDocument(documentSetId, documentId) }
    }
}

/**
 * Adaptador Java para DeviceService
 */
class DeviceServiceJava(private val client: PscClient) {

    /**
     * Lista los dispositivos del usuario actual.
     *
     * @return CompletableFuture con la lista de dispositivos
     */
    fun listUserDevices(): CompletableFuture<List<UserDevice>> {
        return runAsync { client.devices.listUserDevices() }
    }

    /**
     * Obtiene información de un dispositivo.
     *
     * @param deviceId ID del dispositivo
     * @return CompletableFuture con la información del dispositivo
     */
    fun getDevice(deviceId: String): CompletableFuture<UserDevice> {
        return runAsync { client.devices.getDevice(deviceId) }
    }
}

/**
 * Función auxiliar para ejecutar código suspendido en un CompletableFuture
 */
private fun <T> runAsync(block: suspend () -> T): CompletableFuture<T> {
    val future = CompletableFuture<T>()
    try {
        val result = runBlocking { block() }
        future.complete(result)
    } catch (e: Exception) {
        future.completeExceptionally(e)
    }
    return future
}