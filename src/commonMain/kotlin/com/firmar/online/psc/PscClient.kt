package com.firmar.online.psc

import com.firmar.online.psc.config.PscConfig
import com.firmar.online.psc.service.DeviceService
import com.firmar.online.psc.service.DocumentService
import com.firmar.online.psc.service.DocumentSetService
import io.ktor.client.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.contextual
import kotlinx.datetime.Instant

/**
 * Cliente principal del SDK PSC para Kotlin Multiplatform.
 * 
 * Este cliente proporciona acceso completo a la API de Firmar Online PSC,
 * incluyendo creación de sobres, gestión de documentos y consulta de estados.
 * 
 * ## Características principales:
 * - **Multiplataforma**: Compatible con JVM, JavaScript, iOS y más
 * - **Thread-safe**: Puede ser usado desde múltiples corrutinas
 * - **Configuración flexible**: Soporta múltiples formas de configuración
 * - **Logging opcional**: Control granular del logging HTTP
 * 
 * ## Ejemplo de uso básico:
 * ```kotlin
 * val client = PscClient.production("tu-api-key")
 * 
 * val documentSetId = client.documentSets.createSimpleDocumentSet(documentSet)
 * val info = client.documentSets.getDocumentSet(documentSetId)
 * 
 * client.close() // O usar con 'use' para cierre automático
 * ```
 * 
 * @param config Configuración del cliente PSC
 * @see PscConfig
 * @see DocumentSetService
 * @see DocumentService
 * @see DeviceService
 */
class PscClient(private val config: PscConfig) {
    
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        serializersModule = SerializersModule {
            // Serializadores personalizados
        }
    }
    
    private val httpClient = createHttpClient(config, json)
    
    /**
     * Servicio para gestión de sobres de documentos.
     * 
     * Permite crear, consultar, cancelar y gestionar sobres de documentos
     * para firma electrónica y notificación certificada.
     */
    val documentSets = DocumentSetService(httpClient, config, json)
    
    /**
     * Servicio para gestión de documentos individuales.
     * 
     * Permite consultar información de documentos específicos,
     * descargar documentos originales y firmados.
     */
    val documents = DocumentService(httpClient, config, json)
    
    /**
     * Servicio para gestión de dispositivos de usuario.
     * 
     * Permite consultar dispositivos registrados para firma
     * con certificados digitales.
     */
    val devices = DeviceService(httpClient, config, json)
    
    /**
     * Cierra el cliente y libera todos los recursos asociados.
     * 
     * Es importante llamar a este método cuando el cliente ya no se necesite
     * para evitar memory leaks y liberar conexiones HTTP.
     * 
     * **Nota**: Una vez cerrado, el cliente no puede ser reutilizado.
     */
    fun close() {
        httpClient.close()
    }
    
    companion object {
        /**
         * Crea un cliente preconfigurado para el entorno de sandbox/desarrollo.
         * 
         * Este cliente está configurado para:
         * - URL: https://restapi.firmar.info (sandbox)
         * - Logging habilitado para debugging
         * - Timeouts estándar
         * 
         * **Importante**: Solo usar para desarrollo y testing.
         * 
         * ## Ejemplo:
         * ```kotlin
         * val client = PscClient.sandbox("tu-api-key-sandbox")
         * ```
         * 
         * @param apiKey Tu API key para el entorno de sandbox
         * @return Cliente PSC configurado para sandbox
         */
        fun sandbox(apiKey: String): PscClient {
            return PscClient(PscConfig.sandbox(apiKey))
        }
        
        /**
         * Crea un cliente preconfigurado para el entorno de producción.
         * 
         * Este cliente está configurado para:
         * - URL: https://restapi.firmar.online (producción)
         * - Logging deshabilitado por defecto
         * - Timeouts optimizados para producción
         * 
         * ## Ejemplo:
         * ```kotlin
         * val client = PscClient.production("tu-api-key-produccion")
         * ```
         * 
         * @param apiKey Tu API key para el entorno de producción
         * @return Cliente PSC configurado para producción
         */
        fun production(apiKey: String): PscClient {
            return PscClient(PscConfig.production(apiKey))
        }
    }
}

/**
 * Crea un cliente HTTP configurado para la plataforma específica
 */
expect fun createHttpClient(config: PscConfig, json: Json): HttpClient