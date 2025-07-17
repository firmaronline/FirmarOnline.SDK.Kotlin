package com.firmar.online.psc.service

import com.firmar.online.psc.config.PscConfig
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Pruebas básicas para BaseService
 */
class BaseServiceTest {
    
    @Test
    fun testBasicFunctionality() {
        // Prueba simple para verificar que la clase compila
        val config = PscConfig(
            baseUrl = "https://api.example.com",
            apiKey = "test-api-key"
        )
        
        // Verificar que la configuración se crea correctamente
        assertEquals("https://api.example.com", config.baseUrl)
        assertEquals("test-api-key", config.apiKey)
        assertEquals("Api-Key test-api-key", config.authorizationHeader)
    }
}