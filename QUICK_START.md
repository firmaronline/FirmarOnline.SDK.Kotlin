# 🚀 Guía de Inicio Rápido - PSC SDK Kotlin

Esta guía te ayudará a integrar el SDK de PSC en tu proyecto Kotlin en menos de 10 minutos.

## 📋 Prerrequisitos

- ✅ Kotlin 1.9.20+
- ✅ Java 11+
- ✅ API Key de Firmar Online PSC
- ✅ Gradle o Maven

## 🔧 Paso 1: Instalación

### Gradle (Kotlin DSL)
```kotlin
dependencies {
    implementation("com.firmar.online:psc-sdk-kotlin:1.0.0")
    implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.5.0")
}
```

### Gradle (Groovy)
```groovy
dependencies {
    implementation 'com.firmar.online:psc-sdk-kotlin:1.0.0'
    implementation 'org.jetbrains.kotlinx:kotlinx-datetime:0.5.0'
}
```

## 🏗️ Paso 2: Configuración Básica

```kotlin
import com.firmar.online.psc.PscClient
import com.firmar.online.psc.config.pscConfig

// Opción 1: Configuración directa
val client = PscClient.production("tu-api-key-aqui")

// Opción 2: Configuración avanzada
val config = pscConfig {
    apiKey = "tu-api-key-aqui"
    baseUrl = "https://restapi.firmar.online"
    enableLogging = true
}
val client = PscClient(config)

// Opción 3: Variables de entorno
// export PSC_API_KEY="tu-api-key"
val client = PscClient.fromEnvironment()
```

## 📄 Paso 3: Tu Primer Sobre

```kotlin
import com.firmar.online.psc.dsl.simpleDocumentSet
import com.firmar.online.psc.model.RecipientActionType
import com.firmar.online.psc.util.FileUtils
import kotlinx.coroutines.runBlocking

fun main() = runBlocking {
    // Crear cliente
    val client = PscClient.production("tu-api-key")
    
    try {
        // Crear sobre con DSL
        val documentSet = simpleDocumentSet {
            documentSetName = "Mi Primer Contrato"
            description = "Contrato de servicios profesionales"
            senderName = "Mi Empresa"
            senderMail = "empresa@midominio.com"
            expirationDaysTimeout = 30
            
            // Documento a firmar
            document {
                name = "contrato.pdf"
                b64PDFContent = FileUtils.fileToBase64("ruta/al/contrato.pdf")
            }
            
            // Destinatario que debe firmar
            recipient {
                name = "Juan Pérez"
                email = "juan.perez@email.com"
                actionType = RecipientActionType.BIO_SIGNATURE
                
                // Widget de firma
                widget {
                    page = 1
                    position(x = 100, y = 200)
                    size(width = 200, height = 50)
                    textLine("Firmado digitalmente")
                }
            }
        }
        
        // Enviar a la API
        val documentSetId = client.documentSets.createSimpleDocumentSet(documentSet)
        println("✅ Sobre creado con ID: $documentSetId")
        
        // Obtener información del sobre
        val info = client.documentSets.getDocumentSet(documentSetId)
        println("📋 Estado: ${info.statusCode}")
        println("🔗 URL: ${client.documentSets.getDocumentSetUrl(documentSetId)}")
        
    } catch (e: Exception) {
        println("❌ Error: ${e.message}")
    } finally {
        client.close()
    }
}
```

## 🔍 Paso 4: Monitorear el Estado

```kotlin
import com.firmar.online.psc.extensions.watchDocumentSetStatus
import kotlinx.coroutines.flow.collect

// Monitoreo reactivo
client.watchDocumentSetStatus(documentSetId)
    .collect { info ->
        println("Estado actual: ${info.statusCode}")
        println("Progreso: ${"%.1f".format(info.signatureProgress)}%")
        
        if (info.statusCode == DocumentSetStatusCode.COMPLETED) {
            println("🎉 ¡Sobre completado!")
        }
    }
```

## 📥 Paso 5: Descargar Documentos Firmados

```kotlin
// Cuando el sobre esté completado
if (info.statusCode == DocumentSetStatusCode.COMPLETED) {
    // Descargar sobre completo (ZIP)
    val signedZip = client.documentSets.downloadSignedDocumentSet(documentSetId)
    FileUtils.saveBytes(signedZip, "sobre_firmado.zip")
    
    // Descargar pista de auditoría
    val auditTrail = client.documents.downloadAuditTrail(documentSetId)
    FileUtils.saveBytes(auditTrail, "auditoria.pdf")
    
    println("✅ Documentos descargados")
}
```

## 🛡️ Paso 6: Manejo de Errores

```kotlin
import com.firmar.online.psc.exception.*

try {
    val documentSetId = client.documentSets.createSimpleDocumentSet(documentSet)
} catch (e: PscApiException) {
    // Error de la API (400, 401, 404, etc.)
    println("Error API: ${e.message}")
    println("Código HTTP: ${e.statusCode}")
    println("Detalles: ${e.errorBody}")
} catch (e: PscNetworkException) {
    // Error de red/conectividad
    println("Error de red: ${e.message}")
} catch (e: PscSerializationException) {
    // Error de serialización JSON
    println("Error de datos: ${e.message}")
}
```

## ✅ Paso 7: Validación (Opcional pero Recomendado)

```kotlin
import com.firmar.online.psc.util.ValidationUtils

// Validar antes de enviar
val validation = ValidationUtils.validateSimpleDocumentSetDetailed(documentSet)

if (!validation.isValid) {
    println("❌ Errores encontrados:")
    validation.errors.forEach { println("  • $it") }
    return
}

if (validation.warnings.isNotEmpty()) {
    println("⚠️ Advertencias:")
    validation.warnings.forEach { println("  • $it") }
}

// Proceder con la creación
val documentSetId = client.documentSets.createSimpleDocumentSet(documentSet)
```

## 🎯 Ejemplo Completo Mínimo

```kotlin
import com.firmar.online.psc.*
import com.firmar.online.psc.dsl.simpleDocumentSet
import com.firmar.online.psc.model.RecipientActionType
import com.firmar.online.psc.util.FileUtils
import kotlinx.coroutines.runBlocking

fun main() = runBlocking {
    PscClient.production("TU-API-KEY").use { client ->
        val documentSetId = client.documentSets.createSimpleDocumentSet(
            simpleDocumentSet {
                documentSetName = "Contrato Rápido"
                senderMail = "empresa@email.com"
                
                document {
                    name = "contrato.pdf"
                    b64PDFContent = FileUtils.fileToBase64("contrato.pdf")
                }
                
                recipient {
                    name = "Cliente"
                    email = "cliente@email.com"
                    actionType = RecipientActionType.BIO_SIGNATURE
                }
            }
        )
        
        println("Sobre creado: $documentSetId")
    }
}
```

## 🔗 Próximos Pasos

1. **Explora los ejemplos**: Revisa `src/main/kotlin/com/firmar/online/psc/example/`
2. **Lee la documentación completa**: [README.md](README.md)
3. **Prueba funciones avanzadas**: Extensiones, Flow, operaciones paralelas
4. **Configura tu entorno**: Variables de entorno, logging, timeouts
5. **Implementa manejo de errores**: Retry, circuit breaker, etc.

## 🆘 ¿Necesitas Ayuda?

- 📧 **Email**: support@firmar.online
- 📖 **Documentación**: https://docs.firmar.online
- 🐛 **Issues**: GitHub Issues
- 💬 **Ejemplos**: Directorio `examples/`

---

**¡Felicidades! 🎉 Ya tienes tu primer sobre de firma funcionando con el SDK de Kotlin.**