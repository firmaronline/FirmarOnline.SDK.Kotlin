package com.firmar.online.psc.example

import com.firmar.online.psc.PscClient
import com.firmar.online.psc.config.pscConfig
import com.firmar.online.psc.dsl.simpleDocumentSet
import com.firmar.online.psc.exception.PscException
import com.firmar.online.psc.model.RecipientActionType
import com.firmar.online.psc.model.RecipientAuthenticationType
import com.firmar.online.psc.util.FileUtils
import kotlinx.coroutines.runBlocking
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Ejemplo de uso del SDK PSC para Kotlin
 */
fun main() = runBlocking {
    try {
        // Configuración del cliente usando DSL
        val config = pscConfig {
            apiKey = "7715b86c-14ac-4118-a91a-58b13f422e39" // ⚠️ Solo para debugging
            baseUrl = "https://restapi.firmar.online"
            enableLogging = true
        }
        
        // Crear cliente
        val client = PscClient(config)
        
        println("🚀 Conectando a: ${config.baseUrl}")
        
        // Ejemplo 1: Crear un sobre simple usando DSL
        val documentSetId = createSimpleDocumentSetWithDsl(client)
        
        // Ejemplo 2: Obtener información del sobre creado
        if (documentSetId != null) {
            println("\n--- 📋 Obteniendo información del sobre ---")
            getDocumentSetInfo(client, documentSetId)
        }
        
        // Cerrar cliente
        client.close()
        
    } catch (e: PscException) {
        println("❌ Error en la API: ${e.message}")
        e.printStackTrace()
    }
}

/**
 * Crear un sobre simple usando DSL
 */
private suspend fun createSimpleDocumentSetWithDsl(client: PscClient): String? {
    return try {
        // Generar nombre con timestamp
        val timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        val documentSetName = "Mi Primer Sobre Kotlin - $timestamp"
        
        println("📄 Creando sobre: $documentSetName")
        
        // Crear sobre usando DSL fluido
        val documentSet = simpleDocumentSet {
            this.documentSetName = documentSetName
            description = "Ejemplo de sobre de firma creado con Kotlin SDK el $timestamp"
            senderName = "Mi Empresa Kotlin"
            senderMail = "empresa@example.com"
            expirationDaysTimeout = 30
            ltv = false
            
            // Configurar documento
            document {
                name = "Contrato.pdf"
                b64PDFContent = createSamplePdfBase64()
            }
            
            // Configurar destinatario
            recipient {
                name = "Santiago Castaño"
                email = "santiago.castano@edatalia.com"
                actionType = RecipientActionType.BIO_SIGNATURE
                authType = RecipientAuthenticationType.BASIC
                
                // Configurar widget de firma
                widget {
                    page = 1
                    position(x = 100, y = 200)
                    size(width = 200, height = 50)
                    textLine("Firmado digitalmente", fontSize = 8)
                }
            }
        }
        
        // Enviar a la API
        val documentSetId = client.documentSets.createSimpleDocumentSet(documentSet)
        
        println("✅ Sobre creado con ID: $documentSetId")
        documentSetId
        
    } catch (e: Exception) {
        println("❌ Error al crear sobre: ${e.message}")
        null
    }
}

/**
 * Obtener información de un sobre
 */
private suspend fun getDocumentSetInfo(client: PscClient, documentSetId: String) {
    try {
        val info = client.documentSets.getDocumentSet(documentSetId)
        
        println("📋 Información del sobre:")
        println("  - ID: ${info.documentSetId}")
        println("  - Nombre: ${info.documentSetName}")
        println("  - Estado: ${info.status} (${info.statusCode})")
        println("  - Fecha creación: ${info.creationDate}")
        println("  - Fecha expiración: ${info.expirationDate}")
        println("  - Remitente: ${info.senderName} (${info.senderMail})")
        
        info.recipients?.let { recipients ->
            println("👥 Destinatarios:")
            recipients.forEach { recipient ->
                println("    - ${recipient.name} (${recipient.email})")
                recipient.recipientActions?.forEach { action ->
                    println("      └─ Acción: ${action.actionType} - Estado: ${action.actionStatus}")
                }
            }
        }
        
        info.documents?.let { documents ->
            println("📄 Documentos:")
            documents.forEach { document ->
                println("    - ${document.name} (${document.pages} páginas)")
            }
        }
        
    } catch (e: Exception) {
        println("❌ Error al obtener información del sobre: ${e.message}")
    }
}

/**
 * Crear un PDF de ejemplo en base64
 */
private fun createSamplePdfBase64(): String {
    // PDF mínimo válido con contenido de ejemplo
    val pdfContent = """
        %PDF-1.4
        1 0 obj
        <<
        /Type /Catalog
        /Pages 2 0 R
        >>
        endobj
        
        2 0 obj
        <<
        /Type /Pages
        /Kids [3 0 R]
        /Count 1
        >>
        endobj
        
        3 0 obj
        <<
        /Type /Page
        /Parent 2 0 R
        /MediaBox [0 0 612 792]
        /Contents 4 0 R
        /Resources <<
        /Font <<
        /F1 5 0 R
        >>
        >>
        >>
        endobj
        
        4 0 obj
        <<
        /Length 44
        >>
        stream
        BT
        /F1 12 Tf
        100 700 Td
        (Documento de ejemplo para firma) Tj
        ET
        endstream
        endobj
        
        5 0 obj
        <<
        /Type /Font
        /Subtype /Type1
        /BaseFont /Helvetica
        >>
        endobj
        
        xref
        0 6
        0000000000 65535 f 
        0000000009 00000 n 
        0000000058 00000 n 
        0000000115 00000 n 
        0000000274 00000 n 
        0000000369 00000 n 
        trailer
        <<
        /Size 6
        /Root 1 0 R
        >>
        startxref
        466
        %%EOF
    """.trimIndent()
    
    return FileUtils.bytesToBase64(pdfContent.toByteArray())
}

/**
 * Ejemplo alternativo usando configuración tradicional
 */
private suspend fun createSimpleDocumentSetTraditional(client: PscClient): String? {
    return try {
        // Crear sobre de forma tradicional (sin DSL)
        val documentSet = com.firmar.online.psc.model.SimpleDocumentSet(
            documentSetName = "Sobre Tradicional",
            senderMail = "empresa@example.com",
            document = com.firmar.online.psc.model.DocumentContent(
                name = "documento.pdf",
                b64PDFContent = createSamplePdfBase64()
            ),
            recipient = com.firmar.online.psc.model.SingleDocumentRecipient(
                name = "Juan Pérez",
                email = "juan@example.com",
                actionType = RecipientActionType.BIO_SIGNATURE
            )
        )
        
        client.documentSets.createSimpleDocumentSet(documentSet)
        
    } catch (e: Exception) {
        println("❌ Error: ${e.message}")
        null
    }
}