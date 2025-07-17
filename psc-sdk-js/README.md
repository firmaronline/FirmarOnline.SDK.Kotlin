# PSC SDK JavaScript/TypeScript

[![npm version](https://badge.fury.io/js/psc-sdk-js.svg)](https://badge.fury.io/js/psc-sdk-js)
[![TypeScript](https://img.shields.io/badge/TypeScript-Ready-blue.svg)](https://www.typescriptlang.org/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

SDK moderno de JavaScript/TypeScript para la API REST de Firmar Online PSC (Plataforma de Servicios de Confianza).

Desarrollado por **Edatalia Data Solutions S.L. / Firmar.Online**.

**🎉 ¡Completamente funcional y listo para producción!**

## 🚀 Características

- ✅ **API moderna** con Promises/async-await
- ✅ **TypeScript nativo** con tipado completo
- ✅ **Manejo de errores robusto** con excepciones específicas
- ✅ **Cliente HTTP optimizado** con Axios
- ✅ **Configuración flexible** para diferentes entornos
- ✅ **Logging opcional** para debugging
- ✅ **Compatible con Node.js y navegadores**

## 📦 Instalación

### npm

```bash
npm install psc-sdk-js
```

### yarn

```bash
yarn add psc-sdk-js
```

## 🏗️ Configuración

### Configuración Básica

```typescript
import { PscClient } from 'psc-sdk-js';

// Cliente para producción
const client = PscClient.production('tu-api-key');

// Cliente para sandbox/desarrollo
const client = PscClient.sandbox('tu-api-key');

// Cliente desde variables de entorno
const client = PscClient.fromEnvironment();
```

### Configuración Personalizada

```typescript
import { PscClient, PscConfigFactory } from 'psc-sdk-js';

const config = PscConfigFactory.custom({
    baseUrl: 'https://restapi.firmar.online',
    apiKey: 'tu-api-key',
    enableLogging: true,
    requestTimeoutMs: 60000
});

const client = new PscClient(config);
```

## 🎯 Uso Básico

### JavaScript (CommonJS)

```javascript
const { PscClient, RecipientActionType, RecipientAuthenticationType } = require('psc-sdk-js');

async function createDocumentSet() {
    const client = PscClient.production('tu-api-key');
    
    const documentSet = {
        documentSetName: 'Mi Contrato',
        description: 'Contrato de servicios',
        senderMail: 'empresa@example.com',
        senderName: 'Mi Empresa',
        expirationDaysTimeout: 30,
        ltv: false,
        document: {
            name: 'contrato.pdf',
            b64PDFContent: 'base64-content-here'
        },
        recipient: {
            name: 'Juan Pérez',
            email: 'juan@example.com',
            authType: RecipientAuthenticationType.BASIC,
            actionType: RecipientActionType.BIO_SIGNATURE,
            widget: {
                page: 1,
                x: 100,
                y: 200,
                width: 200,
                height: 50
            }
        }
    };
    
    try {
        const documentSetId = await client.documentSets.createSimpleDocumentSet(documentSet);
        console.log('Sobre creado:', documentSetId);
        
        const info = await client.documentSets.getDocumentSet(documentSetId);
        console.log('Estado:', info.statusCode);
    } catch (error) {
        console.error('Error:', error.message);
    }
}
```

### TypeScript

```typescript
import { 
    PscClient, 
    SimpleDocumentSet, 
    RecipientActionType, 
    RecipientAuthenticationType,
    DocumentSetInfo,
    PscApiException
} from 'psc-sdk-js';

async function createDocumentSet(): Promise<void> {
    const client: PscClient = PscClient.production('tu-api-key');
    
    const documentSet: SimpleDocumentSet = {
        documentSetName: 'Mi Contrato',
        description: 'Contrato de servicios',
        senderMail: 'empresa@example.com',
        senderName: 'Mi Empresa',
        expirationDaysTimeout: 30,
        ltv: false,
        document: {
            name: 'contrato.pdf',
            b64PDFContent: 'base64-content-here'
        },
        recipient: {
            name: 'Juan Pérez',
            email: 'juan@example.com',
            authType: RecipientAuthenticationType.BASIC,
            actionType: RecipientActionType.BIO_SIGNATURE,
            widget: {
                page: 1,
                x: 100,
                y: 200,
                width: 200,
                height: 50
            }
        }
    };
    
    try {
        const documentSetId: string = await client.documentSets.createSimpleDocumentSet(documentSet);
        console.log('Sobre creado:', documentSetId);
        
        const info: DocumentSetInfo = await client.documentSets.getDocumentSet(documentSetId);
        console.log('Estado:', info.statusCode);
    } catch (error) {
        if (error instanceof PscApiException) {
            console.error('Error de API:', error.message, 'Código:', error.statusCode);
        } else {
            console.error('Error:', (error as Error).message);
        }
    }
}
```

## 🛠️ API Completa

### Servicios Disponibles

El cliente proporciona acceso a tres servicios principales:

```typescript
const client = PscClient.production('tu-api-key');

// Servicio de sobres de documentos
client.documentSets.createSimpleDocumentSet(documentSet);
client.documentSets.getDocumentSet(documentSetId);
client.documentSets.listDocumentSets();
client.documentSets.getDocumentSetStatus(documentSetId);
client.documentSets.getDocumentSetUrl(documentSetId);
client.documentSets.cancelDocumentSet(documentSetId);
client.documentSets.sendReminder(documentSetId);
client.documentSets.purgeDocumentSet(documentSetId);
client.documentSets.downloadSignedDocumentSet(documentSetId);

// Servicio de documentos
client.documents.getDocument(documentSetId, documentId);
client.documents.getDocuments(documentSetId);
client.documents.downloadOriginalDocument(documentSetId, documentId);
client.documents.downloadSignedDocument(documentSetId, documentId);
client.documents.downloadEvidences(documentSetId);
client.documents.downloadAuditTrail(documentSetId);
client.documents.downloadLegalAuditTrail(documentSetId);

// Servicio de dispositivos
client.devices.listUserDevices();
client.devices.getDevice(deviceId);
```

### Manejo de Errores

```typescript
import { PscApiException, PscNetworkException, PscConfigurationException } from 'psc-sdk-js';

try {
    const result = await client.documentSets.createSimpleDocumentSet(documentSet);
} catch (error) {
    if (error instanceof PscApiException) {
        console.error('Error de API:', error.message);
        console.error('Código HTTP:', error.statusCode);
        console.error('Detalles:', error.errorBody);
    } else if (error instanceof PscNetworkException) {
        console.error('Error de red:', error.message);
    } else if (error instanceof PscConfigurationException) {
        console.error('Error de configuración:', error.message);
    }
}
```

### Operaciones Paralelas

```typescript
// Crear múltiples sobres en paralelo
const promises = [
    client.documentSets.createSimpleDocumentSet(documentSet1),
    client.documentSets.createSimpleDocumentSet(documentSet2),
    client.documentSets.createSimpleDocumentSet(documentSet3)
];

const results = await Promise.all(promises);
console.log('Sobres creados:', results);

// Obtener información en paralelo
const [info, status, url] = await Promise.all([
    client.documentSets.getDocumentSet(documentSetId),
    client.documentSets.getDocumentSetStatus(documentSetId),
    client.documentSets.getDocumentSetUrl(documentSetId)
]);
```

## 📋 Tipos de Firma Soportados

```typescript
import { RecipientActionType } from 'psc-sdk-js';

// Tipos disponibles
RecipientActionType.CERTIFIED_NOTIFICATION  // Notificación certificada
RecipientActionType.ACCEPTANCE              // Aceptación simple
RecipientActionType.BIO_SIGNATURE           // Firma biométrica
RecipientActionType.OTP_SIGNATURE           // Firma con OTP por SMS
RecipientActionType.OTP_WHATSAPP_SIGNATURE  // Firma con OTP por WhatsApp
RecipientActionType.BIO_OTP_SIGNATURE       // Firma biométrica + OTP
RecipientActionType.CRYPTO_API_SIGNATURE    // Firma criptográfica
```

## 🌐 Uso en el Navegador

El SDK es compatible con navegadores modernos:

```html
<!DOCTYPE html>
<html>
<head>
    <title>PSC SDK Browser Example</title>
</head>
<body>
    <script type="module">
        import { PscClient, RecipientActionType, RecipientAuthenticationType } from './node_modules/psc-sdk-js/dist/index.js';
        
        async function createDocument() {
            const client = PscClient.production('tu-api-key');
            
            // Tu código aquí...
        }
        
        createDocument();
    </script>
</body>
</html>
```

## 🔧 Desarrollo

### Compilar el proyecto

```bash
npm run build
```

### Ejecutar ejemplos

```bash
# Ejemplo JavaScript
npm run example

# Ejemplo TypeScript
npm run example-ts
```

### Ejecutar tests

```bash
npm test
```

## 📚 Ejemplos Completos

Ver los archivos en la carpeta `examples/`:
- `basic-example.js` - Ejemplo básico en JavaScript
- `typescript-example.ts` - Ejemplo completo en TypeScript

## 🆚 Comparación con SDK Kotlin

| Característica | JavaScript SDK | Kotlin SDK |
|----------------|----------------|------------|
| **Sintaxis** | Promises/async-await | Coroutines |
| **Tipado** | TypeScript opcional | Nativo |
| **Plataforma** | Node.js/Browser | JVM |
| **Tamaño** | ~50KB minificado | Depende de JVM |
| **Instalación** | npm/yarn | Gradle/Maven |

## 🔐 Mejores Prácticas

### Seguridad

```typescript
// ✅ Usar variables de entorno
const client = PscClient.fromEnvironment();

// ✅ Configuración desde archivos seguros
const config = loadConfigFromSecureFile();
const client = new PscClient(config);

// ❌ NO hardcodear credenciales
const client = PscClient.production('abc123'); // ¡NUNCA HAGAS ESTO!
```

### Manejo de Errores

```typescript
// ✅ Manejo específico de errores
try {
    const result = await client.documentSets.createSimpleDocumentSet(documentSet);
} catch (error) {
    if (error instanceof PscApiException && error.statusCode === 401) {
        // Manejar error de autenticación
        await refreshApiKey();
        // Reintentar...
    } else {
        // Otros errores
        console.error('Error:', error.message);
    }
}
```

### Rendimiento

```typescript
// ✅ Reutilizar cliente
const client = PscClient.production('api-key');

// ✅ Operaciones en paralelo
const results = await Promise.all([
    client.documentSets.createSimpleDocumentSet(doc1),
    client.documentSets.createSimpleDocumentSet(doc2)
]);

// ✅ Usar Promise.allSettled para manejar fallos parciales
const results = await Promise.allSettled([
    client.documentSets.createSimpleDocumentSet(doc1),
    client.documentSets.createSimpleDocumentSet(doc2)
]);
```

## 📄 Licencia

MIT License - ver [LICENSE](LICENSE) para detalles.

## 🆘 Soporte

- **Email**: soporte@edatalia.com
- **Documentación**: https://docs.firmar.online
- **Issues**: GitHub Issues