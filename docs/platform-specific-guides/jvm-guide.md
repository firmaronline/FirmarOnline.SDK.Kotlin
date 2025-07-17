# Guía para JVM (Java/Kotlin)

Esta guía explica cómo usar el SDK PSC en aplicaciones JVM (Java y Kotlin).

## Instalación

### Gradle (Kotlin DSL)

```kotlin
repositories {
    mavenCentral()
    // O si usas el repositorio local
    mavenLocal()
}

dependencies {
    implementation("com.firmar.online:PSC_SDK_Kotlin-jvm:1.0.0")
}
```

### Gradle (Groovy)

```groovy
repositories {
    mavenCentral()
    // O si usas el repositorio local
    mavenLocal()
}

dependencies {
    implementation 'com.firmar.online:PSC_SDK_Kotlin-jvm:1.0.0'
}
```

### Maven

```xml
<dependency>
    <groupId>com.firmar.online</groupId>
    <artifactId>PSC_SDK_Kotlin-jvm</artifactId>
    <version>1.0.0</version>
</dependency>
```

## Uso desde Kotlin

### Configuración del cliente

```kotlin
import com.firmar.online.psc.PscClient
import com.firmar.online.psc.config.pscConfig

// Opción 1: Configuración manual
val config = pscConfig {
    apiKey = "tu-api-key"
    baseUrl = "https://restapi.firmar.online"
    enableLogging = true
}
val client = PscClient(config)

// Opción 2: Cliente preconfigurado para producción
val client = PscClient.production("tu-api-key")

// Opción 3: Cliente preconfigurado para sandbox
val client = PscClient.sandbox("tu-api-key")

// Opción 4: Configuración desde variables de entorno
// Requiere las variables: PSC_API_KEY, PSC_BASE_URL (opcional)
val client = PscClientJvm.fromEnvironment()
```

### Crear un sobre simple

```kotlin
import com.firmar.online.psc.dsl.simpleDocumentSet
import com.firmar.online.psc.model.RecipientActionType
import com.firmar.online.psc.util.FileUtils
import kotlinx.coroutines.runBlocking

runBlocking {
    // Crear sobre usando el DSL
    val documentSet = simpleDocumentSet {
        documentSetName = "Mi Contrato"
        description = "Contrato de servicios"
        senderName = "Mi Empresa"
        senderMail = "empresa@example.com"
        
        document {
            name = "contrato.pdf"
            b64PDFContent = FileUtils.fileToBase64("contrato.pdf")
        }
        
        recipient {
            name = "Juan Pérez"
            email = "juan@example.com"
            actionType = RecipientActionType.BIO_SIGNATURE
            
            widget {
                page = 1
                position(100, 200)
                size(200, 50)
                textLine("Firmado digitalmente")
            }
        }
    }
    
    // Enviar a la API
    val documentSetId = client.documentSets.createSimpleDocumentSet(documentSet)
    println("Sobre creado con ID: $documentSetId")
}
```

### Consultar un sobre

```kotlin
runBlocking {
    val documentSet = client.documentSets.getDocumentSet(documentSetId)
    
    println("Sobre: ${documentSet.documentSetName}")
    println("Estado: ${documentSet.statusCode}")
    println("Fecha de creación: ${documentSet.creationDate}")
    
    documentSet.recipients?.forEach { recipient ->
        println("Destinatario: ${recipient.name} (${recipient.email})")
        recipient.recipientActions?.forEach { action ->
            println("  - Acción: ${action.actionType}, Estado: ${action.actionStatus}")
        }
    }
}
```

### Descargar un documento firmado

```kotlin
runBlocking {
    val bytes = client.documents.downloadSignedDocument(documentId)
    FileUtils.saveBytes(bytes, "documento_firmado.pdf")
}
```

### Manejo de errores

```kotlin
import com.firmar.online.psc.exception.*

runBlocking {
    try {
        val documentSetId = client.documentSets.createSimpleDocumentSet(documentSet)
        // ...
    } catch (e: PscApiException) {
        println("Error de API: ${e.message}")
        println("Código HTTP: ${e.statusCode}")
        println("Detalles: ${e.errorBody}")
    } catch (e: PscNetworkException) {
        println("Error de red: ${e.message}")
    } catch (e: PscException) {
        println("Error general: ${e.message}")
    }
}
```

