# Guía para iOS/Swift

Esta guía explica cómo usar el SDK PSC en aplicaciones iOS/Swift.

## Instalación

### CocoaPods

```ruby
pod 'PscSdk', :git => 'https://github.com/firmar-online/psc-sdk-kotlin.git'
```

### Swift Package Manager

```swift
dependencies: [
    .package(url: "https://github.com/firmar-online/psc-sdk-kotlin.git", from: "1.0.0")
]
```

### Manual

1. Compila el framework para iOS:
   ```bash
   ./gradlew :iosArm64MainBinaries
   ```

2. Añade el framework generado a tu proyecto Xcode:
   - Arrastra el archivo `build/bin/iosArm64/releaseFramework/PscSdk.framework` a tu proyecto Xcode
   - Asegúrate de que está seleccionado "Copy items if needed" y "Create groups"
   - Añade el framework a "Embedded Binaries" en la configuración del target

## Uso desde Swift

### Configuración del cliente

```swift
import PscSdk

// Opción 1: Cliente preconfigurado para producción
let client = PscClientKt.production(apiKey: "tu-api-key")

// Opción 2: Cliente preconfigurado para sandbox
let client = PscClientKt.sandbox(apiKey: "tu-api-key")

// Opción 3: Configuración manual
let config = PscConfigKt.pscConfig { builder in
    builder.baseUrl = "https://restapi.firmar.online"
    builder.apiKey = "tu-api-key"
    builder.enableLogging = true
}
let client = PscClient(config: config)
```

### Crear un sobre simple

```swift
import PscSdk
import Foundation

// Crear sobre usando el DSL
let documentSet = PscDslKt.simpleDocumentSet { builder in
    builder.documentSetName = "Mi Contrato"
    builder.description = "Contrato de servicios"
    builder.senderName = "Mi Empresa"
    builder.senderMail = "empresa@example.com"
    
    builder.document { docBuilder in
        docBuilder.name = "contrato.pdf"
        docBuilder.b64PDFContent = FileUtilsKt.fileToBase64(filePath: "contrato.pdf")
    }
    
    builder.recipient { recipientBuilder in
        recipientBuilder.name = "Juan Pérez"
        recipientBuilder.email = "juan@example.com"
        recipientBuilder.actionType = RecipientActionType.bioSignature
        
        recipientBuilder.widget { widgetBuilder in
            widgetBuilder.page = 1
            widgetBuilder.position(x: 100, y: 200)
            widgetBuilder.size(width: 200, height: 50)
            widgetBuilder.textLine(text: "Firmado digitalmente")
        }
    }
}

// Crear helper para manejar las corrutinas de Kotlin
class PscHelper {
    static func createDocumentSet(client: PscClient, documentSet: SimpleDocumentSet, completion: @escaping (String?, Error?) -> Void) {
        PscCoroutineScope().launch { scope in
            do {
                let documentSetId = try await(client.documentSets.createSimpleDocumentSet(documentSet: documentSet))
                completion(documentSetId, nil)
            } catch {
                completion(nil, error)
            }
        }
    }
    
    static func getDocumentSet(client: PscClient, documentSetId: String, completion: @escaping (DocumentSet?, Error?) -> Void) {
        PscCoroutineScope().launch { scope in
            do {
                let documentSet = try await(client.documentSets.getDocumentSet(documentSetId: documentSetId))
                completion(documentSet, nil)
            } catch {
                completion(nil, error)
            }
        }
    }
    
    static func downloadSignedDocument(client: PscClient, documentId: String, completion: @escaping (Data?, Error?) -> Void) {
        PscCoroutineScope().launch { scope in
            do {
                let bytes = try await(client.documents.downloadSignedDocument(documentId: documentId))
                completion(Data(bytes), nil)
            } catch {
                completion(nil, error)
            }
        }
    }
}

// Usar el helper
PscHelper.createDocumentSet(client: client, documentSet: documentSet) { documentSetId, error in
    if let documentSetId = documentSetId {
        print("Sobre creado con ID: \(documentSetId)")
    } else if let error = error {
        print("Error: \(error.localizedDescription)")
    }
}
```

### Consultar un sobre

