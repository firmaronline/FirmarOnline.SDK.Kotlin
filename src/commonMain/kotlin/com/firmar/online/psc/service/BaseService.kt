package com.firmar.online.psc.service

import com.firmar.online.psc.config.PscConfig
import com.firmar.online.psc.exception.PscApiException
import com.firmar.online.psc.exception.PscNetworkException
import com.firmar.online.psc.exception.PscSerializationException
import com.firmar.online.psc.model.ApiError
import com.firmar.online.psc.model.ApiResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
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
        
    /**
     * Realiza una petición GET a la API
     * 
     * @param endpoint Endpoint de la API
     * @return Respuesta de la API
     */
    protected suspend inline fun <reified T> get(endpoint: String): T {
        return try {
            val response = httpClient.get("$baseUrl/$endpoint") {
                header("Authorization", authHeader)
            }
            handleResponse(response)
        } catch (e: Exception) {
            when (e) {
                is PscApiException, is PscNetworkException, is PscSerializationException -> throw e
                else -> throw PscNetworkException("Error de red: ${e.message}", e)
            }
        }
    }
    
    /**
     * Realiza una petición POST a la API
     * 
     * @param endpoint Endpoint de la API
     * @param body Cuerpo de la petición
     * @return Respuesta de la API
     */
    protected suspend inline fun <reified T, reified R> post(endpoint: String, body: T): R {
        return try {
            val response = httpClient.post("$baseUrl/$endpoint") {
                header("Authorization", authHeader)
                contentType(ContentType.Application.Json)
                setBody(body)
            }
            handleResponse(response)
        } catch (e: Exception) {
            when (e) {
                is PscApiException, is PscNetworkException, is PscSerializationException -> throw e
                else -> throw PscNetworkException("Error de red: ${e.message}", e)
            }
        }
    }
    
    /**
     * Maneja la respuesta de la API
     * 
     * @param response Respuesta HTTP
     * @return Datos de la respuesta
     */
    protected suspend inline fun <reified T> handleResponse(response: HttpResponse): T {
        return try {
            if (response.status.isSuccess()) {
                // Intentar deserializar como ApiResponse<T>
                try {
                    val apiResponse = response.body<ApiResponse<T>>()
                    if (apiResponse.success) {
                        apiResponse.data ?: throw PscApiException(
                            "Respuesta vacía",
                            response.status.value
                        )
                    } else {
                        val error = apiResponse.error ?: ApiError("unknown", "Error desconocido")
                        throw PscApiException(
                            "Error de API: ${error.message}",
                            response.status.value,
                            error.details
                        )
                    }
                } catch (e: Exception) {
                    // Si no es ApiResponse<T>, intentar deserializar directamente como T
                    response.body<T>()
                }
            } else {
                val errorBody = response.bodyAsText()
                throw PscApiException(
                    "Error HTTP ${response.status.value}: ${response.status.description}",
                    response.status.value,
                    errorBody
                )
            }
        } catch (e: Exception) {
            when (e) {
                is PscApiException -> throw e
                else -> throw PscSerializationException("Error al procesar la respuesta: ${e.message}", e)
            }
        }
    }
}