package com.firmar.online.psc.service

import com.firmar.online.psc.config.PscConfig
import io.ktor.client.*
import kotlinx.serialization.json.Json

/**
 * Clase base para todos los servicios del SDK
 */
abstract class BaseService(
    protected val httpClient: HttpClient,
    protected val config: PscConfig,
    protected val json: Json
) {
    protected val baseUrl: String
        get() = config.baseUrl
        
    protected val authHeader: String
        get() = config.authorizationHeader
}