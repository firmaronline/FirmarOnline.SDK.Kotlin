# Guía para JavaScript

Esta guía explica cómo usar el SDK PSC en aplicaciones JavaScript.

## Instalación

### HTML directo

```html
<script src="PSC_SDK_Kotlin.js"></script>
```

### NPM

```bash
npm install psc-sdk-kotlin
```

```javascript
import { PscClient } from 'psc-sdk-kotlin';
```

## Uso desde JavaScript

### Configuración del cliente

```javascript
// Opción 1: Cliente preconfigurado para producción
const client = PSC_SDK_Kotlin.com.firmar.online.psc.PscClient.Companion.production('tu-api-key');

// Opción 2: Cliente preconfigurado para sandbox
const client = PSC_SDK_Kotlin.com.firmar.online.psc.PscClient.Companion.sandbox('tu-api-key');

// Opción 3: Configuración manual
const config = {
    baseUrl: 'https://restapi.firmar.online',
    apiKey: 'tu-api-key',
    enableLogging: true
};
const client = new PSC_SDK_Kotlin.com.firmar.online.psc.PscClient(config);
```

### Crear un sobre simple

```javascript
// Crear sobre
const documentSet = {
    documentSetName: 'Mi Contrato',
    description: 'Contrato de servicios',
    senderName: 'Mi Empresa',
    senderMail: 'empresa@example.com',
    expirationDaysTimeout: 30,
    ltv: false,
    document: {
        name: 'contrato.pdf',
        b64PDFContent: 'base64-content-here'
    },
    recipient: {
        name: 'Juan Pérez',
        email: 'juan@example.com',
        authType: PSC_SDK_Kotlin.com.firmar.online.psc.model.RecipientAuthenticationType.BASIC,
        actionType: PSC_SDK_Kotlin.com.firmar.online.psc.model.RecipientActionType.BIO_SIGNATURE,
        widget: {
            width: 200,
            height: 50,
            page: 1,
            x: 100,
            y: 200,
            customText: 'Firmado digitalmente'
        }
    }
};

// Enviar a la API
async function createDocumentSet() {
    try {
        const documentSetId = await client.documentSets.createSimpleDocumentSet(documentSet);
        console.log('Sobre creado con ID:', documentSetId);
        return documentSetId;
    } catch (error) {
        console.error('Error:', error.message);
        throw error;
    }
}
```

### Consultar un sobre

```javascript
async function getDocumentSet(documentSetId) {
    try {
        const documentSet = await client.documentSets.getDocumentSet(documentSetId);
        
        console.log('Sobre:', documentSet.documentSetName);
        console.log('Estado:', documentSet.statusCode);
        console.log('Fecha de creación:', documentSet.creationDate);
        
        if (documentSet.recipients) {
            documentSet.recipients.forEach(recipient => {
                console.log('Destinatario:', recipient.name, '(' + recipient.email + ')');
                
                if (recipient.recipientActions) {
                    recipient.recipientActions.forEach(action => {
                        console.log('  - Acción:', action.actionType, ', Estado:', action.actionStatus);
                    });
                }
            });
        }
        
        return documentSet;
    } catch (error) {
        console.error('Error:', error.message);
        throw error;
    }
}
```

### Descargar un documento firmado

```javascript
async function downloadSignedDocument(documentId) {
    try {
        const bytes = await client.documents.downloadSignedDocument(documentId);
        
        // En el navegador
        const blob = new Blob([bytes], { type: 'application/pdf' });
        const url = URL.createObjectURL(blob);
        
        // Crear enlace de descarga
        const a = document.createElement('a');
        a.href = url;
        a.download = 'documento_firmado.pdf';
        a.click();
        
        // Liberar URL
        URL.revokeObjectURL(url);
        
        console.log('Documento descargado correctamente');
    } catch (error) {
        console.error('Error:', error.message);
        throw error;
    }
}
```

