@echo off
REM Script para iniciar o RMI Registry (Windows)
REM Uso: start-registry.bat

echo Iniciando RMI Registry na porta 1099...
echo Para interromper, pressione Ctrl+C
echo.

cd bin
rmiregistry 1099

pause
