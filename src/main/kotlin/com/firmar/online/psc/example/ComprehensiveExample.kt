package com.firmar.online.psc.example

import com.firmar.online.psc.PscClient
import com.firmar.online.psc.config.pscConfig
import com.firmar.online.psc.dsl.simpleDocumentSet
import com.firmar.online.psc.extensions.*
import com.firmar.online.psc.model.*
import com.firmar.online.psc.util.FileUtils
import com.firmar.online.psc.util.ValidationUtils
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.io.File
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/**
 * Ejemplo completo que demuestra todas las funcionalidades del SDK PSC.
 * 
 * Este ejemplo muestra:
 * - Configuración del cliente
 * - Validación de datos
 * - Creación de sobres
 * - Monitoreo de estado
 * - Descarga de documentos
 * - Manejo de errores
 * - Operaciones avanzadas
 */
suspend fun main() {
    println("🚀 PSC SDK Kotlin - Ejemplo Completo")
    println("=====================================")
    
    // Configurar cliente
    val client = setupClient()
    
    try {
        // Ejecutar ejemplos
        runComprehensiveExample(client)
    } catch (e: Exception) {
        println("❌ Error en el ejemplo: ${e.message}")
        e.printStackTrace()
    } finally {
        client.close()
        println("\n✅ Cliente cerrado correctamente")
    }
}

/**
 * Configura el cliente PSC con diferentes opciones.
 */
private fun setupClient(): PscClient {
    println("\n📋 Configurando cliente PSC...")
    
    // Opción 1: Configuración manual
    val config = pscConfig {
        apiKey = "7715b86c-14ac-4118-a91a-58b13f422e39" // Solo para ejemplo
        baseUrl = "https://restapi.firmar.online"
        enableLogging = true
        connectTimeoutMs = 30_000
        requestTimeoutMs = 60_000
    }
    
    // Opción 2: Cliente preconfigurado
    // val client = PscClient.production("tu-api-key")
    
    // Opción 3: Desde variables de entorno
    // val client = PscClient.fromEnvironment()
    
    val client = PscClient(config)
    println("✅ Cliente configurado para: ${config.baseUrl}")
    
    return client
}

/**
 * Ejecuta el ejemplo completo con todas las funcionalidades.
 */
private suspend fun runComprehensiveExample(client: PscClient) {
    // 1. Mostrar estadísticas iniciales
    showInitialStatistics(client)
    
    // 2. Crear sobre con validación
    val documentSetId = createValidatedDocumentSet(client)
    
    if (documentSetId != null) {
        // 3. Monitorear progreso
        monitorDocumentSetProgress(client, documentSetId)
        
        // 4. Gestionar el sobre
        manageDocumentSet(client, documentSetId)
        
        // 5. Operaciones avanzadas
        performAdvancedOperations(client)
    }
    
    // 6. Mostrar estadísticas finales
    showFinalStatistics(client)
}

/**
 * Muestra estadísticas iniciales de sobres.
 */
private suspend fun showInitialStatistics(client: PscClient) {
    println("\n📊 Estadísticas Iniciales")
    println("-------------------------")
    
    try {
        val stats = client.getDocumentSetStatistics()
        println("Total de sobres: ${stats.total}")
        println("Completados: ${stats.completed}")
        println("Pendientes: ${stats.pending}")
        println("Cancelados: ${stats.canceled}")
        println("Tasa de completado: ${"%.1f".format(stats.completionRate)}%")
        
        // Mostrar sobres recientes
        val recentSets = client.documentSets.listDocumentSets().take(3)
        if (recentSets.isNotEmpty()) {
            println("\n📋 Sobres Recientes:")
            recentSets.forEach { set ->
                println("  • ${set.documentSetName} - ${set.statusCode}")
            }
        }
    } catch (e: Exception) {
        println("⚠️ No se pudieron obtener estadísticas: ${e.message}")
    }
}

/**
 * Crea un sobre con validación completa.
 */