### Gestión de recursos

```kotlin
// Opción 1: Cerrar manualmente
val client = PscClient.production("tu-api-key")
try {
    // Usar el cliente...
} finally {
    client.close()
}

// Opción 2: Usar AutoCloseable (solo JVM)
PscClientJvm(PscClient.production("tu-api-key")).use { client ->
    // Usar el cliente...
}
```

## Uso desde Java

### Configuración del cliente

```java
import com.firmar.online.psc.java.PscClientJava;

// Opción 1: Cliente preconfigurado para producción
PscClientJava client = PscClientJava.production("tu-api-key");

// Opción 2: Cliente preconfigurado para sandbox
PscClientJava client = PscClientJava.sandbox("tu-api-key");

// Opción 3: Configuración desde variables de entorno
// Requiere las variables: PSC_API_KEY, PSC_BASE_URL (opcional)
PscClientJava client = PscClientJava.fromEnvironment();
```

### Crear un sobre simple

```java
import com.firmar.online.psc.java.PscClientJava;
import com.firmar.online.psc.model.*;
import com.firmar.online.psc.util.FileUtils;
import java.util.concurrent.CompletableFuture;

// Crear documento
DocumentContent document = new DocumentContent(
    "contrato.pdf",
    FileUtils.fileToBase64("contrato.pdf")
);

// Crear widget
Widget widget = new Widget(
    null,                      // b64Image
    "Firmado digitalmente",    // customText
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

// Enviar a la API
CompletableFuture<String> future = client.getDocumentSets().createSimpleDocumentSet(documentSet);

// Opción 1: Manejar resultado de forma asíncrona
future.thenAccept(documentSetId -> {
    System.out.println("Sobre creado con ID: " + documentSetId);
}).exceptionally(ex -> {
    System.err.println("Error: " + ex.getMessage());
    return null;
});

// Opción 2: Esperar resultado de forma síncrona
try {
    String documentSetId = future.get();
    System.out.println("Sobre creado con ID: " + documentSetId);
} catch (Exception e) {
    System.err.println("Error: " + e.getMessage());
}
```

### Consultar un sobre

```java
client.getDocumentSets().getDocumentSet(documentSetId)
    .thenAccept(documentSet -> {
        System.out.println("Sobre: " + documentSet.getDocumentSetName());
        System.out.println("Estado: " + documentSet.getStatusCode());
        System.out.println("Fecha de creación: " + documentSet.getCreationDate());
        
        if (documentSet.getRecipients() != null) {
            for (Recipient recipient : documentSet.getRecipients()) {
                System.out.println("Destinatario: " + recipient.getName() + " (" + recipient.getEmail() + ")");
                
                if (recipient.getRecipientActions() != null) {
                    for (RecipientAction action : recipient.getRecipientActions()) {
                        System.out.println("  - Acción: " + action.getActionType() + ", Estado: " + action.getActionStatus());
                    }
                }
            }
        }
    });
```

### Descargar un documento firmado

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

### Manejo de errores

```java
future.thenAccept(documentSetId -> {
    System.out.println("Sobre creado con ID: " + documentSetId);
}).exceptionally(ex -> {
    if (ex.getCause() instanceof com.firmar.online.psc.exception.PscApiException) {
        com.firmar.online.psc.exception.PscApiException apiEx = 
            (com.firmar.online.psc.exception.PscApiException) ex.getCause();
        System.err.println("Error de API: " + apiEx.getMessage());
        System.err.println("Código HTTP: " + apiEx.getStatusCode());
        System.err.println("Detalles: " + apiEx.getErrorBody());
    } else if (ex.getCause() instanceof com.firmar.online.psc.exception.PscNetworkException) {
        System.err.println("Error de red: " + ex.getCause().getMessage());
    } else {
        System.err.println("Error general: " + ex.getMessage());
    }
    return null;
});
```

### Gestión de recursos

```java
// Usar try-with-resources
try (PscClientJava client = PscClientJava.production("tu-api-key")) {
    // Usar el cliente...
}
```