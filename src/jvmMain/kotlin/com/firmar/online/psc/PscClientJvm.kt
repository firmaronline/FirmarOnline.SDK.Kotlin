package com.firmar.online.psc

import com.firmar.online.psc.config.PscConfig
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

/**
 * Implementación JVM del cliente HTTP usando el motor CIO
 */
actual fun createHttpClient(config: PscConfig, json: Json): HttpClient {
    return HttpClient(CIO) {
        install(ContentNegotiation) {
            json(json)
        }
        
        install(HttpTimeout) {
            connectTimeoutMillis = config.connectTimeoutMs
            requestTimeoutMillis = config.requestTimeoutMs
        }
        
        install(DefaultRequest) {
            header("User-Agent", "PSC-SDK-Kotlin-Multiplatform/1.0.0 (JVM)")
        }
        
        if (config.enableLogging) {
            install(Logging) {
                logger = Logger.DEFAULT
                level = LogLevel.INFO
            }
        }
        
        expectSuccess = false // Manejamos errores manualmente
    }
}

/**
 * Extensión JVM para PscClient que implementa AutoCloseable
 */
class PscClientJvm(private val client: PscClient) : AutoCloseable {
    override fun close() {
        client.close()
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
         * @return Cliente PSC configurado desde variables de entorno
         * @throws IllegalArgumentException si no se encuentra PSC_API_KEY
         */
        @JvmStatic
        fun fromEnvironment(): PscClientJvm {
            val config = com.firmar.online.psc.config.PscConfigPlatform.fromEnvironment()
            return PscClientJvm(PscClient(config))
        }
    }
}