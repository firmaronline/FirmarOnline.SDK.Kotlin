package com.firmar.online.psc.exception

/**
 * Excepción base para errores del SDK PSC
 */
sealed class PscException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause)

/**
 * Excepción para errores de la API
 */
class PscApiException(
    message: String,
    val statusCode: Int? = null,
    val errorBody: String? = null,
    cause: Throwable? = null
) : PscException(message, cause) {
    
    override val message: String
        get() = buildString {
            append(super.message)
            statusCode?.let { append(" (HTTP $it)") }
            errorBody?.let { append("\nError details: $it") }
        }
}

/**
 * Excepción para errores de configuración
 */
class PscConfigurationException(
    message: String,
    cause: Throwable? = null
) : PscException(message, cause)

/**
 * Excepción para errores de serialización
 */
class PscSerializationException(
    message: String,
    cause: Throwable? = null
) : PscException(message, cause)

/**
 * Excepción para errores de red
 */
class PscNetworkException(
    message: String,
    cause: Throwable? = null
) : PscException(message, cause)