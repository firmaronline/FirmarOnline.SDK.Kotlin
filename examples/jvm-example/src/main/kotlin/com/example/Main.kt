package com.example

import com.firmar.online.psc.PscClient
import kotlinx.coroutines.runBlocking

fun main() = runBlocking {
    println("=== PSC SDK Kotlin Multiplatform - JVM Example ===")
    
    // Crear cliente PSC
    val client = PscClient.sandbox("your-api-key")
    println("Cliente creado correctamente")
    
    try {
        // Crear un sobre simple (simulado)
        val documentSetId = client.documentSets.createSimpleDocumentSet(Any())
        println("Sobre creado con ID: $documentSetId")
        
        // Obtener información del sobre
        val info = client.documentSets.getDocumentSet(documentSetId)
        println("Información del sobre obtenida")
        
    } catch (e: Exception) {
        println("Error: ${e.message}")
    } finally {
        // Cerrar cliente
        client.close()
        println("Cliente cerrado")
    }
}