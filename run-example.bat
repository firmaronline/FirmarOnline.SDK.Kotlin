@echo off
echo 🚀 Ejecutando ejemplo del SDK Kotlin...
echo.

REM Verificar si Gradle está instalado
where gradle >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Gradle no está instalado o no está en el PATH
    echo 💡 Usando Gradle Wrapper...
    if exist gradlew.bat (
        gradlew.bat run
    ) else (
        echo ❌ Gradle Wrapper no encontrado
        echo 📥 Descarga Gradle desde: https://gradle.org/install/
        pause
        exit /b 1
    )
) else (
    echo ✅ Gradle encontrado, ejecutando ejemplo...
    gradle run
)

echo.
echo ✅ Ejecución completada
pause