package com.firmar.online.psc.config

/**
 * Extensiones específicas de JVM para PscConfig
 */
actual object PscConfigPlatform {
    /**
     * Configuración desde variables de entorno
     */
    fun fromEnvironment(): PscConfig {
        val apiKey = System.getenv("PSC_API_KEY")
        val bearerToken = System.getenv("PSC_BEARER_TOKEN")
        val baseUrl = System.getenv("PSC_BASE_URL") ?: "https://restapi.firmar.online"
        val enableLogging = System.getenv("PSC_ENABLE_LOGGING")?.equals("true", ignoreCase = true) ?: false
        val connectTimeoutMs = System.getenv("PSC_CONNECT_TIMEOUT_MS")?.toLongOrNull() ?: 30_000
        val requestTimeoutMs = System.getenv("PSC_REQUEST_TIMEOUT_MS")?.toLongOrNull() ?: 60_000
        
        return PscConfig(
            baseUrl = baseUrl,
            apiKey = apiKey,
            bearerToken = bearerToken,
            enableLogging = enableLogging,
            connectTimeoutMs = connectTimeoutMs,
            requestTimeoutMs = requestTimeoutMs
        )
    }
}