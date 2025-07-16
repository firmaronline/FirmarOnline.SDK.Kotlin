# 📋 Changelog - PSC SDK Kotlin

## [1.0.0] - 2025-07-16

### 🎉 Lanzamiento Inicial

#### ✨ Nuevas Funcionalidades

**🏗️ Arquitectura del SDK**
- ✅ Cliente principal `PscClient` con gestión automática de recursos
- ✅ Servicios especializados: `DocumentSetService`, `DocumentService`, `DeviceService`
- ✅ Configuración flexible con `PscConfig` y DSL
- ✅ Soporte completo para Kotlin Coroutines

**📄 Gestión de Sobres**
- ✅ Creación de sobres simples y complejos
- ✅ DSL fluido para construcción intuitiva
- ✅ Consulta de estado y información detallada
- ✅ Cancelación, recordatorios y purga
- ✅ Descarga de documentos firmados

**🔧 Utilidades Avanzadas**
- ✅ `FileUtils`: Conversión de archivos, validación de PDF, detección MIME
- ✅ `ValidationUtils`: Validación completa de datos antes del envío
- ✅ Extensiones útiles para operaciones comunes
- ✅ Monitoreo reactivo con Flow

**🌐 Conectividad**
- ✅ Cliente HTTP moderno con Ktor
- ✅ Serialización JSON automática con kotlinx.serialization
- ✅ Manejo robusto de errores con excepciones tipadas
- ✅ Soporte para timeouts configurables
- ✅ Logging HTTP opcional

**📅 Manejo de Fechas**
- ✅ Soporte completo para kotlinx-datetime
- ✅ Serializador personalizado para formato de API
- ✅ Conversión automática de zonas horarias

**🔐 Seguridad**
- ✅ Autenticación con API Key (formato correcto)
- ✅ Validación de inputs para prevenir errores
- ✅ Sanitización de strings
- ✅ Gestión segura de credenciales

#### 🚀 Funcionalidades Destacadas

**DSL Fluido**
```kotlin
val documentSet = simpleDocumentSet {
    documentSetName = "Mi Contrato"
    senderMail = "empresa@example.com"
    
    document {
        name = "contrato.pdf"
        b64PDFContent = base64Content
    }
    
    recipient {
        name = "Cliente"
        email = "cliente@example.com"
        actionType = RecipientActionType.BIO_SIGNATURE
        
        widget {
            page = 1
            position(x = 100, y = 200)
            size(width = 200, height = 50)
            textLine("Firmado digitalmente")
        }
    }
}
```

**Monitoreo Reactivo**
```kotlin
client.watchDocumentSetStatus(documentSetId)
    .collect { info ->
        println("Estado: ${info.statusCode}")
        println("Progreso: ${info.signatureProgress}%")
    }
```

**Extensiones Útiles**
```kotlin
// Esperar hasta completado
val finalInfo = client.waitForStatus(
    documentSetId, 
    DocumentSetStatusCode.COMPLETED,
    timeout = 5.minutes
)

// Obtener estadísticas
val stats = client.getDocumentSetStatistics()
println("Tasa de completado: ${stats.completionRate}%")
```

#### 🛠️ Configuración

**Múltiples Formas de Configuración**
```kotlin
// Producción
val client = PscClient.production("api-key")

// Sandbox
val client = PscClient.sandbox("api-key")

// Variables de entorno
val client = PscClient.fromEnvironment()

// Configuración personalizada
val config = pscConfig {
    apiKey = "api-key"
    baseUrl = "https://restapi.firmar.online"
    enableLogging = true
}
val client = PscClient(config)
```

#### 📚 Documentación

- ✅ **README.md**: Documentación completa con ejemplos
- ✅ **QUICK_START.md**: Guía de inicio rápido
- ✅ **Ejemplos completos**: Casos de uso reales
- ✅ **KDoc**: Documentación inline en todos los métodos
- ✅ **Comentarios detallados**: Explicaciones y casos de uso

#### 🧪 Testing y Calidad

- ✅ Tests unitarios incluidos
- ✅ Validación de tipos con Kotlin
- ✅ Manejo de errores robusto
- ✅ Código limpio y bien estructurado
- ✅ Compatibilidad con Java 11+

#### 🔄 Compatibilidad

- ✅ **Kotlin**: 1.9.20+
- ✅ **Java**: 11+
- ✅ **Gradle**: 8.0+
- ✅ **Android**: Compatible (API 21+)
- ✅ **Multiplataforma**: Base preparada para JVM/Android

#### 📦 Dependencias

```kotlin
dependencies {
    implementation("com.firmar.online:psc-sdk-kotlin:1.0.0")
    implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.5.0")
}
```

#### 🎯 Casos de Uso Soportados

1. **Firma Simple**: Un documento, un firmante
2. **Firma Múltiple**: Un documento, múltiples firmantes
3. **Lote de Documentos**: Múltiples documentos, múltiples firmantes
4. **Notificación Certificada**: Envío sin firma requerida
5. **Firma con OTP**: Autenticación adicional por SMS/WhatsApp
6. **Firma Biométrica**: Captura de firma manuscrita
7. **Firma Criptográfica**: Con certificados digitales

#### 🌟 Ventajas del SDK

- **🚀 Moderno**: Usa las últimas tecnologías de Kotlin
- **🎯 Type-Safe**: Previene errores en tiempo de compilación
- **⚡ Asíncrono**: Operaciones no bloqueantes con Coroutines
- **🔧 Flexible**: Múltiples formas de configuración y uso
- **📖 Documentado**: Documentación completa y ejemplos
- **🛡️ Robusto**: Manejo de errores y validaciones
- **🎨 Intuitivo**: DSL fluido y API clara
- **🔄 Reactivo**: Monitoreo en tiempo real con Flow

---

### 🚀 Próximas Versiones

#### [1.1.0] - Planificado
- 📱 Soporte completo para Android
- 🌐 Soporte Kotlin Multiplatform
- 📊 Métricas y analytics
- 🔄 Retry automático con backoff
- 📝 Más tipos de documentos

#### [1.2.0] - Planificado
- 🎨 UI Components para Android
- 📱 SDK para iOS (Kotlin Multiplatform)
- 🌍 Internacionalización
- 🔐 Más opciones de autenticación

---

**¡Gracias por usar PSC SDK Kotlin!** 🎉

Para soporte: support@firmar.online