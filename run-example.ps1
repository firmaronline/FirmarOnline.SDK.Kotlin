#!/usr/bin/env pwsh

Write-Host "🚀 PSC SDK Kotlin - Ejecutar Ejemplo" -ForegroundColor Green
Write-Host "====================================" -ForegroundColor Green
Write-Host ""

# Verificar Java
try {
    $javaVersion = java -version 2>&1
    Write-Host "✅ Java encontrado" -ForegroundColor Green
} catch {
    Write-Host "❌ Java no está instalado" -ForegroundColor Red
    Write-Host "📥 Instala Java desde: https://adoptium.net/" -ForegroundColor Yellow
    Read-Host "Presiona Enter para continuar"
    exit 1
}

# Cambiar al directorio del proyecto
Set-Location $PSScriptRoot

Write-Host "📁 Directorio actual: $(Get-Location)" -ForegroundColor Cyan
Write-Host ""

# Intentar con Gradle
Write-Host "🔨 Intentando compilar con Gradle..." -ForegroundColor Yellow
try {
    $gradleCheck = gradle --version 2>&1
    Write-Host "✅ Gradle encontrado" -ForegroundColor Green
    
    Write-Host "🏗️  Compilando proyecto..." -ForegroundColor Yellow
    gradle build
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✅ Compilación exitosa" -ForegroundColor Green
        Write-Host "🚀 Ejecutando ejemplo..." -ForegroundColor Cyan
        Write-Host ""
        gradle run
    } else {
        throw "Error en compilación"
    }
} catch {
    Write-Host "⚠️  Gradle no disponible, intentando con Gradle Wrapper..." -ForegroundColor Yellow
    
    if (Test-Path "gradlew.bat") {
        Write-Host "🔨 Usando Gradle Wrapper..." -ForegroundColor Yellow
        .\gradlew.bat build
        
        if ($LASTEXITCODE -eq 0) {
            Write-Host "✅ Compilación exitosa con Wrapper" -ForegroundColor Green
            Write-Host "🚀 Ejecutando ejemplo..." -ForegroundColor Cyan
            Write-Host ""
            .\gradlew.bat run
        } else {
            Write-Host "❌ Error en compilación con Wrapper" -ForegroundColor Red
        }
    } else {
        Write-Host "❌ No se encontró Gradle ni Gradle Wrapper" -ForegroundColor Red
        Write-Host ""
        Write-Host "💡 Opciones para solucionar:" -ForegroundColor Yellow
        Write-Host "1️⃣  Instalar Gradle con Chocolatey: choco install gradle" -ForegroundColor White
        Write-Host "2️⃣  Instalar Gradle manualmente: https://gradle.org/install/" -ForegroundColor White
        Write-Host "3️⃣  Usar desde Kiro IDE con Ctrl+Shift+P -> Tasks: Run Task" -ForegroundColor White
    }
}

Write-Host ""
Write-Host "✅ Proceso completado" -ForegroundColor Green
Read-Host "Presiona Enter para continuar"