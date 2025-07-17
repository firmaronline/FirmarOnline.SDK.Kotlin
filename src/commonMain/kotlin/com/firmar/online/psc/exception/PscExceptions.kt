package com.firmar.online.psc.exception

/**
 * Excepción base para todas las excepciones del SDK
 */
open class PscException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause)

/**
 * Excepción lanzada cuando hay un error en la API
 */
class PscApiException(
    message: String,
    val statusCode: Int,
    val errorBody: String? = null,
    cause: Throwable? = null
) : PscException(message, cause)

/**
 * Excepción lanzada cuando hay un error de red
 */
class PscNetworkException(
    message: String,
    cause: Throwable? = null
) : PscException(message, cause)

/**
 * Excepción lanzada cuando hay un error de configuración
 */
class PscConfigurationException(
    message: String,
    cause: Throwable? = null
) : PscException(message, cause)

/**
 * Excepción lanzada cuando hay un error de serialización/deserialización
 */
class PscSerializationException(
    message: String,
    cause: Throwable? = null
) : PscException(message, cause)