@echo off
echo Ejecutando ejemplos avanzados de SDK PSC desde Java...
echo.

echo 1. Ejemplo avanzado general
call gradlew.bat -q run --args="com.firmar.online.psc.example.JavaAdvancedExample"
echo.

echo 2. Ejemplo de firma en lote
call gradlew.bat -q run --args="com.firmar.online.psc.example.JavaBatchSigningExample"
echo.

echo Ejemplos finalizados.
pause