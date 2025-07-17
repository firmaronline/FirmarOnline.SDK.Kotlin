package com.firmar.online.psc

import com.firmar.online.psc.config.PscConfig
import io.ktor.client.*
import io.ktor.client.engine.js.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

/**
 * Implementación JavaScript del cliente HTTP usando el motor JS
 */
actual fun createHttpClient(config: PscConfig, json: Json): HttpClient {
    return HttpClient(Js) {
        install(ContentNegotiation) {
            json(json)
        }
        
        install(HttpTimeout) {
            connectTimeoutMillis = config.connectTimeoutMs
            requestTimeoutMillis = config.requestTimeoutMs
        }
        
        install(DefaultRequest) {
            header("User-Agent", "PSC-SDK-Kotlin-Multiplatform/1.0.0 (JS)")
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