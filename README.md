# PSC SDK Kotlin Multiplatform

[![Version](https://img.shields.io/badge/version-1.0.0-blue.svg)](https://github.com/firmar-online/psc-sdk-kotlin)
[![Kotlin](https://img.shields.io/badge/kotlin-1.9.20-purple.svg)](https://kotlinlang.org/)
[![License](https://img.shields.io/badge/license-MIT-green.svg)](LICENSE)

SDK moderno y multiplataforma en Kotlin para la API REST de Firmar Online PSC (Plataforma de Servicios de Confianza).

Desarrollado por **Edatalia Data Solutions S.L. / Firmar.Online**.

**🎉 ¡Ahora con soporte multiplataforma!**

## 🚀 Características

- ✅ **Multiplataforma** con soporte para JVM, JavaScript, iOS y más
- ✅ **API moderna** con Kotlin Coroutines para operaciones asíncronas
- ✅ **DSL fluido** para construcción intuitiva de sobres
- ✅ **Type-safe** con Kotlin Serialization
- ✅ **Cliente HTTP moderno** con Ktor
- ✅ **Null safety** nativo de Kotlin
- ✅ **Extension functions** para mayor comodidad
- ✅ **Manejo robusto de errores** con sealed classes
- ✅ **Interoperabilidad** con Java, JavaScript, Swift y más

## 📦 Instalación

### Gradle (Kotlin DSL)

```kotlin
// Para JVM
dependencies {
    implementation("com.firmar.online:psc-sdk-kotlin-jvm:1.0.0")
}

// Para JavaScript
dependencies {
    implementation("com.firmar.online:psc-sdk-kotlin-js:1.0.0")
}

// Para iOS
dependencies {
    implementation("com.firmar.online:psc-sdk-kotlin-native:1.0.0")
}

// Para multiplatforma
kotlin {
    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation("com.firmar.online:psc-sdk-kotlin:1.0.0")
            }
        }
    }
}
```

### Maven (Solo JVM)

```xml
<dependency>
    <groupId>com.firmar.online</groupId>
    <artifactId>psc-sdk-kotlin-jvm</artifactId>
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

### Configuración por Entorno

```kotlin
// Sandbox/Desarrollo
val client = PscClient.sandbox("tu-api-key")

// Producción
val client = PscClient.production("tu-api-key")
```

### Configuración desde Variables de Entorno (Solo JVM)

```kotlin
// Variables de entorno: PSC_API_KEY, PSC_BASE_URL
import com.firmar.online.psc.PscClientJvm

val client = PscClientJvm.fromEnvironment()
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

## 🌐 Uso en Diferentes Plataformas

### JVM (Kotlin/Java)

```kotlin
import com.firmar.online.psc.PscClient
import kotlinx.coroutines.runBlocking

fun main() = runBlocking {
    val client = PscClient.production("tu-api-key")
    
    // Usar el cliente...
    
    client.close()
}
```

### JavaScript

```kotlin
import com.firmar.online.psc.PscClient
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

fun main() {
    val mainScope = MainScope()
    
    mainScope.launch {
        val client = PscClient.production("tu-api-key")
        
        // Usar el cliente...
        
        client.close()
    }
}
```

### iOS/Swift

```swift
// En Swift, después de importar el framework generado
import PscSdk

func usePscSdk() {
    let client = PscClientKt.production(apiKey: "tu-api-key")
    
    // Usar el cliente...
    
    client.close()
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
```

## 🔧 Uso desde JavaScript/TypeScript

Después de compilar el proyecto con Kotlin/JS, puedes usar el SDK desde JavaScript o TypeScript:

### JavaScript

```javascript
const { PscClient } = require('psc-sdk-kotlin');

async function example() {
    const client = PscClient.production("tu-api-key");
    
    try {
        // Usar el cliente...
        const documentSetId = await client.documentSets.createSimpleDocumentSet(documentSet);
        console.log("Sobre creado:", documentSetId);
    } finally {
        client.close();
    }
}

example();
```

### TypeScript

```typescript
import { PscClient, SimpleDocumentSet } from 'psc-sdk-kotlin';

async function example() {
    const client = PscClient.production("tu-api-key");
    
    try {
        // Crear sobre...
        const documentSet: SimpleDocumentSet = {
            documentSetName: "Mi Contrato",
            senderMail: "empresa@example.com",
            // ...resto de propiedades
        };
        
        const documentSetId = await client.documentSets.createSimpleDocumentSet(documentSet);
        console.log("Sobre creado:", documentSetId);
    } finally {
        client.close();
    }
}

example();
```

## 🍎 Uso desde Swift/iOS

Después de compilar el framework para iOS, puedes usarlo desde Swift:

```swift
import PscSdk

class PscExample {
    func createDocumentSet() {
        let client = PscClientKt.production(apiKey: "tu-api-key")
        
        // Crear sobre
        let documentSet = SimpleDocumentSet(
            documentSetName: "Mi Contrato",
            description: "Contrato de servicios",
            reference: nil,
            teamId: nil,
            senderName: "Mi Empresa",
            senderMail: "empresa@example.com",
            expirationDaysTimeout: 30,
            ltv: false,
            corporateSignature: nil,
            document: document,
            recipient: recipient
        )
        
        // Crear sobre de forma asíncrona
        PscSdkHelper.createDocumentSet(client: client, documentSet: documentSet) { documentSetId, error in
            if let id = documentSetId {
                print("Sobre creado: \(id)")
            } else if let error = error {
                print("Error: \(error.localizedDescription)")
            }
            
            client.close()
        }
    }
}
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
// Cerrar el cliente cuando ya no se necesite
val client = PscClient.production("api-key")
try {
    // Operaciones con el cliente
    val result = client.documentSets.createSimpleDocumentSet(documentSet)
} finally {
    client.close()
}
```

### Configuración Segura

```kotlin
// ✅ Usar variables de entorno (JVM)
val client = PscClientJvm.fromEnvironment()

// ✅ Usar archivos de configuración
val config = pscConfig {
    apiKey = obtenerApiKeySegura()
    baseUrl = obtenerUrlSegura()
}

// ❌ NO hardcodear credenciales
val config = pscConfig {
    apiKey = "abc123" // ¡NUNCA HAGAS ESTO!
}
```

## 📚 Ejemplos Completos

Ver los directorios:
- `src/jvmMain/kotlin/com/firmar/online/psc/example/` para ejemplos en Kotlin/JVM
- `src/jsMain/kotlin/com/firmar/online/psc/example/` para ejemplos en Kotlin/JS
- `src/iosMain/kotlin/com/firmar/online/psc/example/` para ejemplos en Kotlin/iOS
- `src/main/java/com/firmar/online/psc/example/` para ejemplos en Java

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

- **Email**: soporte@edatalia.com
- **Documentación**: https://docs.firmar.online
- **Issues**: GitHub Issues