@echo off
REM Script de compilação para o projeto RMI (Windows)
REM Uso: compile.bat

echo.
echo ===================================================
echo Compilando projeto RMI - Trabalho 2 (Windows)
echo ===================================================
echo.

REM Verifica se o diretório bin existe
if not exist "bin" (
    echo [*] Criando diretório bin...
    mkdir bin
)

REM Limpa arquivos .class antigos
echo [*] Limpando compilações anteriores...
for /r "bin" %%F in (*.class) do del "%%F"
echo [OK] Limpeza concluída
echo.

REM Compila os arquivos Java
echo [*] Compilando arquivos Java...
javac -d bin -encoding UTF-8 src\br\ufc\qxd\entities\*.java ^
                            src\br\ufc\qxd\remote\*.java ^
                            src\br\ufc\qxd\server\*.java ^
                            src\br\ufc\qxd\client\*.java ^
                            src\br\ufc\qxd\util\*.java 2>&1

REM Verifica se a compilação foi bem-sucedida
if %ERRORLEVEL% equ 0 (
    echo [OK] Compilação concluída com sucesso!
    echo.
    echo Arquivos .class gerados em: bin\
    echo.
) else (
    echo [ERRO] Erro na compilação!
    pause
    exit /b 1
)

echo.
echo ===================================================
echo Para executar:
echo   1. RMI Registry: cd bin ^& rmiregistry 1099
echo   2. Servidor: java -cp bin br.ufc.qxd.server.RestauranteServer
echo   3. Cliente: java -cp bin br.ufc.qxd.client.RestauranteClient
echo ===================================================
echo.
pause
