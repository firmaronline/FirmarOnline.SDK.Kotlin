package com.firmar.online.psc.config

/**
 * Configuración del cliente PSC
 */
data class PscConfig(
    val baseUrl: String = "https://restapi.firmar.online",
    val apiKey: String? = null,
    val bearerToken: String? = null,
    val connectTimeoutMs: Long = 30_000,
    val requestTimeoutMs: Long = 60_000,
    val enableLogging: Boolean = false
) {
    init {
        require(apiKey != null || bearerToken != null) {
            "Debe proporcionar un API Key o Bearer Token"
        }
    }
    
    val authorizationHeader: String
        get() = when {
            bearerToken != null -> "Bearer $bearerToken"
            apiKey != null -> "Api-Key $apiKey"
            else -> throw IllegalStateException("No hay credenciales configuradas")
        }
    
    companion object {
        /**
         * Configuración desde variables de entorno
         */
        @JvmStatic
        fun fromEnvironment(): PscConfig {
            val apiKey = System.getenv("PSC_API_KEY")
            val bearerToken = System.getenv("PSC_BEARER_TOKEN")
            val baseUrl = System.getenv("PSC_BASE_URL") ?: "https://restapi.firmar.online"
            
            return PscConfig(
                baseUrl = baseUrl,
                apiKey = apiKey,
                bearerToken = bearerToken
            )
        }
        
        /**
         * Configuración para desarrollo/sandbox
         */
        @JvmStatic
        fun sandbox(apiKey: String): PscConfig = PscConfig(
            baseUrl = "https://restapi.firmar.info",
            apiKey = apiKey,
            enableLogging = true
        )
        
        /**
         * Configuración para producción
         */
        @JvmStatic
        fun production(apiKey: String): PscConfig = PscConfig(
            baseUrl = "https://restapi.firmar.online",
            apiKey = apiKey
        )
    }
}

/**
 * DSL para crear configuración
 */
fun pscConfig(block: PscConfigBuilder.() -> Unit): PscConfig {
    return PscConfigBuilder().apply(block).build()
}

class PscConfigBuilder {
    var baseUrl: String = "https://restapi.firmar.online"
    var apiKey: String? = null
    var bearerToken: String? = null
    var connectTimeoutMs: Long = 30_000
    var requestTimeoutMs: Long = 60_000
    var enableLogging: Boolean = false
    
    fun build(): PscConfig = PscConfig(
        baseUrl = baseUrl,
        apiKey = apiKey,
        bearerToken = bearerToken,
        connectTimeoutMs = connectTimeoutMs,
        requestTimeoutMs = requestTimeoutMs,
        enableLogging = enableLogging
    )
}