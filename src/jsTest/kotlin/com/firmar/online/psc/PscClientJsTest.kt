package com.firmar.online.psc

import com.firmar.online.psc.config.PscConfig
import kotlin.test.Test
import kotlin.test.assertNotNull

class PscClientJsTest {
    
    @Test
    fun testCreateHttpClient() {
        // Crear configuración
        val config = PscConfig(
            baseUrl = "https://api.example.com",
            apiKey = "test-api-key"
        )
        
        // Crear cliente HTTP
        val json = kotlinx.serialization.json.Json { 
            ignoreUnknownKeys = true 
            isLenient = true
        }
        val httpClient = createHttpClient(config, json)
        
        // Verificar que el cliente se creó correctamente
        assertNotNull(httpClient)
        
        // Cerrar cliente
        httpClient.close()
    }
    
    @Test
    fun testPscClient() {
        // Crear cliente PSC
        val client = PscClient.production("test-api-key")
        
        // Verificar que el cliente se creó correctamente
        assertNotNull(client)
        assertNotNull(client.documentSets)
        assertNotNull(client.documents)
        assertNotNull(client.devices)
        
        // Cerrar cliente
        client.close()
    }
}