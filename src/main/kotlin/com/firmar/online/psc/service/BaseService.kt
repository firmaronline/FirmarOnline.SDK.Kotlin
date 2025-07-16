package com.firmar.online.psc.service

import com.firmar.online.psc.config.PscConfig
import com.firmar.online.psc.exception.PscApiException
import com.firmar.online.psc.exception.PscNetworkException
import com.firmar.online.psc.exception.PscSerializationException
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/**
 * Servicio base con funcionalidades comunes
 */
abstract class BaseService(
    protected val httpClient: HttpClient,
    protected val config: PscConfig,
    protected val json: Json
) {
    
    /**
     * Ejecuta una petición HTTP GET
     */
    protected suspend inline fun <reified T> get(endpoint: String): T {
        return executeRequest {
            get(buildUrl(endpoint)) {
                setupRequest()
            }
        }
    }
    
    /**
     * Ejecuta una petición HTTP POST
     */
    protected suspend inline fun <reified T> post(endpoint: String, body: Any? = null): T {
        return executeRequest {
            post(buildUrl(endpoint)) {
                setupRequest()
                if (body != null) {
                    contentType(ContentType.Application.Json)
                    setBody(body)
                }
            }
        }
    }
    
    /**
     * Ejecuta una petición HTTP PUT
     */
    protected suspend inline fun <reified T> put(endpoint: String, body: Any? = null): T {
        return executeRequest {
            put(buildUrl(endpoint)) {
                setupRequest()
                if (body != null) {
                    contentType(ContentType.Application.Json)
                    setBody(body)
                }
            }
        }
    }
    
    /**
     * Ejecuta una petición HTTP DELETE
     */
    protected suspend inline fun <reified T> delete(endpoint: String): T {
        return executeRequest {
            delete(buildUrl(endpoint)) {
                setupRequest()
            }
        }
    }
    
    /**
     * Descarga contenido binario
     */
    protected suspend fun downloadBytes(endpoint: String): ByteArray {
        return try {
            httpClient.get(buildUrl(endpoint)) {
                setupRequest()
            }.body()
        } catch (e: Exception) {
            throw PscNetworkException("Error downloading content from $endpoint", e)
        }
    }
    
    /**
     * Ejecuta una petición HTTP y maneja errores
     */
    protected suspend inline fun <reified T> executeRequest(
        crossinline request: suspend HttpClient.() -> HttpResponse
    ): T {
        return try {
            val response = httpClient.request()
            
            if (response.status.isSuccess()) {
                if (T::class == Unit::class) {
                    Unit as T
                } else {
                    response.body<T>()
                }
            } else {
                val errorBody = try {
                    response.bodyAsText()
                } catch (e: Exception) {
                    "Unable to read error response"
                }
                
                throw PscApiException(
                    message = "Request failed: ${response.status}",
                    statusCode = response.status.value,
                    errorBody = errorBody
                )
            }
        } catch (e: PscApiException) {
            throw e
        } catch (e: SerializationException) {
            throw PscSerializationException("Failed to serialize/deserialize response", e)
        } catch (e: Exception) {
            throw PscNetworkException("Network request failed", e)
        }
    }
    
    /**
     * Construye la URL completa
     */
    protected fun buildUrl(endpoint: String): String {
        val baseUrl = config.baseUrl.trimEnd('/')
        val cleanEndpoint = endpoint.trimStart('/')
        return "$baseUrl/$cleanEndpoint"
    }
    
    /**
     * Configura headers comunes para las peticiones
     */
    protected fun HttpRequestBuilder.setupRequest() {
        header("Authorization", config.authorizationHeader)
        header("User-Agent", "PSC-SDK-Kotlin/1.0.0")
        header("Accept", "application/json")
    }
}