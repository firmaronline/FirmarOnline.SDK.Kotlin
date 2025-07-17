package com.firmar.online.psc.example

import com.firmar.online.psc.PscClient
import kotlinx.coroutines.runBlocking

/**
 * Ejemplo básico de uso del SDK PSC Multiplatform desde Kotlin/JVM
 */
fun main() = runBlocking {
    println("🚀 PSC SDK Kotlin Multiplatform - Ejemplo JVM")
    println("=============================================")
    
    try {
        // Crear cliente
        val client = PscClient.production("tu-api-key")
        println("✅ Cliente creado correctamente")
        
        // Aquí iría el código para crear un sobre, similar al ejemplo JavaScript
        
        // Cerrar cliente
        client.close()
        
    } catch (e: Exception) {
        println("❌ Error: ${e.message}")
    }
}