### Manejo de errores

```javascript
async function createDocumentSetWithErrorHandling() {
    try {
        const documentSetId = await client.documentSets.createSimpleDocumentSet(documentSet);
        console.log('Sobre creado con ID:', documentSetId);
        return documentSetId;
    } catch (error) {
        if (error.name === 'PscApiException') {
            console.error('Error de API:', error.message);
            console.error('Código HTTP:', error.statusCode);
            console.error('Detalles:', error.errorBody);
        } else if (error.name === 'PscNetworkException') {
            console.error('Error de red:', error.message);
        } else {
            console.error('Error general:', error.message);
        }
        throw error;
    }
}
```

### Gestión de recursos

```javascript
// Cerrar cliente cuando ya no se necesite
function closeClient() {
    if (client) {
        client.close();
        console.log('Cliente cerrado');
    }
}

// Ejemplo de uso con try-finally
async function example() {
    try {
        const documentSetId = await createDocumentSet();
        const documentSet = await getDocumentSet(documentSetId);
        // ...
    } finally {
        closeClient();
    }
}
```

## Uso desde TypeScript

### Configuración del cliente

```typescript
import { PscClient, PscConfig } from 'psc-sdk-kotlin';

// Opción 1: Cliente preconfigurado para producción
const client = PscClient.Companion.production('tu-api-key');

// Opción 2: Cliente preconfigurado para sandbox
const client = PscClient.Companion.sandbox('tu-api-key');

// Opción 3: Configuración manual
const config: PscConfig = {
    baseUrl: 'https://restapi.firmar.online',
    apiKey: 'tu-api-key',
    enableLogging: true
};
const client = new PscClient(config);
```

### Crear un sobre simple

```typescript
import { 
    SimpleDocumentSet, 
    DocumentContent,
    SingleDocumentRecipient,
    Widget,
    RecipientAuthenticationType,
    RecipientActionType
} from 'psc-sdk-kotlin';

// Crear sobre
const documentSet: SimpleDocumentSet = {
    documentSetName: 'Mi Contrato',
    description: 'Contrato de servicios',
    senderName: 'Mi Empresa',
    senderMail: 'empresa@example.com',
    expirationDaysTimeout: 30,
    ltv: false,
    document: {
        name: 'contrato.pdf',
        b64PDFContent: 'base64-content-here'
    } as DocumentContent,
    recipient: {
        name: 'Juan Pérez',
        email: 'juan@example.com',
        authType: RecipientAuthenticationType.BASIC,
        actionType: RecipientActionType.BIO_SIGNATURE,
        widget: {
            width: 200,
            height: 50,
            page: 1,
            x: 100,
            y: 200,
            customText: 'Firmado digitalmente'
        } as Widget
    } as SingleDocumentRecipient
};

// Enviar a la API
async function createDocumentSet(): Promise<string> {
    try {
        const documentSetId = await client.documentSets.createSimpleDocumentSet(documentSet);
        console.log('Sobre creado con ID:', documentSetId);
        return documentSetId;
    } catch (error) {
        console.error('Error:', error.message);
        throw error;
    }
}
```

### Consultar un sobre

```typescript
import { DocumentSet, Recipient, RecipientAction } from 'psc-sdk-kotlin';

async function getDocumentSet(documentSetId: string): Promise<DocumentSet> {
    try {
        const documentSet = await client.documentSets.getDocumentSet(documentSetId);
        
        console.log('Sobre:', documentSet.documentSetName);
        console.log('Estado:', documentSet.statusCode);
        console.log('Fecha de creación:', documentSet.creationDate);
        
        if (documentSet.recipients) {
            documentSet.recipients.forEach((recipient: Recipient) => {
                console.log('Destinatario:', recipient.name, '(' + recipient.email + ')');
                
                if (recipient.recipientActions) {
                    recipient.recipientActions.forEach((action: RecipientAction) => {
                        console.log('  - Acción:', action.actionType, ', Estado:', action.actionStatus);
                    });
                }
            });
        }
        
        return documentSet;
    } catch (error) {
        console.error('Error:', error.message);
        throw error;
    }
}
```