private suspend fun createValidatedDocumentSet(client: PscClient): String? {
    println("\n📄 Creando Sobre con Validación")
    println("-------------------------------")
    
    // Crear sobre usando DSL
    val documentSet = simpleDocumentSet {
        documentSetName = "Ejemplo Completo SDK Kotlin"
        description = "Demostración de todas las funcionalidades del SDK"
        senderName = "SDK Demo Company"
        senderMail = "demo@sdk-kotlin.com"
        expirationDaysTimeout = 30
        ltv = false
        
        document {
            name = "demo_contract.pdf"
            b64PDFContent = createDemoPdfBase64()
        }
        
        recipient {
            name = "Juan Pérez Demo"
            email = "juan.demo@example.com"
            phoneNumber = "+34123456789"
            actionType = RecipientActionType.BIO_SIGNATURE
            authType = RecipientAuthenticationType.BASIC
            
            widget {
                page = 1
                position(x = 100, y = 200)
                size(width = 250, height = 80)
                textLine("Firmado por: {{SIGNER_NAME}}", fontSize = 10)
                textLine("Fecha: {{SIGNATURE_DATE}}", fontSize = 8)
                textLine("SDK Kotlin Demo", fontSize = 6)
            }
        }
    }
    
    // Validar antes de enviar
    val validation = ValidationUtils.validateSimpleDocumentSetDetailed(documentSet)
    
    if (!validation.isValid) {
        println("❌ Errores de validación:")
        validation.errors.forEach { error ->
            println("  • $error")
        }
        return null
    }
    
    if (validation.warnings.isNotEmpty()) {
        println("⚠️ Advertencias:")
        validation.warnings.forEach { warning ->
            println("  • $warning")
        }
    }
    
    // Crear sobre
    return try {
        val documentSetId = client.documentSets.createSimpleDocumentSet(documentSet)
        println("✅ Sobre creado exitosamente")
        println("   ID: $documentSetId")
        println("   URL: ${client.documentSets.getDocumentSetUrl(documentSetId)}")
        documentSetId
    } catch (e: Exception) {
        println("❌ Error creando sobre: ${e.message}")
        null
    }
}

/**
 * Monitorea el progreso del sobre en tiempo real.
 */
private suspend fun monitorDocumentSetProgress(client: PscClient, documentSetId: String) {
    println("\n⏱️ Monitoreando Progreso")
    println("------------------------")
    
    try {
        // Opción 1: Monitoreo con Flow (reactivo)
        println("Iniciando monitoreo reactivo...")
        
        client.watchDocumentSetStatus(documentSetId, pollInterval = 10.seconds)
            .take(3) // Solo las primeras 3 actualizaciones para el demo
            .collect { info ->
                println("📊 Estado: ${info.statusCode}")
                println("   Progreso: ${"%.1f".format(info.signatureProgress)}%")
                println("   Pendientes: ${info.pendingRecipients.size}")
                println("   Completados: ${info.completedRecipients.size}")
                
                if (info.isFinalized) {
                    println("🏁 Sobre finalizado")
                }
            }
        
        // Opción 2: Espera síncrona (comentado para el demo)
        /*
        println("Esperando completado...")
        val finalInfo = client.waitForStatus(
            documentSetId = documentSetId,
            targetStatus = DocumentSetStatusCode.COMPLETED,
            timeout = 5.minutes
        )
        println("✅ Sobre completado: ${finalInfo.documentSetName}")
        */
        
    } catch (e: Exception) {
        println("⚠️ Error en monitoreo: ${e.message}")
    }
}

/**
 * Gestiona operaciones del sobre.
 */
