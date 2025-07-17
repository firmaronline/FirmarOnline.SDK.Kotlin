package com.firmar.online.psc.example

import com.firmar.online.psc.PscClient
import kotlinx.coroutines.runBlocking

/**
 * Ejemplo básico de uso del SDK PSC Multiplatform desde iOS
 * 
 * Esta función puede ser expuesta a Swift/Objective-C
 */
fun runPscExample(apiKey: String): String = runBlocking {
    try {
        // Crear cliente
        val client = PscClient.production(apiKey)
        
        // Aquí iría el código para crear un sobre, similar al ejemplo JavaScript
        
        // Cerrar cliente
        client.close()
        
        return@runBlocking "✅ Ejemplo ejecutado correctamente"
    } catch (e: Exception) {
        return@runBlocking "❌ Error: ${e.message}"
    }
}