```swift
PscHelper.getDocumentSet(client: client, documentSetId: documentSetId) { documentSet, error in
    if let documentSet = documentSet {
        print("Sobre: \(documentSet.documentSetName)")
        print("Estado: \(documentSet.statusCode?.name ?? "Desconocido")")
        print("Fecha de creación: \(documentSet.creationDate?.description ?? "Desconocida")")
        
        if let recipients = documentSet.recipients {
            print("Destinatarios:")
            for recipient in recipients {
                print("  - \(recipient.name) (\(recipient.email))")
                
                if let actions = recipient.recipientActions {
                    for action in actions {
                        print("    └─ Acción: \(action.actionType.name) - Estado: \(action.actionStatus?.name ?? "Desconocido")")
                    }
                }
            }
        }
    } else if let error = error {
        print("Error: \(error.localizedDescription)")
    }
}
```

### Descargar un documento firmado

```swift
PscHelper.downloadSignedDocument(client: client, documentId: documentId) { data, error in
    if let data = data {
        do {
            try data.write(to: URL(fileURLWithPath: "documento_firmado.pdf"))
            print("Documento guardado correctamente")
        } catch {
            print("Error al guardar: \(error.localizedDescription)")
        }
    } else if let error = error {
        print("Error: \(error.localizedDescription)")
    }
}
```

### Manejo de errores

```swift
PscHelper.createDocumentSet(client: client, documentSet: documentSet) { documentSetId, error in
    if let documentSetId = documentSetId {
        print("Sobre creado con ID: \(documentSetId)")
    } else if let error = error {
        if let apiError = error as? PscApiException {
            print("Error de API: \(apiError.message)")
            print("Código HTTP: \(apiError.statusCode)")
            if let errorBody = apiError.errorBody {
                print("Detalles: \(errorBody)")
            }
        } else if let networkError = error as? PscNetworkException {
            print("Error de red: \(networkError.message)")
        } else {
            print("Error general: \(error.localizedDescription)")
        }
    }
}
```

### Gestión de recursos

```swift
// Cerrar cliente cuando ya no se necesite
func closeClient() {
    client.close()
    print("Cliente cerrado")
}

// Ejemplo de uso con defer
func example() {
    let client = PscClientKt.production(apiKey: "tu-api-key")
    defer {
        client.close()
    }
    
    // Usar el cliente...
}
```

## Ejemplo completo

