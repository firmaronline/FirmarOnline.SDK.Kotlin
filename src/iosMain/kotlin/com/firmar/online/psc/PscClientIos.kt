package com.firmar.online.psc

import com.firmar.online.psc.config.PscConfig
import io.ktor.client.*
import io.ktor.client.engine.darwin.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

/**
 * Implementación iOS del cliente HTTP usando el motor Darwin
 */
actual fun createHttpClient(config: PscConfig, json: Json): HttpClient {
    return HttpClient(Darwin) {
        install(ContentNegotiation) {
            json(json)
        }
        
        install(HttpTimeout) {
            connectTimeoutMillis = config.connectTimeoutMs
            requestTimeoutMillis = config.requestTimeoutMs
        }
        
        install(DefaultRequest) {
            header("User-Agent", "PSC-SDK-Kotlin-Multiplatform/1.0.0 (iOS)")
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