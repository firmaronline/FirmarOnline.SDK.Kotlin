# 🚀 Cómo Ejecutar el Ejemplo de PSC SDK Kotlin

## 📋 Opciones Disponibles

### 🎯 Opción 1: Desde Kiro IDE (Recomendado)

#### Método A: Usando Command Palette
1. **Abrir Command Palette**: `Ctrl + Shift + P`
2. **Buscar**: "Tasks: Run Task"
3. **Seleccionar**: "🚀 Run Kotlin Example" o "gradle: run kotlin example"

#### Método B: Usando Atajos de Teclado
- **Ejecutar**: `Ctrl + F5`
- **Debug**: `F5` (cuando tengas abierto PscSdkExample.kt)
- **Con Wrapper**: `Ctrl + Shift + F5`

#### Método C: Desde el Explorador
1. **Abrir**: `psc-sdk-kotlin/src/main/kotlin/com/firmar/online/psc/example/PscSdkExample.kt`
2. **Buscar** la función `fun main()`
3. **Hacer clic** en el botón ▶️ que debería aparecer junto a la función

### 🖥️ Opción 2: Desde Terminal Integrado

#### En Kiro IDE:
1. **Abrir Terminal**: `Ctrl + `` (backtick)
2. **Navegar**: `cd psc-sdk-kotlin`
3. **Ejecutar uno de estos comandos**:

```bash
# Con Gradle (si está instalado)
gradle run

# Con Gradle Wrapper
./gradlew.bat run

# Con script PowerShell
./run-example.ps1

# Con script Batch
./compile-and-run.bat
```

### 🔧 Opción 3: Scripts Automáticos

#### Windows PowerShell:
```powershell
cd psc-sdk-kotlin
./run-example.ps1
```

#### Windows CMD:
```cmd
cd psc-sdk-kotlin
compile-and-run.bat
```

## 🛠️ Requisitos Previos

### ✅ Verificar Java
```bash
java -version
```
**Necesitas**: Java 8 o superior

### ✅ Verificar Gradle (Opcional)
```bash
gradle --version
```
**Si no tienes Gradle**: Usa los scripts que incluyen Gradle Wrapper

## 🎯 Configuración de API Key

El ejemplo ya tiene configurada tu API key:
```kotlin
apiKey = "7715b86c-14ac-4118-a91a-58b13f422e39"
```

Si quieres cambiarla, edita el archivo:
`psc-sdk-kotlin/src/main/kotlin/com/firmar/online/psc/example/PscSdkExample.kt`

## 📊 Salida Esperada

Cuando ejecutes el ejemplo, deberías ver:

```
🚀 Conectando a: https://restapi.firmar.online
📄 Creando sobre: Mi Primer Sobre Kotlin - 2025-07-16 12:00:00
✅ Sobre creado con ID: ABC123DEF456

--- 📋 Obteniendo información del sobre ---
📋 Información del sobre:
  - ID: ABC123DEF456
  - Nombre: Mi Primer Sobre Kotlin - 2025-07-16 12:00:00
  - Estado: 200 (PENDING)
  - Fecha creación: 2025-07-16T10:00:00Z
  - Remitente: Mi Empresa Kotlin (empresa@example.com)
👥 Destinatarios:
    - Santiago Castaño (santiago.castano@edatalia.com)
      └─ Acción: BIO_SIGNATURE - Estado: CREATED
📄 Documentos:
    - Contrato.pdf (1 páginas)
```

## 🚨 Solución de Problemas

### ❌ "gradle: command not found"
**Solución**: Usa `./gradlew.bat run` en lugar de `gradle run`

### ❌ "Java not found"
**Solución**: Instala Java desde https://adoptium.net/

### ❌ No aparece el botón Run
**Solución**: Usa `Ctrl + Shift + P` → "Tasks: Run Task" → "🚀 Run Kotlin Example"

### ❌ Error de compilación
**Solución**: 
1. Ejecuta `gradle clean build`
2. O usa `./gradlew.bat clean build`

## 🎉 ¡Listo!

Una vez que veas la salida exitosa, ¡habrás ejecutado tu primer ejemplo del SDK Kotlin! 🎊

## 📞 Ayuda Adicional

Si tienes problemas:
1. Verifica que Java esté instalado
2. Usa los scripts automáticos (run-example.ps1 o compile-and-run.bat)
3. Prueba con Gradle Wrapper: `./gradlew.bat run`