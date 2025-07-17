package com.firmar.online.psc.service

import com.firmar.online.psc.config.PscConfig
import com.firmar.online.psc.exception.PscApiException
import io.ktor.client.*
import io.ktor.client.engine.mock.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class BaseServiceTest {
    
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }
    
    @Serializable
    data class TestResponse(val message: String)
    
    @Serializable
    data class ApiSuccessResponse(val success: Boolean, val data: TestResponse)
    
    @Serializable
    data class ApiErrorResponse(val success: Boolean, val error: ErrorDetails)
    
    @Serializable
    data class ErrorDetails(val code: String, val message: String)
    
    class TestService(httpClient: HttpClient, config: PscConfig, json: Json) : BaseService(httpClient, config, json) {
        suspend fun testGet(endpoint: String): TestResponse {
            return get(endpoint)
        }
        
        suspend fun testPost(endpoint: String, body: String): TestResponse {
            return post(endpoint, body)
        }
    }
    
    @Test
    fun testSuccessfulGetRequest() = runTest {
        // Configurar cliente mock
        val mockEngine = MockEngine { request ->
            assertEquals("https://api.example.com/test", request.url.toString())
            assertEquals("Api-Key test-api-key", request.headers["Authorization"])
            
            respond(
                content = """{"success":true,"data":{"message":"Test successful"}}""",
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }
        
        val httpClient = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(json)
            }
        }
        
        val config = PscConfig(
            baseUrl = "https://api.example.com",
            apiKey = "test-api-key"
        )
        
        val service = TestService(httpClient, config, json)
        
        // Ejecutar la prueba
        val response = service.testGet("test")
        
        // Verificar resultado
        assertEquals("Test successful", response.message)
    }
    
    @Test
    fun testApiErrorResponse() = runTest {
        // Configurar cliente mock
        val mockEngine = MockEngine { request ->
            respond(
                content = """{"success":false,"error":{"code":"INVALID_REQUEST","message":"Invalid request"}}""",
                status = HttpStatusCode.BadRequest,
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }
        
        val httpClient = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(json)
            }
        }
        
        val config = PscConfig(
            baseUrl = "https://api.example.com",
            apiKey = "test-api-key"
        )
        
        val service = TestService(httpClient, config, json)
        
        // Ejecutar la prueba y verificar que lanza la excepción correcta
        val exception = assertFailsWith<PscApiException> {
            service.testGet("test")
        }
        
        // Verificar detalles de la excepción
        assertEquals(400, exception.statusCode)
        assertEquals("Error HTTP 400: Bad Request", exception.message)
    }
}