### Manejo de errores

```typescript
import { PscApiException, PscNetworkException } from 'psc-sdk-kotlin';

async function createDocumentSetWithErrorHandling(): Promise<string> {
    try {
        const documentSetId = await client.documentSets.createSimpleDocumentSet(documentSet);
        console.log('Sobre creado con ID:', documentSetId);
        return documentSetId;
    } catch (error) {
        if (error instanceof PscApiException) {
            console.error('Error de API:', error.message);
            console.error('Código HTTP:', error.statusCode);
            console.error('Detalles:', error.errorBody);
        } else if (error instanceof PscNetworkException) {
            console.error('Error de red:', error.message);
        } else {
            console.error('Error general:', error.message);
        }
        throw error;
    }
}
```

## Ejemplo completo

```html
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>PSC SDK JavaScript Example</title>
</head>
<body>
    <h1>PSC SDK JavaScript Example</h1>
    
    <button id="createDocumentSet">Crear sobre</button>
    <button id="getDocumentSet" disabled>Consultar sobre</button>
    
    <pre id="output"></pre>
    
    <script src="PSC_SDK_Kotlin.js"></script>
    <script>
        let client;
        let documentSetId;
        
        function log(message) {
            const output = document.getElementById('output');
            output.textContent += message + '\n';
        }
        
        document.getElementById('createDocumentSet').addEventListener('click', async () => {
            try {
                // Crear cliente
                client = PSC_SDK_Kotlin.com.firmar.online.psc.PscClient.Companion.sandbox('tu-api-key');
                log('Cliente creado correctamente');
                
                // Crear sobre
                const documentSet = {
                    documentSetName: 'Mi Contrato',
                    description: 'Contrato de servicios',
                    senderName: 'Mi Empresa',
                    senderMail: 'empresa@example.com',
                    expirationDaysTimeout: 30,
                    ltv: false,
                    document: {
                        name: 'contrato.pdf',
                        b64PDFContent: 'JVBERi0xLjMNCiXi48/TDQoNCjEgMCBvYmoNCjw8DQovVHlwZSAvQ2F0YWxvZw0KL091dGxpbmVzIDIgMCBSDQovUGFnZXMgMyAwIFINCj4+DQplbmRvYmoNCg0KMiAwIG9iag0KPDwNCi9UeXBlIC9PdXRsaW5lcw0KL0NvdW50IDANCj4+DQplbmRvYmoNCg0KMyAwIG9iag0KPDwNCi9UeXBlIC9QYWdlcw0KL0NvdW50IDINCi9LaWRzIFsgNCAwIFIgNiAwIFIgXSANCj4+DQplbmRvYmoNCg0KNCAwIG9iag0KPDwNCi9UeXBlIC9QYWdlDQovUGFyZW50IDMgMCBSDQovUmVzb3VyY2VzIDw8DQovRm9udCA8PA0KL0YxIDkgMCBSIA0KPj4NCi9Qcm9jU2V0IDggMCBSDQo+Pg0KL01lZGlhQm94IFswIDAgNjEyLjAwMDAgNzkyLjAwMDBdDQovQ29udGVudHMgNSAwIFINCj4+DQplbmRvYmoNCg0KNSAwIG9iag0KPDwgL0xlbmd0aCAxMDc0ID4+DQpzdHJlYW0NCjIgSg0KQlQNCjAgMCAwIHJnDQovRjEgMDAyNyBUZg0KNTcuMzc1MCA3MjIuMjgwMCBUZA0KKCBBIFNpbXBsZSBQREYgRmlsZSApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY4OC42MDgwIFRkDQooIFRoaXMgaXMgYSBzbWFsbCBkZW1vbnN0cmF0aW9uIC5wZGYgZmlsZSAtICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNjY0LjcwNDAgVGQNCigganVzdCBmb3IgdXNlIGluIHRoZSBWaXJ0dWFsIE1lY2hhbmljcyB0dXRvcmlhbHMuIE1vcmUgdGV4dC4gQW5kIG1vcmUgKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA2NTIuNzUyMCBUZA0KKCB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDYyOC44NDgwIFRkDQooIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNjE2Ljg5NjAgVGQNCiggdGV4dC4gQW5kIG1vcmUgdGV4dC4gQm9yaW5nLCB6enp6ei4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNjA0Ljk0NDAgVGQNCiggbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDU5Mi45OTIwIFRkDQooIEFuZCBtb3JlIHRleHQuIEFuZCBtb3JlIHRleHQuICkgVGoNCkVUDQpCVA0KL0YxIDAwMTAgVGYNCjY5LjI1MDAgNTY5LjA4ODAgVGQNCiggQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA1NTcuMTM2MCBUZA0KKCB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBFdmVuIG1vcmUuIENvbnRpbnVlZCBvbiBwYWdlIDIgLi4uKSBUag0KRVQNCmVuZHN0cmVhbQ0KZW5kb2JqDQoNCjYgMCBvYmoNCjw8DQovVHlwZSAvUGFnZQ0KL1BhcmVudCAzIDAgUg0KL1Jlc291cmNlcyA8PA0KL0ZvbnQgPDwNCi9GMSA5IDAgUiANCj4+DQovUHJvY1NldCA4IDAgUg0KPj4NCi9NZWRpYUJveCBbMCAwIDYxMi4wMDAwIDc5Mi4wMDAwXQ0KL0NvbnRlbnRzIDcgMCBSDQo+Pg0KZW5kb2JqDQoNCjcgMCBvYmoNCjw8IC9MZW5ndGggNjc2ID4+DQpzdHJlYW0NCjIgSg0KQlQNCjAgMCAwIHJnDQovRjEgMDAyNyBUZg0KNTcuMzc1MCA3MjIuMjgwMCBUZA0KKCBTaW1wbGUgUERGIEZpbGUgMiApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY4OC42MDgwIFRkDQooIC4uLmNvbnRpbnVlZCBmcm9tIHBhZ2UgMS4gWWV0IG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA2NzYuNjU2MCBUZA0KKCBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSB0ZXh0LiBBbmQgbW9yZSApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY2NC43MDQwIFRkDQooIHRleHQuIE9oLCBob3cgYm9yaW5nIHR5cGluZyB0aGlzIHN0dWZmLiBCdXQgbm90IGFzIGJvcmluZyBhcyB3YXRjaGluZyApIFRqDQpFVA0KQlQNCi9GMSAwMDEwIFRmDQo2OS4yNTAwIDY1Mi43NTIwIFRkDQooIHBhaW50IGRyeS4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gQW5kIG1vcmUgdGV4dC4gKSBUag0KRVQNCkJUDQovRjEgMDAxMCBUZg0KNjkuMjUwMCA2NDAuODAwMCBUZA0KKCBCb3JpbmcuICBNb3JlLCBhIGxpdHRsZSBtb3JlIHRleHQuIFRoZSBlbmQsIGFuZCBqdXN0IGFzIHdlbGwuICkgVGoNCkVUDQplbmRzdHJlYW0NCmVuZG9iag0KDQo4IDAgb2JqDQpbL1BERiAvVGV4dF0NCmVuZG9iag0KDQo5IDAgb2JqDQo8PA0KL1R5cGUgL0ZvbnQNCi9TdWJ0eXBlIC9UeXBlMQ0KL05hbWUgL0YxDQovQmFzZUZvbnQgL0hlbHZldGljYQ0KL0VuY29kaW5nIC9XaW5BbnNpRW5jb2RpbmcNCj4+DQplbmRvYmoNCg0KMTAgMCBvYmoNCjw8DQovQ3JlYXRvciAoUmF2ZSBcKGh0dHA6Ly93d3cubmV2cm9uYS5jb20vcmF2ZVwpKQ0KL1Byb2R1Y2VyIChOZXZyb25hIERlc2lnbnMpDQovQ3JlYXRpb25EYXRlIChEOjIwMDYwMzAxMDcyODI2KQ0KPj4NCmVuZG9iag0KDQp4cmVmDQowIDExDQowMDAwMDAwMDAwIDY1NTM1IGYNCjAwMDAwMDAwMTkgMDAwMDAgbg0KMDAwMDAwMDA5MyAwMDAwMCBuDQowMDAwMDAwMTQ3IDAwMDAwIG4NCjAwMDAwMDAyMjIgMDAwMDAgbg0KMDAwMDAwMDM5MCAwMDAwMCBuDQowMDAwMDAxNTIyIDAwMDAwIG4NCjAwMDAwMDE2OTAgMDAwMDAgbg0KMDAwMDAwMjQyMyAwMDAwMCBuDQowMDAwMDAyNDU2IDAwMDAwIG4NCjAwMDAwMDI1NzQgMDAwMDAgbg0KDQp0cmFpbGVyDQo8PA0KL1NpemUgMTENCi9Sb290IDEgMCBSDQovSW5mbyAxMCAwIFINCj4+DQoNCnN0YXJ0eHJlZg0KMjcxNA0KJSVFT0YNCg=='
                    },
                    recipient: {
                        name: 'Juan Pérez',
                        email: 'juan@example.com',
                        authType: PSC_SDK_Kotlin.com.firmar.online.psc.model.RecipientAuthenticationType.BASIC,
                        actionType: PSC_SDK_Kotlin.com.firmar.online.psc.model.RecipientActionType.BIO_SIGNATURE,
                        widget: {
                            width: 200,
                            height: 50,
                            page: 1,
                            x: 100,
                            y: 200,
                            customText: 'Firmado digitalmente'
                        }
                    }
                };
                
                // Enviar a la API
                documentSetId = await client.documentSets.createSimpleDocumentSet(documentSet);
                log('Sobre creado con ID: ' + documentSetId);
                
                // Habilitar botón de consulta
                document.getElementById('getDocumentSet').disabled = false;
                
            } catch (error) {
                log('Error: ' + error.message);
                if (error.statusCode) {
                    log('Código HTTP: ' + error.statusCode);
                }
                if (error.errorBody) {
                    log('Detalles: ' + error.errorBody);
                }
            }
        });
        
        document.getElementById('getDocumentSet').addEventListener('click', async () => {
            if (!documentSetId) {
                log('Primero debe crear un sobre');
                return;
            }
            
            try {
                const documentSet = await client.documentSets.getDocumentSet(documentSetId);
                
                log('Información del sobre:');
                log('  - ID: ' + documentSet.documentSetId);
                log('  - Nombre: ' + documentSet.documentSetName);
                log('  - Estado: ' + documentSet.statusCode);
                log('  - Fecha creación: ' + documentSet.creationDate);
                
                if (documentSet.recipients) {
                    log('Destinatarios:');
                    documentSet.recipients.forEach(recipient => {
                        log('  - ' + recipient.name + ' (' + recipient.email + ')');
                        if (recipient.recipientActions) {
                            recipient.recipientActions.forEach(action => {
                                log('    └─ Acción: ' + action.actionType + ' - Estado: ' + action.actionStatus);
                            });
                        }
                    });
                }
                
            } catch (error) {
                log('Error: ' + error.message);
            }
        });
        
        // Cerrar cliente al salir
        window.addEventListener('beforeunload', () => {
            if (client) {
                client.close();
            }
        });
    </script>
</body>
</html>
```