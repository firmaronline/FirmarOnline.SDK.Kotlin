# Guía de inicio rápido - PSC SDK Kotlin Multiplatform

Esta guía te ayudará a comenzar a usar el SDK PSC en diferentes plataformas.

## Requisitos previos

- JDK 8 o superior
- Gradle 7.0 o superior
- Node.js y npm (para JavaScript)
- Xcode (para iOS)

## Instalación

### JVM (Java/Kotlin)

#### Gradle (Kotlin DSL)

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

#### Gradle (Groovy)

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

#### Maven

```xml
<dependency>
    <groupId>com.firmar.online</groupId>
    <artifactId>PSC_SDK_Kotlin-jvm</artifactId>
    <version>1.0.0</version>
</dependency>
```

### JavaScript

```html
<script src="PSC_SDK_Kotlin.js"></script>
```

O usando npm:

```bash
npm install psc-sdk-kotlin
```

```javascript
import { PscClient } from 'psc-sdk-kotlin';
```

### iOS/Swift

1. Añade el framework a tu proyecto Xcode
2. Importa el módulo en tu código Swift:

```swift
import PscSdk
```

## Uso básico

### JVM (Kotlin)

```kotlin
import com.firmar.online.psc.PscClient
import kotlinx.coroutines.runBlocking

fun main() = runBlocking {
    // Crear cliente
    val client = PscClient.production("tu-api-key")
    
    try {
        // Crear sobre simple
        val documentSet = /* ... */
        val documentSetId = client.documentSets.createSimpleDocumentSet(documentSet)
        
        // Obtener información del sobre
        val info = client.documentSets.getDocumentSet(documentSetId)
        
    } finally {
        // Cerrar cliente
        client.close()
    }
}
```

### JVM (Java)

```java
import com.firmar.online.psc.java.PscClientJava;
import java.util.concurrent.CompletableFuture;

public class Example {
    public static void main(String[] args) {
        // Crear cliente
        PscClientJava client = PscClientJava.production("tu-api-key");
        
        try {
            // Crear sobre simple
            CompletableFuture<String> future = client.getDocumentSets().createSimpleDocumentSet(documentSet);
            String documentSetId = future.get();
            
            // Obtener información del sobre
            client.getDocumentSets().getDocumentSet(documentSetId)
                .thenAccept(info -> {
                    System.out.println("Sobre: " + info.getDocumentSetName());
                });
                
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // Cerrar cliente
            client.close();
        }
    }
}
```

### JavaScript

```javascript
async function example() {
    // Crear cliente
    const client = PSC_SDK_Kotlin.com.firmar.online.psc.PscClient.Companion.production('tu-api-key');
    
    try {
        // Crear sobre simple
        const documentSetId = await client.documentSets.createSimpleDocumentSet(documentSet);
        
        // Obtener información del sobre
        const info = await client.documentSets.getDocumentSet(documentSetId);
        console.log('Sobre:', info);
        
    } catch (error) {
        console.error('Error:', error);
    } finally {
        // Cerrar cliente
        client.close();
    }
}
```

### iOS/Swift

```swift
import PscSdk

func example() {
    // Crear cliente
    let client = PscClientKt.production(apiKey: "tu-api-key")
    
    // Usar el cliente
    // ...
    
    // Cerrar cliente
    client.close()
}
```

## Ejemplos

El SDK incluye ejemplos para diferentes plataformas:

- **JVM**: `examples/jvm-example`
- **JavaScript**: `examples/js-example`

Para ejecutar los ejemplos:

1. Publica el SDK en el repositorio local: `./publish-local.bat`
2. Ejecuta el ejemplo JVM: `./run-jvm-example.bat`
3. Para el ejemplo JavaScript, abre `examples/js-example/index.html` en un navegador

## Documentación

Para más información, consulta la documentación completa en la carpeta `docs/`.