private suspend fun manageDocumentSet(client: PscClient, documentSetId: String) {
    println("\n🔧 Gestión del Sobre")
    println("--------------------")
    
    try {
        // Obtener información completa
        val info = client.documentSets.getDocumentSet(documentSetId)
        
        println("📋 Información del Sobre:")
        println("   Nombre: ${info.documentSetName}")
        println("   Estado: ${info.statusCode}")
        println("   Creado: ${info.creationDate}")
        println("   Expira: ${info.expirationDate}")
        println("   Activo: ${if (info.isActive) "Sí" else "No"}")
        println("   Expirado: ${if (info.isExpired) "Sí" else "No"}")
        
        // Mostrar destinatarios
        info.recipients?.forEach { recipient ->
            println("👤 Destinatario: ${recipient.name}")
            println("   Email: ${recipient.email}")
            recipient.recipientActions?.forEach { action ->
                println("   Acción: ${action.actionType} - ${action.actionStatus}")
            }
        }
        
        // Mostrar documentos
        info.documents?.forEach { document ->
            println("📄 Documento: ${document.name}")
            println("   Páginas: ${document.pages}")
        }
        
        // Operaciones condicionales
        if (info.isActive) {
            println("\n📧 Enviando recordatorio...")
            client.documentSets.sendReminder(documentSetId)
            println("✅ Recordatorio enviado")
        }
        
        if (info.statusCode == DocumentSetStatusCode.COMPLETED) {
            println("\n📥 Descargando documentos firmados...")
            downloadSignedDocuments(client, documentSetId)
        }
        
    } catch (e: Exception) {
        println("❌ Error gestionando sobre: ${e.message}")
    }
}

/**
 * Descarga documentos firmados y evidencias.
 */
private suspend fun downloadSignedDocuments(client: PscClient, documentSetId: String) {
    try {
        // Crear directorio de descargas
        val downloadDir = File("downloads")
        downloadDir.mkdirs()
        
        // Descargar sobre completo
        val signedZip = client.documentSets.downloadSignedDocumentSet(documentSetId)
        FileUtils.saveBytes(signedZip, "downloads/sobre_firmado_$documentSetId.zip")
        println("✅ Sobre firmado descargado: ${FileUtils.formatFileSize(signedZip.size.toLong())}")
        
        // Descargar evidencias
        val evidences = client.documents.downloadEvidences(documentSetId)
        FileUtils.saveBytes(evidences, "downloads/evidencias_$documentSetId.zip")
        println("✅ Evidencias descargadas: ${FileUtils.formatFileSize(evidences.size.toLong())}")
        
        // Descargar pista de auditoría
        val auditTrail = client.documents.downloadAuditTrail(documentSetId)
        FileUtils.saveBytes(auditTrail, "downloads/auditoria_$documentSetId.pdf")
        println("✅ Pista de auditoría descargada: ${FileUtils.formatFileSize(auditTrail.size.toLong())}")
        
    } catch (e: Exception) {
        println("⚠️ Error descargando documentos: ${e.message}")
    }
}

/**
 * Realiza operaciones avanzadas con el SDK.
 */
private suspend fun performAdvancedOperations(client: PscClient) {
    println("\n🚀 Operaciones Avanzadas")
    println("------------------------")
    
    try {
        // Operaciones paralelas
        println("Ejecutando operaciones en paralelo...")
        
        val pendingSets = client.getDocumentSetsByStatus(DocumentSetStatusCode.PENDING)
        val completedSets = client.getDocumentSetsByStatus(DocumentSetStatusCode.COMPLETED)
        val devices = client.devices.listUserDevices()
        
        println("📊 Resultados paralelos:")
        println("   Sobres pendientes: ${pendingSets.size}")
        println("   Sobres completados: ${completedSets.size}")
        println("   Dispositivos: ${devices.size}")
        
        // Mostrar dispositivos disponibles
        if (devices.isNotEmpty()) {
            println("\n🔐 Dispositivos de Firma:")
            devices.forEach { device ->
                println("   • ${device.alias} (ID: ${device.deviceId})")
            }
        }
        
        // Filtrar sobres por fecha
        val recentSets = client.getDocumentSetsByDateRange(
            from = kotlinx.datetime.Clock.System.now() - kotlin.time.Duration.parse("P7D"), // Última semana
            to = kotlinx.datetime.Clock.System.now()
        )
        println("📅 Sobres de la última semana: ${recentSets.size}")
        
    } catch (e: Exception) {
        println("⚠️ Error en operaciones avanzadas: ${e.message}")
    }
}

