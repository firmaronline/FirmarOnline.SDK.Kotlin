# Referencia de la API - PSC SDK Kotlin Multiplatform

Esta documentación proporciona una referencia completa de la API del SDK PSC para Kotlin Multiplatform.

## Índice

- [Cliente PSC](#cliente-psc)
- [Servicios](#servicios)
  - [DocumentSetService](#documentsetservice)
  - [DocumentService](#documentservice)
  - [DeviceService](#deviceservice)
- [Modelos](#modelos)
  - [DocumentSet](#documentset)
  - [Document](#document)
  - [Recipient](#recipient)
  - [Widget](#widget)
- [DSL](#dsl)
- [Utilidades](#utilidades)
  - [Base64Utils](#base64utils)
  - [FileUtils](#fileutils)
- [Excepciones](#excepciones)

## Cliente PSC

El cliente principal para interactuar con la API de PSC.

### PscClient

```kotlin
class PscClient(config: PscConfig)
```

#### Propiedades

| Nombre | Tipo | Descripción |
|--------|------|-------------|
| `documentSets` | `DocumentSetService` | Servicio para gestión de sobres de documentos |
| `documents` | `DocumentService` | Servicio para gestión de documentos |
| `devices` | `DeviceService` | Servicio para gestión de dispositivos |

#### Métodos

| Nombre | Parámetros | Retorno | Descripción |
|--------|------------|---------|-------------|
| `close()` | - | `Unit` | Cierra el cliente y libera recursos |

#### Métodos estáticos

| Nombre | Parámetros | Retorno | Descripción |
|--------|------------|---------|-------------|
| `sandbox(apiKey: String)` | `apiKey`: API key para sandbox | `PscClient` | Crea un cliente para el entorno de sandbox |
| `production(apiKey: String)` | `apiKey`: API key para producción | `PscClient` | Crea un cliente para el entorno de producción |

### PscClientJvm (JVM)

```kotlin
class PscClientJvm(client: PscClient) : AutoCloseable
```

#### Métodos estáticos

| Nombre | Parámetros | Retorno | Descripción |
|--------|------------|---------|-------------|
| `fromEnvironment()` | - | `PscClientJvm` | Crea un cliente desde variables de entorno |

## Servicios

### DocumentSetService

Servicio para gestión de sobres de documentos.

```kotlin
class DocumentSetService(httpClient: HttpClient, config: PscConfig, json: Json)
```

#### Métodos

| Nombre | Parámetros | Retorno | Descripción |
|--------|------------|---------|-------------|
| `createSimpleDocumentSet(documentSet: SimpleDocumentSet)` | `documentSet`: Datos del sobre | `String` | Crea un sobre simple y devuelve su ID |
| `getDocumentSet(documentSetId: String)` | `documentSetId`: ID del sobre | `DocumentSet` | Obtiene información de un sobre |
| `cancelDocumentSet(documentSetId: String)` | `documentSetId`: ID del sobre | `Boolean` | Cancela un sobre |
| `getRecipientAccessUrl(documentSetId: String, recipientId: String)` | `documentSetId`: ID del sobre, `recipientId`: ID del destinatario | `String` | Obtiene URL de acceso para un destinatario |
| `resendNotification(documentSetId: String, recipientId: String)` | `documentSetId`: ID del sobre, `recipientId`: ID del destinatario | `Boolean` | Reenvía notificación a un destinatario |
| `listDocumentSets(page: Int, pageSize: Int, status: String?)` | `page`: Número de página, `pageSize`: Tamaño de página, `status`: Estado opcional | `List<DocumentSet>` | Lista sobres |

### DocumentService

Servicio para gestión de documentos.

```kotlin
class DocumentService(httpClient: HttpClient, config: PscConfig, json: Json)
```

#### Métodos

| Nombre | Parámetros | Retorno | Descripción |
|--------|------------|---------|-------------|
| `getDocument(documentId: String)` | `documentId`: ID del documento | `Document` | Obtiene información de un documento |
| `downloadOriginalDocument(documentId: String)` | `documentId`: ID del documento | `ByteArray` | Descarga un documento original |
| `downloadSignedDocument(documentId: String)` | `documentId`: ID del documento | `ByteArray` | Descarga un documento firmado |
| `downloadEvidenceDocument(documentId: String)` | `documentId`: ID del documento | `ByteArray` | Descarga un documento de evidencias |

### DeviceService

Servicio para gestión de dispositivos.

```kotlin
class DeviceService(httpClient: HttpClient, config: PscConfig, json: Json)
```

#### Métodos

| Nombre | Parámetros | Retorno | Descripción |
|--------|------------|---------|-------------|
| `getUserDevices(userId: String)` | `userId`: ID del usuario | `List<Device>` | Obtiene dispositivos de un usuario |
| `registerDevice(userId: String, deviceInfo: DeviceRegistration)` | `userId`: ID del usuario, `deviceInfo`: Información del dispositivo | `String` | Registra un dispositivo |
| `deleteDevice(userId: String, deviceId: String)` | `userId`: ID del usuario, `deviceId`: ID del dispositivo | `Boolean` | Elimina un dispositivo |

## Modelos

### DocumentSet

```kotlin
data class DocumentSet(
    val documentSetId: String?,
    val documentSetName: String,
    val description: String?,
    val reference: String?,
    val teamId: String?,
    val senderName: String,
    val senderMail: String,
    val expirationDaysTimeout: Int,
    val ltv: Boolean,
    val corporateSignature: Boolean?,
    val statusCode: DocumentSetStatusCode?,
    val creationDate: Instant?,
    val documents: List<Document>?,
    val recipients: List<Recipient>?
)
```

### SimpleDocumentSet

```kotlin
data class SimpleDocumentSet(
    val documentSetName: String,
    val description: String?,
    val reference: String?,
    val teamId: String?,
    val senderName: String,
    val senderMail: String,
    val expirationDaysTimeout: Int,
    val ltv: Boolean,
    val corporateSignature: Boolean?,
    val document: DocumentContent,
    val recipient: SingleDocumentRecipient
)
```

### Document

```kotlin
data class Document(
    val documentId: String?,
    val name: String,
    val pages: Int?,
    val size: Long?,
    val contentType: String?,
    val hash: String?,
    val hashAlgorithm: String?
)
```

### DocumentContent

```kotlin
data class DocumentContent(
    val name: String,
    val b64PDFContent: String
)
```

### Recipient

```kotlin
data class Recipient(
    val recipientId: String?,
    val name: String,
    val email: String,
    val cardId: String?,
    val phoneNumber: String?,
    val deviceId: String?,
    val authType: RecipientAuthenticationType,
    val recipientActions: List<RecipientAction>?
)
```

### SingleDocumentRecipient

```kotlin
data class SingleDocumentRecipient(
    val name: String,
    val email: String,
    val cardId: String?,
    val phoneNumber: String?,
    val deviceId: String?,
    val authType: RecipientAuthenticationType,
    val actionType: RecipientActionType,
    val widget: Widget?,
    val accessCode: String?,
    val attachments: Boolean?
)
```

### Widget

```kotlin
data class Widget(
    val b64Image: String?,
    val customText: String?,
    val rotation: Int?,
    val width: Int,
    val height: Int,
    val page: Int,
    val x: Int,
    val y: Int
)
```

## DSL

El SDK proporciona un DSL para crear sobres de documentos de forma más intuitiva.

### Ejemplo de uso

```kotlin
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
```

## Utilidades

### Base64Utils

Utilidades para trabajar con Base64.

```kotlin
object Base64Utils
```

#### Métodos

| Nombre | Parámetros | Retorno | Descripción |
|--------|------------|---------|-------------|
| `encode(bytes: ByteArray)` | `bytes`: Array de bytes | `String` | Codifica bytes a Base64 |
| `decode(base64: String)` | `base64`: String en Base64 | `ByteArray` | Decodifica Base64 a bytes |
| `isValid(base64: String)` | `base64`: String a validar | `Boolean` | Valida si es Base64 válido |

### FileUtils

Utilidades para trabajar con archivos.

```kotlin
object FileUtils
```

#### Métodos

| Nombre | Parámetros | Retorno | Descripción |
|--------|------------|---------|-------------|
| `detectContentType(filePath: String)` | `filePath`: Ruta del archivo | `String` | Detecta el tipo MIME |
| `fileToBase64(filePath: String)` | `filePath`: Ruta del archivo | `String` | Convierte archivo a Base64 |
| `saveBytes(bytes: ByteArray, filePath: String)` | `bytes`: Bytes a guardar, `filePath`: Ruta del archivo | `Unit` | Guarda bytes en archivo |

## Excepciones

### PscException

Excepción base para todas las excepciones del SDK.

```kotlin
open class PscException(message: String, cause: Throwable? = null) : Exception(message, cause)
```

### PscApiException

Excepción lanzada cuando hay un error en la API.

```kotlin
class PscApiException(
    message: String,
    val statusCode: Int,
    val errorBody: String? = null,
    cause: Throwable? = null
) : PscException(message, cause)
```

### PscNetworkException

Excepción lanzada cuando hay un error de red.

```kotlin
class PscNetworkException(
    message: String,
    cause: Throwable? = null
) : PscException(message, cause)
```

### PscConfigurationException

Excepción lanzada cuando hay un error de configuración.

```kotlin
class PscConfigurationException(
    message: String,
    cause: Throwable? = null
) : PscException(message, cause)
```

### PscSerializationException

Excepción lanzada cuando hay un error de serialización/deserialización.

```kotlin
class PscSerializationException(
    message: String,
    cause: Throwable? = null
) : PscException(message, cause)
```