```swift
import UIKit
import PscSdk

class ViewController: UIViewController {
    
    var client: PscClient?
    var documentSetId: String?
    
    override func viewDidLoad() {
        super.viewDidLoad()
        
        // Crear cliente
        client = PscClientKt.sandbox(apiKey: "tu-api-key")
    }
    
    @IBAction func createDocumentSetTapped(_ sender: UIButton) {
        guard let client = client else { return }
        
        // Crear sobre usando el DSL
        let documentSet = PscDslKt.simpleDocumentSet { builder in
            builder.documentSetName = "Mi Contrato"
            builder.description = "Contrato de servicios"
            builder.senderName = "Mi Empresa"
            builder.senderMail = "empresa@example.com"
            
            builder.document { docBuilder in
                docBuilder.name = "contrato.pdf"
                // Usar un PDF de ejemplo en Base64
                docBuilder.b64PDFContent = "JVBERi0xLjMNCiXi48/TDQoNCjEgMCBvYmoNCjw8DQovVHlwZSAvQ2F0YWxvZw0KL091dGxpbmVzIDIgMCBSDQovUGFnZXMgMyAwIFINCj4+DQplbmRvYmoNCg0KMiAwIG9iag0KPDwNCi9UeXBlIC9PdXRsaW5lcw0KL0NvdW50IDANCj4+DQplbmRvYmoNCg0KMyAwIG9iag0KPDwNCi9UeXBlIC9QYWdlcw0KL0NvdW50IDINCi9LaWRzIFsgNCAwIFIgNiAwIFIgXSANCj4+DQplbmRvYmoNCg0KNCAwIG9iag0KPDwNCi9UeXBlIC9QYWdlDQovUGFyZW50IDMgMCBSDQovUmVzb3VyY2VzIDw8DQovRm9udCA8PA0KL0YxIDkgMCBSIA0KPj4NCi9Qcm9jU2V0IDggMCBSDQo+Pg0KL01lZGlhQm94IFswIDAgNjEyLjAwMDAgNzkyLjAwMDBdDQovQ29udGVudHMgNSAwIFINCj4+DQplbmRvYmoNCg0KNSAwIG9iag0KPDwgL0xlbmd0aCAxMDc0ID4+DQpzdHJlYW0NCjIgSg0KQlQNCjAgMCAwIHJnDQovRjEgMDAyNyBUZg0KNTcuMzc1MCA3MjIuMjgwMCBUZA0KKCBBIFNpbXBsZSBQREYgRmlsZSApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY4OC42MDgwIFRkDQooIFRoaXMgaXMgYSBzbWFsbCBkZW1vbnN0cmF0aW9uIC5wZGYgZmlsZSAtICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNjY0LjcwNDAgVGQNCigganVzdCBmb3IgdXNlIGluIHRoZSBWaXJ0dWFsIE1lY2hhbmljcyB0dXRvcmlhbHMuIE1vcmUgdGV4dC4gQW5kIG1vcmUgKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA2NTIuNzUyMCBUZA0KKCB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDYyOC44NDgwIFRkDQooIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNjE2Ljg5NjAgVGQNCiggdGV4dC4gQW5kIG1vcmUgdGV4dC4gQm9yaW5nLCB6enp6ei4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNjA0Ljk0NDAgVGQNCiggbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDU5Mi45OTIwIFRkDQooIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlIHRleHQuICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNTY5LjA4ODAgVGQNCiggQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA1NTcuMTM2MCBUZA0KKCB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBFdmVuIG1vcmUuIENvbnRpbnVlZCBvbiBwYWdlIDIgLi4uKSBUag0KRVQNCmVuZHN0cmVhbQ0KZW5kb2JqDQoNCjYgMCBvYmoNCjw8DQovVHlwZSAvUGFnZQ0KL1BhcmVudCAzIDAgUg0KL1Jlc291cmNlcyA8PA0KL0ZvbnQgPDwNCi9GMSA5IDAgUiANCj4+DQovUHJvY1NldCA4IDAgUg0KPj4NCi9NZWRpYUJveCBbMCAwIDYxMi4wMDAwIDc5Mi4wMDAwXQ0KL0NvbnRlbnRzIDcgMCBSDQo+Pg0KZW5kb2JqDQoNCjcgMCBvYmoNCjw8IC9MZW5ndGggNjc2ID4+DQpzdHJlYW0NCjIgSg0KQlQNCjAgMCAwIHJnDQovRjEgMDAyNyBUZg0KNTcuMzc1MCA3MjIuMjgwMCBUZA0KKCBTaW1wbGUgUERGIEZpbGUgMiApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY4OC42MDgwIFRkDQooIC4uLmNvbnRpbnVlZCBmcm9tIHBhZ2UgMS4gWWV0IG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA2NzYuNjU2MCBUZA0KKCBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY2NC43MDQwIFRkDQooIHRleHQuIE9oLCBob3cgYm9yaW5nIHR5cGluZyB0aGlzIHN0dWZmLiBCdXQgbm90IGFzIGJvcmluZyBhcyB3YXRjaGluZyApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY1Mi43NTIwIFRkDQooIHBhaW50IGRyeS4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA2NDAuODAwMCBUZA0KKCBCb3JpbmcuICBNb3JlLCBhIGxpdHRsZSBtb3JlIHRleHQuIFRoZSBlbmQsIGFuZCBqdXN0IGFzIHdlbGwuICkgVGoNCkVUDQplbmRzdHJlYW0NCmVuZG9iag0KDQo4IDAgb2JqDQpbL1BERiAvVGV4dF0NCmVuZG9iag0KDQo5IDAgb2JqDQo8PA0KL1R5cGUgL0ZvbnQNCi9TdWJ0eXBlIC9UeXBlMQ0KL05hbWUgL0YxDQovQmFzZUZvbnQgL0hlbHZldGljYQ0KL0VuY29kaW5nIC9XaW5BbnNpRW5jb2RpbmcNCj4+DQplbmRvYmoNCg0KMTAgMCBvYmoNCjw8DQovQ3JlYXRvciAoUmF2ZSBcKGh0dHA6Ly93d3cubmV2cm9uYS5jb20vcmF2ZVwpKQ0KL1Byb2R1Y2VyIChOZXZyb25hIERlc2lnbnMpDQovQ3JlYXRpb25EYXRlIChEOjIwMDYwMzAxMDcyODI2KQ0KPj4NCmVuZG9iag0KDQp4cmVmDQowIDExDQowMDAwMDAwMDAwIDY1NTM1IGYNCjAwMDAwMDAwMTkgMDAwMDAgbg0KMDAwMDAwMDA5MyAwMDAwMCBuDQowMDAwMDAwMTQ3IDAwMDAwIG4NCjAwMDAwMDAyMjIgMDAwMDAgbg0KMDAwMDAwMDM5MCAwMDAwMCBuDQowMDAwMDAxNTIyIDAwMDAwIG4NCjAwMDAwMDE2OTAgMDAwMDAgbg0KMDAwMDAwMjQyMyAwMDAwMCBuDQowMDAwMDAyNDU2IDAwMDAwIG4NCjAwMDAwMDI1NzQgMDAwMDAgbg0KDQp0cmFpbGVyDQo8PA0KL1NpemUgMTENCi9Sb290IDEgMCBSDQovSW5mbyAxMCAwIFINCj4+DQoNCnN0YXJ0eHJlZg0KMjcxNA0KJSVFT0YNCg=="
            }
            
            builder.recipient { recipientBuilder in
                recipientBuilder.name = "Juan Pérez"
                recipientBuilder.email = "juan@example.com"
                recipientBuilder.actionType = RecipientActionType.bioSignature
                
                recipientBuilder.widget { widgetBuilder in
                    widgetBuilder.page = 1
                    widgetBuilder.position(x: 100, y: 200)
                    widgetBuilder.size(width: 200, height: 50)
                    widgetBuilder.textLine(text: "Firmado digitalmente")
                }
            }
        }
        
        // Crear sobre
        PscHelper.createDocumentSet(client: client, documentSet: documentSet) { [weak self] documentSetId, error in
            if let documentSetId = documentSetId {
                self?.documentSetId = documentSetId
                self?.showAlert(title: "Éxito", message: "Sobre creado con ID: \(documentSetId)")
            } else if let error = error {
                self?.showAlert(title: "Error", message: error.localizedDescription)
            }
        }
    }
    
    @IBAction func getDocumentSetTapped(_ sender: UIButton) {
        guard let client = client, let documentSetId = documentSetId else {
            showAlert(title: "Error", message: "Primero debe crear un sobre")
            return
        }
        
        PscHelper.getDocumentSet(client: client, documentSetId: documentSetId) { [weak self] documentSet, error in
            if let documentSet = documentSet {
                var message = "Sobre: \(documentSet.documentSetName)\n"
                message += "Estado: \(documentSet.statusCode?.name ?? "Desconocido")\n"
                message += "Fecha creación: \(documentSet.creationDate?.description ?? "Desconocida")\n"
                
                if let recipients = documentSet.recipients {
                    message += "\nDestinatarios:\n"
                    for recipient in recipients {
                        message += "- \(recipient.name) (\(recipient.email))\n"
                    }
                }
                
                self?.showAlert(title: "Información del sobre", message: message)
            } else if let error = error {
                self?.showAlert(title: "Error", message: error.localizedDescription)
            }
        }
    }
    
    func showAlert(title: String, message: String) {
        let alert = UIAlertController(title: title, message: message, preferredStyle: .alert)
        alert.addAction(UIAlertAction(title: "OK", style: .default))
        present(alert, animated: true)
    }
    
    deinit {
        client?.close()
    }
}

// Helper para manejar las corrutinas de Kotlin
class PscHelper {
    static func createDocumentSet(client: PscClient, documentSet: SimpleDocumentSet, completion: @escaping (String?, Error?) -> Void) {
        // Implementación del helper...
    }
    
    static func getDocumentSet(client: PscClient, documentSetId: String, completion: @escaping (DocumentSet?, Error?) -> Void) {
        // Implementación del helper...
    }
}

// Clase para manejar las corrutinas de Kotlin
class PscCoroutineScope {
    func launch(block: @escaping (PscCoroutineScope) -> Void) {
        // Implementación...
    }
}

// Función para manejar las corrutinas de Kotlin
func await<T>(_ block: @escaping () async throws -> T) throws -> T {
    // Implementación...
    fatalError("Esta función debe ser implementada para manejar las corrutinas de Kotlin")
}
```