package com.firmar.online.psc.example

import com.firmar.online.psc.PscClient
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

/**
 * Ejemplo básico de uso del SDK PSC Multiplatform desde Kotlin/JS
 */
fun main() {
    console.log("🚀 PSC SDK Kotlin Multiplatform - Ejemplo JavaScript")
    console.log("==================================================")
    
    val mainScope = MainScope()
    
    mainScope.launch {
        try {
            // Crear cliente
            val client = PscClient.production("tu-api-key")
            console.log("✅ Cliente creado correctamente")
            
            // Aquí iría el código para crear un sobre, similar al ejemplo JavaScript
            
            // Cerrar cliente
            client.close()
            
        } catch (e: Exception) {
            console.error("❌ Error: ${e.message}")
        }
    }
}