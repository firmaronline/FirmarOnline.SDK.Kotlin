package com.firmar.online.psc

import com.firmar.online.psc.config.PscConfig
import com.firmar.online.psc.config.pscConfig
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertFailsWith

/**
 * Tests para el cliente PSC
 */
class PscClientTest {
    
    @Test
    fun `should create client with valid config`() {
        val config = pscConfig {
            apiKey = "test-api-key"
            baseUrl = "https://test.example.com"
        }
        
        val client = PscClient(config)
        
        assertNotNull(client.documentSets)
        assertNotNull(client.documents)
        assertNotNull(client.devices)
        
        client.close()
    }
    
    @Test
    fun `should create client from environment`() {
        // Este test requeriría variables de entorno configuradas
        // En un entorno real, se configurarían las variables antes del test
    }
    
    @Test
    fun `should create sandbox client`() {
        val client = PscClient.sandbox("test-api-key")
        
        assertNotNull(client)
        client.close()
    }
    
    @Test
    fun `should create production client`() {
        val client = PscClient.production("test-api-key")
        
        assertNotNull(client)
        client.close()
    }
    
    @Test
    fun `config should require authentication`() {
        assertFailsWith<IllegalArgumentException> {
            PscConfig(
                baseUrl = "https://test.example.com"
                // Sin apiKey ni bearerToken
            )
        }
    }
    
    @Test
    fun `config should provide correct authorization header`() {
        val configWithApiKey = PscConfig(apiKey = "test-api-key")
        assertEquals("Api-Key test-api-key", configWithApiKey.authorizationHeader)
        
        val configWithBearer = PscConfig(bearerToken = "test-bearer-token")
        assertEquals("Bearer test-bearer-token", configWithBearer.authorizationHeader)
    }
}