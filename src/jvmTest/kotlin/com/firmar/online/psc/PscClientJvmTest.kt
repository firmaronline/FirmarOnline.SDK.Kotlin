package com.firmar.online.psc

import com.firmar.online.psc.config.PscConfig
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class PscClientJvmTest {
    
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
    fun testPscClientJvm() {
        // Crear cliente PSC
        val client = PscClient.production("test-api-key")
        
        // Verificar que el cliente se creó correctamente
        assertNotNull(client)
        assertNotNull(client.documentSets)
        assertNotNull(client.documents)
        assertNotNull(client.devices)
        
        // Crear cliente JVM
        val jvmClient = PscClientJvm(client)
        
        // Verificar que el cliente JVM se creó correctamente
        assertNotNull(jvmClient)
        
        // Cerrar cliente
        jvmClient.close()
    }
    
    @Test
    fun testEnvironmentVariables() {
        // Guardar variables de entorno originales
        val originalApiKey = System.getenv("PSC_API_KEY")
        val originalBaseUrl = System.getenv("PSC_BASE_URL")
        
        try {
            // Establecer variables de entorno para la prueba
            System.setProperty("PSC_API_KEY", "test-api-key")
            System.setProperty("PSC_BASE_URL", "https://api.example.com")
            
            // Crear cliente desde variables de entorno
            val config = com.firmar.online.psc.config.PscConfigPlatform.fromEnvironment()
            
            // Verificar configuración
            assertEquals("test-api-key", config.apiKey)
            assertEquals("https://api.example.com", config.baseUrl)
            
        } finally {
            // Restaurar variables de entorno originales
            if (originalApiKey != null) {
                System.setProperty("PSC_API_KEY", originalApiKey)
            } else {
                System.clearProperty("PSC_API_KEY")
            }
            
            if (originalBaseUrl != null) {
                System.setProperty("PSC_BASE_URL", originalBaseUrl)
            } else {
                System.clearProperty("PSC_BASE_URL")
            }
        }
    }
}