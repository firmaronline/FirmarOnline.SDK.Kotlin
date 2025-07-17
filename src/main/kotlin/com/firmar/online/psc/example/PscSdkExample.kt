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
    // PDF válido proporcionado
    return "JVBERi0xLjMNCiXi48/TDQoNCjEgMCBvYmoNCjw8DQovVHlwZSAvQ2F0YWxvZw0KL091dGxpbmVzIDIgMCBSDQovUGFnZXMgMyAwIFINCj4+DQplbmRvYmoNCg0KMiAwIG9iag0KPDwNCi9UeXBlIC9PdXRsaW5lcw0KL0NvdW50IDANCj4+DQplbmRvYmoNCg0KMyAwIG9iag0KPDwNCi9UeXBlIC9QYWdlcw0KL0NvdW50IDINCi9LaWRzIFsgNCAwIFIgNiAwIFIgXSANCj4+DQplbmRvYmoNCg0KNCAwIG9iag0KPDwNCi9UeXBlIC9QYWdlDQovUGFyZW50IDMgMCBSDQovUmVzb3VyY2VzIDw8DQovRm9udCA8PA0KL0YxIDkgMCBSIA0KPj4NCi9Qcm9jU2V0IDggMCBSDQo+Pg0KL01lZGlhQm94IFswIDAgNjEyLjAwMDAgNzkyLjAwMDBdDQovQ29udGVudHMgNSAwIFINCj4+DQplbmRvYmoNCg0KNSAwIG9iag0KPDwgL0xlbmd0aCAxMDc0ID4+DQpzdHJlYW0NCjIgSg0KQlQNCjAgMCAwIHJnDQovRjEgMDAyNyBUZg0KNTcuMzc1MCA3MjIuMjgwMCBUZA0KKCBBIFNpbXBsZSBQREYgRmlsZSApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY4OC42MDgwIFRkDQooIFRoaXMgaXMgYSBzbWFsbCBkZW1vbnN0cmF0aW9uIC5wZGYgZmlsZSAtICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNjY0LjcwNDAgVGQNCigganVzdCBmb3IgdXNlIGluIHRoZSBWaXJ0dWFsIE1lY2hhbmljcyB0dXRvcmlhbHMuIE1vcmUgdGV4dC4gQW5kIG1vcmUgKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA2NTIuNzUyMCBUZA0KKCB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDYyOC44NDgwIFRkDQooIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNjE2Ljg5NjAgVGQNCiggdGV4dC4gQW5kIG1vcmUgdGV4dC4gQm9yaW5nLCB6enp6ei4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNjA0Ljk0NDAgVGQNCiggbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDU5Mi45OTIwIFRkDQooIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlIHRleHQuICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNTY5LjA4ODAgVGQNCiggQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA1NTcuMTM2MCBUZA0KKCB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBFdmVuIG1vcmUuIENvbnRpbnVlZCBvbiBwYWdlIDIgLi4uKSBUag0KRVQNCmVuZHN0cmVhbQ0KZW5kb2JqDQoNCjYgMCBvYmoNCjw8DQovVHlwZSAvUGFnZQ0KL1BhcmVudCAzIDAgUg0KL1Jlc291cmNlcyA8PA0KL0ZvbnQgPDwNCi9GMSA5IDAgUiANCj4+DQovUHJvY1NldCA4IDAgUg0KPj4NCi9NZWRpYUJveCBbMCAwIDYxMi4wMDAwIDc5Mi4wMDAwXQ0KL0NvbnRlbnRzIDcgMCBSDQo+Pg0KZW5kb2JqDQoNCjcgMCBvYmoNCjw8IC9MZW5ndGggNjc2ID4+DQpzdHJlYW0NCjIgSg0KQlQNCjAgMCAwIHJnDQovRjEgMDAyNyBUZg0KNTcuMzc1MCA3MjIuMjgwMCBUZA0KKCBTaW1wbGUgUERGIEZpbGUgMiApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY4OC42MDgwIFRkDQooIC4uLmNvbnRpbnVlZCBmcm9tIHBhZ2UgMS4gWWV0IG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA2NzYuNjU2MCBUZA0KKCBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY2NC43MDQwIFRkDQooIHRleHQuIE9oLCBob3cgYm9yaW5nIHR5cGluZyB0aGlzIHN0dWZmLiBCdXQgbm90IGFzIGJvcmluZyBhcyB3YXRjaGluZyApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY1Mi43NTIwIFRkDQooIHBhaW50IGRyeS4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA2NDAuODAwMCBUZA0KKCBCb3JpbmcuICBNb3JlLCBhIGxpdHRsZSBtb3JlIHRleHQuIFRoZSBlbmQsIGFuZCBqdXN0IGFzIHdlbGwuICkgVGoNCkVUDQplbmRzdHJlYW0NCmVuZG9iag0KDQo4IDAgb2JqDQpbL1BERiAvVGV4dF0NCmVuZG9iag0KDQo5IDAgb2JqDQo8PA0KL1R5cGUgL0ZvbnQNCi9TdWJ0eXBlIC9UeXBlMQ0KL05hbWUgL0YxDQovQmFzZUZvbnQgL0hlbHZldGljYQ0KL0VuY29kaW5nIC9XaW5BbnNpRW5jb2RpbmcNCj4+DQplbmRvYmoNCg0KMTAgMCBvYmoNCjw8DQovQ3JlYXRvciAoUmF2ZSBcKGh0dHA6Ly93d3cubmV2cm9uYS5jb20vcmF2ZVwpKQ0KL1Byb2R1Y2VyIChOZXZyb25hIERlc2lnbnMpDQovQ3JlYXRpb25EYXRlIChEOjIwMDYwMzAxMDcyODI2KQ0KPj4NCmVuZG9iag0KDQp4cmVmDQowIDExDQowMDAwMDAwMDAwIDY1NTM1IGYNCjAwMDAwMDAwMTkgMDAwMDAgbg0KMDAwMDAwMDA5MyAwMDAwMCBuDQowMDAwMDAwMTQ3IDAwMDAwIG4NCjAwMDAwMDAyMjIgMDAwMDAgbg0KMDAwMDAwMDM5MCAwMDAwMCBuDQowMDAwMDAxNTIyIDAwMDAwIG4NCjAwMDAwMDE2OTAgMDAwMDAgbg0KMDAwMDAwMjQyMyAwMDAwMCBuDQowMDAwMDAyNDU2IDAwMDAwIG4NCjAwMDAwMDI1NzQgMDAwMDAgbg0KDQp0cmFpbGVyDQo8PA0KL1NpemUgMTENCi9Sb290IDEgMCBSDQovSW5mbyAxMCAwIFINCj4+DQoNCnN0YXJ0eHJlZg0KMjcxNA0KJSVFT0YNCg=="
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