/**
 * Muestra estadísticas finales.
 */
private suspend fun showFinalStatistics(client: PscClient) {
    println("\n📈 Estadísticas Finales")
    println("----------------------")
    
    try {
        val finalStats = client.getDocumentSetStatistics()
        println("Estado final del sistema:")
        println("  Total: ${finalStats.total}")
        println("  Activos: ${finalStats.active}")
        println("  Completados: ${finalStats.completed}")
        println("  Tasa de éxito: ${"%.1f".format(finalStats.completionRate)}%")
        
    } catch (e: Exception) {
        println("⚠️ No se pudieron obtener estadísticas finales: ${e.message}")
    }
}

/**
 * Crea un PDF de demostración en base64.
 */
private fun createDemoPdfBase64(): String {
    // PDF válido proporcionado
    return "JVBERi0xLjMNCiXi48/TDQoNCjEgMCBvYmoNCjw8DQovVHlwZSAvQ2F0YWxvZw0KL091dGxpbmVzIDIgMCBSDQovUGFnZXMgMyAwIFINCj4+DQplbmRvYmoNCg0KMiAwIG9iag0KPDwNCi9UeXBlIC9PdXRsaW5lcw0KL0NvdW50IDANCj4+DQplbmRvYmoNCg0KMyAwIG9iag0KPDwNCi9UeXBlIC9QYWdlcw0KL0NvdW50IDINCi9LaWRzIFsgNCAwIFIgNiAwIFIgXSANCj4+DQplbmRvYmoNCg0KNCAwIG9iag0KPDwNCi9UeXBlIC9QYWdlDQovUGFyZW50IDMgMCBSDQovUmVzb3VyY2VzIDw8DQovRm9udCA8PA0KL0YxIDkgMCBSIA0KPj4NCi9Qcm9jU2V0IDggMCBSDQo+Pg0KL01lZGlhQm94IFswIDAgNjEyLjAwMDAgNzkyLjAwMDBdDQovQ29udGVudHMgNSAwIFINCj4+DQplbmRvYmoNCg0KNSAwIG9iag0KPDwgL0xlbmd0aCAxMDc0ID4+DQpzdHJlYW0NCjIgSg0KQlQNCjAgMCAwIHJnDQovRjEgMDAyNyBUZg0KNTcuMzc1MCA3MjIuMjgwMCBUZA0KKCBBIFNpbXBsZSBQREYgRmlsZSApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY4OC42MDgwIFRkDQooIFRoaXMgaXMgYSBzbWFsbCBkZW1vbnN0cmF0aW9uIC5wZGYgZmlsZSAtICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNjY0LjcwNDAgVGQNCigganVzdCBmb3IgdXNlIGluIHRoZSBWaXJ0dWFsIE1lY2hhbmljcyB0dXRvcmlhbHMuIE1vcmUgdGV4dC4gQW5kIG1vcmUgKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA2NTIuNzUyMCBUZA0KKCB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDYyOC44NDgwIFRkDQooIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNjE2Ljg5NjAgVGQNCiggdGV4dC4gQW5kIG1vcmUgdGV4dC4gQm9yaW5nLCB6enp6ei4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNjA0Ljk0NDAgVGQNCiggbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDU5Mi45OTIwIFRkDQooIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlIHRleHQuICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNTY5LjA4ODAgVGQNCiggQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA1NTcuMTM2MCBUZA0KKCB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBFdmVuIG1vcmUuIENvbnRpbnVlZCBvbiBwYWdlIDIgLi4uKSBUag0KRVQNCmVuZHN0cmVhbQ0KZW5kb2JqDQoNCjYgMCBvYmoNCjw8DQovVHlwZSAvUGFnZQ0KL1BhcmVudCAzIDAgUg0KL1Jlc291cmNlcyA8PA0KL0ZvbnQgPDwNCi9GMSA5IDAgUiANCj4+DQovUHJvY1NldCA4IDAgUg0KPj4NCi9NZWRpYUJveCBbMCAwIDYxMi4wMDAwIDc5Mi4wMDAwXQ0KL0NvbnRlbnRzIDcgMCBSDQo+Pg0KZW5kb2JqDQoNCjcgMCBvYmoNCjw8IC9MZW5ndGggNjc2ID4+DQpzdHJlYW0NCjIgSg0KQlQNCjAgMCAwIHJnDQovRjEgMDAyNyBUZg0KNTcuMzc1MCA3MjIuMjgwMCBUZA0KKCBTaW1wbGUgUERGIEZpbGUgMiApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY4OC42MDgwIFRkDQooIC4uLmNvbnRpbnVlZCBmcm9tIHBhZ2UgMS4gWWV0IG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA2NzYuNjU2MCBUZA0KKCBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY2NC43MDQwIFRkDQooIHRleHQuIE9oLCBob3cgYm9yaW5nIHR5cGluZyB0aGlzIHN0dWZmLiBCdXQgbm90IGFzIGJvcmluZyBhcyB3YXRjaGluZyApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY1Mi43NTIwIFRkDQooIHBhaW50IGRyeS4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA2NDAuODAwMCBUZA0KKCBCb3JpbmcuICBNb3JlLCBhIGxpdHRsZSBtb3JlIHRleHQuIFRoZSBlbmQsIGFuZCBqdXN0IGFzIHdlbGwuICkgVGoNCkVUDQplbmRzdHJlYW0NCmVuZG9iag0KDQo4IDAgb2JqDQpbL1BERiAvVGV4dF0NCmVuZG9iag0KDQo5IDAgb2JqDQo8PA0KL1R5cGUgL0ZvbnQNCi9TdWJ0eXBlIC9UeXBlMQ0KL05hbWUgL0YxDQovQmFzZUZvbnQgL0hlbHZldGljYQ0KL0VuY29kaW5nIC9XaW5BbnNpRW5jb2RpbmcNCj4+DQplbmRvYmoNCg0KMTAgMCBvYmoNCjw8DQovQ3JlYXRvciAoUmF2ZSBcKGh0dHA6Ly93d3cubmV2cm9uYS5jb20vcmF2ZVwpKQ0KL1Byb2R1Y2VyIChOZXZyb25hIERlc2lnbnMpDQovQ3JlYXRpb25EYXRlIChEOjIwMDYwMzAxMDcyODI2KQ0KPj4NCmVuZG9iag0KDQp4cmVmDQowIDExDQowMDAwMDAwMDAwIDY1NTM1IGYNCjAwMDAwMDAwMTkgMDAwMDAgbg0KMDAwMDAwMDA5MyAwMDAwMCBuDQowMDAwMDAwMTQ3IDAwMDAwIG4NCjAwMDAwMDAyMjIgMDAwMDAgbg0KMDAwMDAwMDM5MCAwMDAwMCBuDQowMDAwMDAxNTIyIDAwMDAwIG4NCjAwMDAwMDE2OTAgMDAwMDAgbg0KMDAwMDAwMjQyMyAwMDAwMCBuDQowMDAwMDAyNDU2IDAwMDAwIG4NCjAwMDAwMDI1NzQgMDAwMDAgbg0KDQp0cmFpbGVyDQo8PA0KL1NpemUgMTENCi9Sb290IDEgMCBSDQovSW5mbyAxMCAwIFINCj4+DQoNCnN0YXJ0eHJlZg0KMjcxNA0KJSVFT0YNCg=="
}