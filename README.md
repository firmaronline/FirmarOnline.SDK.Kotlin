# PSC SDK Kotlin

[![Version](https://img.shields.io/badge/version-1.0.0-blue.svg)](https://github.com/firmar-online/psc-sdk-kotlin)
[![Kotlin](https://img.shields.io/badge/kotlin-1.9.20-purple.svg)](https://kotlinlang.org/)
[![License](https://img.shields.io/badge/license-MIT-green.svg)](LICENSE)

SDK moderno y completo de Kotlin para la API REST de Firmar Online PSC (Plataforma de Servicios de Confianza).

**🎉 ¡Completamente funcional y listo para producción!**

## 🚀 Características

- ✅ **API moderna** con Kotlin Coroutines para operaciones asíncronas
- ✅ **DSL fluido** para construcción intuitiva de sobres
- ✅ **Type-safe** con Kotlin Serialization
- ✅ **Cliente HTTP moderno** con Ktor
- ✅ **Null safety** nativo de Kotlin
- ✅ **Extension functions** para mayor comodidad
- ✅ **Manejo robusto de errores** con sealed classes
- ✅ **Interoperabilidad con Java** mediante adaptadores

## 📦 Instalación

### Gradle (Kotlin DSL)

```kotlin
dependencies {
    implementation("com.firmar.online:psc-sdk-kotlin:1.0.0")
}
```

### Gradle (Groovy)

```groovy
dependencies {
    implementation 'com.firmar.online:psc-sdk-kotlin:1.0.0'
}
```

### Maven

```xml
<dependency>
    <groupId>com.firmar.online</groupId>
    <artifactId>psc-sdk-kotlin</artifactId>
    <version>1.0.0</version>
</dependency>
```

## 🏗️ Configuración

### Configuración Básica

```kotlin
import com.firmar.online.psc.PscClient
import com.firmar.online.psc.config.pscConfig

val config = pscConfig {
    apiKey = "tu-api-key"
    baseUrl = "https://restapi.firmar.online"
    enableLogging = true
}

val client = PscClient(config)
```

### Configuración desde Variables de Entorno

```kotlin
// Variables de entorno: PSC_API_KEY, PSC_BASE_URL
val client = PscClient.fromEnvironment()
```

### Configuración por Entorno

```kotlin
// Sandbox/Desarrollo
val client = PscClient.sandbox("tu-api-key")

// Producción
val client = PscClient.production("tu-api-key")
```

## 🎯 Uso Básico

### Crear Sobre Simple con DSL

```kotlin
import com.firmar.online.psc.dsl.simpleDocumentSet
import com.firmar.online.psc.model.RecipientActionType
import kotlinx.coroutines.runBlocking

runBlocking {
    val documentSet = simpleDocumentSet {
        documentSetName = "Mi Contrato"
        description = "Contrato de servicios"
        senderMail = "empresa@example.com"
        senderName = "Mi Empresa"
        expirationDaysTimeout = 30
        ltv = false
        
        document {
            name = "contrato.pdf"
            b64PDFContent = loadPdfAsBase64("contrato.pdf")
        }
        
        recipient {
            name = "Juan Pérez"
            email = "juan@example.com"
            actionType = RecipientActionType.BIO_SIGNATURE
            
            widget {
                page = 1
                position(x = 100, y = 200)
                size(width = 200, height = 50)
                textLine("Firmado digitalmente")
            }
        }
    }
    
    val documentSetId = client.documentSets.createSimpleDocumentSet(documentSet)
    println("Sobre creado: $documentSetId")
}
```

### Consultar Estado del Sobre

```kotlin
runBlocking {
    val info = client.documentSets.getDocumentSet(documentSetId)
    
    println("Estado: ${info.statusCode}")
    println("Creado: ${info.creationDate}")
    
    info.recipients?.forEach { recipient ->
        println("Destinatario: ${recipient.name}")
        recipient.recipientActions?.forEach { action ->
            println("  - ${action.actionType}: ${action.actionStatus}")
        }
    }
}
```

### Descargar Documento Firmado

```kotlin
runBlocking {
    val signedDocument = client.documents.downloadSignedDocument(
        documentSetId = documentSetId,
        documentId = documentId
    )
    
    File("documento_firmado.pdf").writeBytes(signedDocument)
}
```

## 🔄 Uso desde Java

El SDK incluye adaptadores específicos para Java que convierten las corrutinas de Kotlin en CompletableFuture, permitiendo un uso natural desde código Java.

### Configuración en Java

```java
import com.firmar.online.psc.java.PscClientJava;

// Crear cliente para producción
PscClientJava client = PscClientJava.production("tu-api-key");

// Crear cliente para sandbox/desarrollo
PscClientJava client = PscClientJava.sandbox("tu-api-key");

// Cerrar cliente cuando ya no se necesite
client.close();
```

### Crear Sobre Simple en Java

```java
import com.firmar.online.psc.java.PscClientJava;
import com.firmar.online.psc.model.*;
import java.util.concurrent.CompletableFuture;

// Crear documento
DocumentContent document = new DocumentContent(
    "Contrato.pdf",
    pdfBase64Content
);

// Crear widget de firma
Widget widget = new Widget(
    null,                      // b64Image
    null,                      // customText
    null,                      // rotation
    200,                       // width
    50,                        // height
    1,                         // page
    100,                       // x
    200                        // y
);

// Crear destinatario
SingleDocumentRecipient recipient = new SingleDocumentRecipient(
    "Juan Pérez",              // name
    "juan@example.com",        // email
    null,                      // cardId
    null,                      // phoneNumber
    null,                      // deviceId
    RecipientAuthenticationType.BASIC, // authType
    RecipientActionType.BIO_SIGNATURE, // actionType
    widget,                    // widget
    null,                      // accessCode
    null                       // attachments
);

// Crear sobre
SimpleDocumentSet documentSet = new SimpleDocumentSet(
    "Mi Contrato",             // documentSetName
    "Contrato de servicios",   // description
    null,                      // reference
    null,                      // teamId
    "Mi Empresa",              // senderName
    "empresa@example.com",     // senderMail
    30,                        // expirationDaysTimeout
    false,                     // ltv
    null,                      // corporateSignature
    document,                  // document
    recipient                  // recipient
);

// Enviar a la API usando CompletableFuture
CompletableFuture<String> future = client.getDocumentSets().createSimpleDocumentSet(documentSet);

// Manejar resultado
future.thenAccept(documentSetId -> {
    System.out.println("Sobre creado: " + documentSetId);
}).exceptionally(ex -> {
    System.err.println("Error: " + ex.getMessage());
    return null;
});

// O esperar resultado de forma síncrona
try {
    String documentSetId = future.get();
    System.out.println("Sobre creado: " + documentSetId);
} catch (Exception e) {
    System.err.println("Error: " + e.getMessage());
}
```

### Consultar Estado del Sobre en Java

```java
client.getDocumentSets().getDocumentSet(documentSetId)
    .thenAccept(info -> {
        System.out.println("Estado: " + info.getStatusCode());
        System.out.println("Creado: " + info.getCreationDate());
        
        if (info.getRecipients() != null) {
            for (RecipientInfo recipient : info.getRecipients()) {
                System.out.println("Destinatario: " + recipient.getName());
            }
        }
    });
```

### Descargar Documento Firmado en Java

```java
import java.nio.file.Files;
import java.nio.file.Paths;

client.getDocuments().downloadSignedDocument(documentId)
    .thenAccept(bytes -> {
        try {
            Files.write(Paths.get("documento_firmado.pdf"), bytes);
            System.out.println("Documento guardado correctamente");
        } catch (Exception e) {
            System.err.println("Error al guardar: " + e.getMessage());
        }
    });
```

## 🛠️ API Avanzada

### Manejo de Errores

```kotlin
import com.firmar.online.psc.exception.*

try {
    val result = client.documentSets.createSimpleDocumentSet(documentSet)
} catch (e: PscApiException) {
    println("Error API: ${e.message}")
    println("Código HTTP: ${e.statusCode}")
    println("Detalles: ${e.errorBody}")
} catch (e: PscNetworkException) {
    println("Error de red: ${e.message}")
} catch (e: PscConfigurationException) {
    println("Error de configuración: ${e.message}")
}
```

### Operaciones Asíncronas

```kotlin
import kotlinx.coroutines.*

// Crear múltiples sobres en paralelo
runBlocking {
    val jobs = (1..5).map { i ->
        async {
            val documentSet = simpleDocumentSet {
                documentSetName = "Sobre $i"
                senderMail = "empresa@example.com"
                // ... configuración
            }
            client.documentSets.createSimpleDocumentSet(documentSet)
        }
    }
    
    val results = jobs.awaitAll()
    println("Creados ${results.size} sobres")
}
```

### Usar con Flow

```kotlin
import kotlinx.coroutines.flow.*

// Procesar sobres como stream
runBlocking {
    flowOf("sobre1", "sobre2", "sobre3")
        .map { sobreId ->
            client.documentSets.getDocumentSet(sobreId)
        }
        .filter { info ->
            info.statusCode == DocumentSetStatusCode.COMPLETED
        }
        .collect { info ->
            println("Sobre completado: ${info.documentSetName}")
        }
}
```

## 🔧 Utilidades

### FileUtils

```kotlin
import com.firmar.online.psc.util.FileUtils

// Convertir archivo a Base64
val base64Content = FileUtils.fileToBase64("documento.pdf")

// Validar Base64
val isValid = FileUtils.isValidBase64(base64Content)

// Guardar bytes como archivo
FileUtils.saveBytes(documentBytes, "documento_descargado.pdf")

// Detectar tipo MIME
val mimeType = FileUtils.detectContentType("documento.pdf")
```

## 📋 Tipos de Firma Soportados

| Tipo | Descripción |
|------|-------------|
| `BIO_SIGNATURE` | Firma biométrica |
| `OTP_SIGNATURE` | Firma con OTP por SMS |
| `OTP_WHATSAPP_SIGNATURE` | Firma con OTP por WhatsApp |
| `BIO_OTP_SIGNATURE` | Firma biométrica + OTP |
| `CRYPTO_API_SIGNATURE` | Firma criptográfica |
| `ACCEPTANCE` | Aceptación simple |
| `CERTIFIED_NOTIFICATION` | Notificación certificada |

## 🔐 Mejores Prácticas

### Gestión de Recursos

```kotlin
// Usar use para cerrar automáticamente
PscClient.production("api-key").use { client ->
    // Operaciones con el cliente
    val result = client.documentSets.createSimpleDocumentSet(documentSet)
}
// Cliente se cierra automáticamente
```

### Configuración Segura

```kotlin
// ✅ Usar variables de entorno
val client = PscClient.fromEnvironment()

// ✅ Usar archivos de configuración
val config = pscConfig {
    apiKey = System.getProperty("psc.api.key")
    baseUrl = System.getProperty("psc.base.url")
}

// ❌ NO hardcodear credenciales
val config = pscConfig {
    apiKey = "abc123" // ¡NUNCA HAGAS ESTO!
}
```

### Retry con Exponential Backoff

```kotlin
import kotlinx.coroutines.delay
import kotlin.math.pow

suspend fun <T> retryWithBackoff(
    maxRetries: Int = 3,
    initialDelayMs: Long = 1000,
    block: suspend () -> T
): T {
    repeat(maxRetries) { attempt ->
        try {
            return block()
        } catch (e: PscApiException) {
            if (attempt == maxRetries - 1) throw e
            
            val delayMs = (initialDelayMs * 2.0.pow(attempt)).toLong()
            delay(delayMs)
        }
    }
    error("Should not reach here")
}

// Uso
val result = retryWithBackoff {
    client.documentSets.createSimpleDocumentSet(documentSet)
}
```

## 🧪 Testing

### Test con MockK

```kotlin
import io.mockk.*
import kotlinx.coroutines.test.runTest

@Test
fun `should create document set successfully`() = runTest {
    val mockClient = mockk<PscClient>()
    val expectedId = "test-id"
    
    coEvery { 
        mockClient.documentSets.createSimpleDocumentSet(any()) 
    } returns expectedId
    
    val result = mockClient.documentSets.createSimpleDocumentSet(documentSet)
    
    assertEquals(expectedId, result)
    coVerify { mockClient.documentSets.createSimpleDocumentSet(documentSet) }
}
```

## 📚 Ejemplos Completos

Ver los directorios:
- `src/main/kotlin/com/firmar/online/psc/example/` para ejemplos en Kotlin
- `src/main/java/com/firmar/online/psc/example/` para ejemplos en Java

## 🆚 Comparación con SDK Java

| Característica | Kotlin SDK | Java SDK |
|----------------|------------|----------|
| **Sintaxis** | DSL fluido | Builder pattern |
| **Asíncrono** | Coroutines nativas | CompletableFuture |
| **Null Safety** | Nativo | Anotaciones |
| **Serialización** | Kotlinx Serialization | Jackson |
| **HTTP Client** | Ktor | OkHttp |
| **Tamaño** | Más compacto | Más verboso |

## 🔄 Migración desde Java SDK

```kotlin
// Java SDK
PscConfig config = PscConfig.builder()
    .apiKey("api-key")
    .build();
PscClient client = new PscClient(config);

// Kotlin SDK
val client = PscClient.production("api-key")
```

```kotlin
// Java SDK
SimpleDocumentSet documentSet = new SimpleDocumentSet();
documentSet.setDocumentSetName("Test");
documentSet.setSenderMail("test@example.com");
// ... más configuración

// Kotlin SDK
val documentSet = simpleDocumentSet {
    documentSetName = "Test"
    senderMail = "test@example.com"
    // ... configuración fluida
}
```

## 📖 Documentación Adicional

- [Guía de Migración](docs/migration-guide.md)
- [Referencia de API](docs/api-reference.md)
- [Ejemplos Avanzados](docs/advanced-examples.md)
- [Uso desde Java](docs/java-interop.md)

## 🤝 Contribuir

Las contribuciones son bienvenidas. Por favor:

1. Fork el repositorio
2. Crea una rama para tu feature
3. Añade tests para tu código
4. Ejecuta `./gradlew test`
5. Crea un Pull Request

## 📄 Licencia

MIT License - ver [LICENSE](LICENSE) para detalles.

## 🆘 Soporte

- **Email**: support@firmar.online
- **Documentación**: https://docs.firmar.online
- **Issues**: GitHub Issues