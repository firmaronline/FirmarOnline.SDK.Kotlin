@echo off
echo 🚀 PSC SDK Kotlin - Compilar y Ejecutar
echo =====================================
echo.

REM Verificar si Java está instalado
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Java no está instalado o no está en el PATH
    echo 📥 Instala Java desde: https://adoptium.net/
    pause
    exit /b 1
)

echo ✅ Java encontrado
echo.

REM Intentar con Gradle instalado
echo 🔨 Intentando compilar con Gradle...
gradle build >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Compilación exitosa con Gradle
    echo 🚀 Ejecutando ejemplo...
    echo.
    gradle run
    goto :end
)

REM Intentar con Gradle Wrapper
echo 🔨 Intentando con Gradle Wrapper...
if exist gradlew.bat (
    gradlew.bat build >nul 2>&1
    if %errorlevel% equ 0 (
        echo ✅ Compilación exitosa con Gradle Wrapper
        echo 🚀 Ejecutando ejemplo...
        echo.
        gradlew.bat run
        goto :end
    )
)

REM Si no funciona, mostrar instrucciones
echo ❌ No se pudo compilar el proyecto
echo.
echo 💡 Opciones para solucionar:
echo.
echo 1️⃣  Instalar Gradle:
echo    - Con Chocolatey: choco install gradle
echo    - Manual: https://gradle.org/install/
echo.
echo 2️⃣  O usar desde Kiro IDE:
echo    - Abre: psc-sdk-kotlin/src/main/kotlin/com/firmar/online/psc/example/PscSdkExample.kt
echo    - Presiona Ctrl+Shift+P
echo    - Busca: "Tasks: Run Task"
echo    - Selecciona: "gradle: run kotlin example"
echo.

:end
echo.
echo ✅ Proceso completado
pause