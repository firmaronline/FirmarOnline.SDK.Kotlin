@echo off
echo Compilando y ejecutando ejemplo de SDK PSC desde Java...
echo.

call gradle clean build -x test runJavaExample

echo.
echo Ejemplo finalizado.
pause