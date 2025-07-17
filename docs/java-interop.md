# Uso del SDK PSC desde Java

Esta guía explica cómo utilizar el SDK PSC Kotlin desde código Java, aprovechando la interoperabilidad entre ambos lenguajes.

## Índice

- [Introducción](#introducción)
- [Configuración](#configuración)
- [Creación del Cliente](#creación-del-cliente)
- [Operaciones Básicas](#operaciones-básicas)
- [Manejo de Respuestas Asíncronas](#manejo-de-respuestas-asíncronas)
- [Manejo de Errores](#manejo-de-errores)
- [Ejemplos Completos](#ejemplos-completos)
- [Mejores Prácticas](#mejores-prácticas)
- [Solución de Problemas](#solución-de-problemas)

## Introducción

El SDK PSC está implementado en Kotlin, pero incluye adaptadores específicos para Java que convierten las corrutinas de Kotlin en `CompletableFuture`, permitiendo un uso natural desde código Java.

### Ventajas de usar el SDK desde Java

- API asíncrona moderna con `CompletableFuture`
- Tipado fuerte y seguridad de tipos
- Manejo de errores robusto
- Compatibilidad con Java 8+
- Documentación completa

## Configuración

### Requisitos

- Java 8 o superior
- Gradle o Maven

### Dependencias

#### Gradle

```gradle
dependencies {
    implementation 'com.firmar.online:psc-sdk-kotlin:1.0.0'
}
```

#### Maven

```xml
<dependency>
    <groupId>com.firmar.online</groupId>
    <artifactId>psc-sdk-kotlin</artifactId>
    <version>1.0.0</version>
</dependency>
```

## Creación del Cliente

El SDK proporciona una clase específica para Java llamada `PscClientJava` que envuelve el cliente Kotlin y proporciona una API adaptada para Java.

### Métodos de Fábrica

```java
// Cliente para producción
PscClientJava client = PscClientJava.production("tu-api-key");

// Cliente para sandbox/desarrollo
PscClientJava client = PscClientJava.sandbox("tu-api-key");

// Cliente desde variables de entorno
PscClientJava client = PscClientJava.fromEnvironment();
```

### Configuración Personalizada

```java
import com.firmar.online.psc.config.PscConfig;

// Crear configuración
PscConfig config = PscConfig.production("tu-api-key");

// O configuración más detallada
PscConfig config = new PscConfig(
    "https://restapi.firmar.online", // baseUrl
    "tu-api-key",                    // apiKey
    null,                            // bearerToken
    30000L,                          // connectTimeoutMs
    60000L,                          // requestTimeoutMs
    true                             // enableLogging
);

// Crear cliente con la configuración
PscClientJava client = PscClientJava.create(config);
```

### Gestión de Recursos

Es importante cerrar el cliente cuando ya no se necesite para liberar recursos:

```java
// Opción 1: Cierre explícito
client.close();

// Opción 2: Try-with-resources (recomendado)
try (PscClientJava client = PscClientJava.production("tu-api-key")) {
    // Usar el cliente
}
```

## Operaciones Básicas

### Acceso a los Servicios

El cliente proporciona acceso a tres servicios principales:

```java
// Servicio de sobres de documentos
DocumentSetServiceJava documentSets = client.getDocumentSets();

// Servicio de documentos
DocumentServiceJava documents = client.getDocuments();

// Servicio de dispositivos
DeviceServiceJava devices = client.getDevices();
```

### Crear un Sobre Simple

```java
// Crear documento
DocumentContent document = new DocumentContent(
    "contrato.pdf",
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
    null,                      // accessCode
    null,                      // attachments
    RecipientAuthenticationType.BASIC, // authType
    RecipientActionType.BIO_SIGNATURE, // actionType
    widget                     // widget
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
```

### Consultar Estado del Sobre

```java
CompletableFuture<DocumentSetInfo> future = client.getDocumentSets().getDocumentSet(documentSetId);
```

### Descargar Documento Firmado

```java
CompletableFuture<byte[]> future = client.getDocuments().downloadSignedDocument(documentSetId, documentId);
```

## Manejo de Respuestas Asíncronas

Todas las operaciones devuelven un `CompletableFuture` que puede manejarse de varias formas:

### Espera Síncrona (Bloqueante)

```java
try {
    String documentSetId = client.getDocumentSets().createSimpleDocumentSet(documentSet).get();
    System.out.println("Sobre creado: " + documentSetId);
} catch (InterruptedException | ExecutionException e) {
    System.err.println("Error: " + e.getMessage());
}
```

### Callbacks (No Bloqueante)

```java
client.getDocumentSets().createSimpleDocumentSet(documentSet)
    .thenAccept(documentSetId -> {
        System.out.println("Sobre creado: " + documentSetId);
    })
    .exceptionally(ex -> {
        System.err.println("Error: " + ex.getMessage());
        return null;
    });
```

### Composición de Operaciones

```java
client.getDocumentSets().createSimpleDocumentSet(documentSet)
    .thenCompose(documentSetId -> {
        System.out.println("Sobre creado: " + documentSetId);
        return client.getDocumentSets().getDocumentSet(documentSetId);
    })
    .thenAccept(info -> {
        System.out.println("Estado: " + info.getStatusCode());
    })
    .exceptionally(ex -> {
        System.err.println("Error: " + ex.getMessage());
        return null;
    });
```

### Operaciones en Paralelo

```java
CompletableFuture<String> future1 = client.getDocumentSets().createSimpleDocumentSet(documentSet1);
CompletableFuture<String> future2 = client.getDocumentSets().createSimpleDocumentSet(documentSet2);

CompletableFuture.allOf(future1, future2)
    .thenRun(() -> {
        try {
            System.out.println("Sobre 1: " + future1.get());
            System.out.println("Sobre 2: " + future2.get());
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    });
```

## Manejo de Errores

Las excepciones de Kotlin se convierten en excepciones de Java que pueden capturarse normalmente:

```java
try {
    String documentSetId = client.getDocumentSets().createSimpleDocumentSet(documentSet).get();
    System.out.println("Sobre creado: " + documentSetId);
} catch (ExecutionException e) {
    if (e.getCause().getClass().getName().contains("PscApiException")) {
        System.err.println("Error de API: " + e.getCause().getMessage());
    } else if (e.getCause().getClass().getName().contains("PscNetworkException")) {
        System.err.println("Error de red: " + e.getCause().getMessage());
    } else {
        System.err.println("Error desconocido: " + e.getMessage());
    }
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
    System.err.println("Operación interrumpida");
}
```

## Ejemplos Completos

### Flujo de Trabajo Completo

```java
import com.firmar.online.psc.java.PscClientJava;
import com.firmar.online.psc.model.*;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.concurrent.CompletableFuture;

public class CompleteWorkflowExample {
    public static void main(String[] args) {
        try (PscClientJava client = PscClientJava.production("tu-api-key")) {
            // 1. Crear sobre
            SimpleDocumentSet documentSet = createDocumentSet();
            
            client.getDocumentSets().createSimpleDocumentSet(documentSet)
                .thenCompose(documentSetId -> {
                    System.out.println("Sobre creado: " + documentSetId);
                    
                    // 2. Obtener URL del sobre
                    return client.getDocumentSets().getDocumentSetUrl(documentSetId)
                        .thenApply(url -> {
                            System.out.println("URL del sobre: " + url);
                            return documentSetId;
                        });
                })
                .thenCompose(documentSetId -> {
                    // 3. Monitorear estado
                    return client.getDocumentSets().getDocumentSet(documentSetId)
                        .thenApply(info -> {
                            System.out.println("Estado: " + info.getStatusCode());
                            return info;
                        });
                })
                .exceptionally(ex -> {
                    System.err.println("Error: " + ex.getMessage());
                    return null;
                })
                .join(); // Esperar a que termine (solo para el ejemplo)
        }
    }
    
    private static SimpleDocumentSet createDocumentSet() {
        // Implementación similar a ejemplos anteriores
        // ...
    }
}
```

## Mejores Prácticas

### Gestión de Recursos

- Siempre cierre el cliente cuando termine de usarlo
- Use try-with-resources para garantizar el cierre automático
- No cree múltiples instancias del cliente innecesariamente

### Rendimiento

- Reutilice el cliente para múltiples operaciones
- Use operaciones en paralelo cuando sea posible
- Evite bloquear el hilo principal con `.get()`

### Seguridad

- No hardcodee las API keys en el código
- Use variables de entorno o archivos de configuración seguros
- Valide los datos de entrada antes de enviarlos a la API

## Solución de Problemas

### Problemas Comunes

#### CompletableFuture Nunca Completa

Asegúrese de que está ejecutando el código en un entorno que permita operaciones de red y que la API sea accesible.

#### Errores de Autenticación

Verifique que la API key es correcta y que está utilizando el entorno correcto (producción o sandbox).

#### Errores de Serialización

Asegúrese de que todos los campos obligatorios están configurados correctamente en los objetos de modelo.

### Depuración

Para habilitar el logging detallado:

```java
PscConfig config = PscConfig.production("tu-api-key");
config.setEnableLogging(true);
PscClientJava client = PscClientJava.create(config);
```

## Recursos Adicionales

- [Documentación de la API REST](https://docs.firmar.online)
- [Ejemplos de Código](https://github.com/firmar-online/psc-sdk-kotlin/examples)
- [Guía de Migración desde SDK Java](docs/migration-guide.md)