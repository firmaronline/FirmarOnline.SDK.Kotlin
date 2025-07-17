package com.firmar.online.psc

import com.firmar.online.psc.config.PscConfig
import com.firmar.online.psc.service.DeviceService
import com.firmar.online.psc.service.DocumentService
import com.firmar.online.psc.service.DocumentSetService
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.contextual
import kotlinx.datetime.Instant
import com.firmar.online.psc.serialization.CustomInstantSerializer
import kotlin.time.Duration.Companion.milliseconds

/**
 * Cliente principal del SDK PSC para Kotlin.
 * 
 * Este cliente proporciona acceso completo a la API de Firmar Online PSC,
 * incluyendo creación de sobres, gestión de documentos y consulta de estados.
 * 
 * ## Características principales:
 * - **Thread-safe**: Puede ser usado desde múltiples corrutinas
 * - **Auto-closeable**: Implementa AutoCloseable para gestión automática de recursos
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
 * ## Uso con gestión automática de recursos:
 * ```kotlin
 * PscClient.production("api-key").use { client ->
 *     // Operaciones con el cliente
 *     val result = client.documentSets.createSimpleDocumentSet(documentSet)
 * } // Cliente se cierra automáticamente
 * ```
 * 
 * @param config Configuración del cliente PSC
 * @see PscConfig
 * @see DocumentSetService
 * @see DocumentService
 * @see DeviceService
 */
class PscClient(private val config: PscConfig) : AutoCloseable {
    
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        serializersModule = SerializersModule {
            contextual(Instant::class, CustomInstantSerializer)
        }
    }
    
    private val httpClient = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(json)
        }
        
        install(HttpTimeout) {
            connectTimeoutMillis = config.connectTimeoutMs
            requestTimeoutMillis = config.requestTimeoutMs
        }
        
        install(DefaultRequest) {
            header("User-Agent", "PSC-SDK-Kotlin/1.0.0")
        }
        
        if (config.enableLogging) {
            install(Logging) {
                logger = Logger.DEFAULT
                level = LogLevel.INFO
            }
        }
        
        expectSuccess = false // Manejamos errores manualmente
    }
    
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
     * 
     * ## Ejemplo con uso automático:
     * ```kotlin
     * PscClient.production("api-key").use { client ->
     *     // Usar el cliente
     * } // Se cierra automáticamente
     * ```
     */
    override fun close() {
        httpClient.close()
    }
    
    companion object {
        /**
         * Crea un cliente configurado desde variables de entorno.
         * 
         * Variables de entorno requeridas:
         * - `PSC_API_KEY`: Tu API key de Firmar Online
         * - `PSC_BASE_URL`: URL base de la API (opcional, por defecto producción)
         * - `PSC_ENABLE_LOGGING`: Habilitar logging HTTP (opcional, por defecto false)
         * - `PSC_CONNECT_TIMEOUT_MS`: Timeout de conexión en ms (opcional, por defecto 30000)
         * - `PSC_REQUEST_TIMEOUT_MS`: Timeout de request en ms (opcional, por defecto 60000)
         * 
         * ## Ejemplo:
         * ```bash
         * export PSC_API_KEY="tu-api-key"
         * export PSC_BASE_URL="https://restapi.firmar.online"
         * export PSC_ENABLE_LOGGING="true"
         * ```
         * 
         * ```kotlin
         * val client = PscClient.fromEnvironment()
         * ```
         * 
         * @return Cliente PSC configurado desde variables de entorno
         * @throws IllegalArgumentException si no se encuentra PSC_API_KEY
         */
        @JvmStatic
        fun fromEnvironment(): PscClient {
            return PscClient(PscConfig.fromEnvironment())
        }
        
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
        @JvmStatic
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
        @JvmStatic
        fun production(apiKey: String): PscClient {
            return PscClient(PscConfig.production(apiKey))
        }
    }
}