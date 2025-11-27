@echo off
echo ========================================
echo   SISTEMA DE GERENCIAMENTO DE BIBLIOTECA
echo ========================================
echo.

cd /d "%~dp0"

echo Compilando o projeto...
call mvn clean compile

if %errorlevel% neq 0 (
    echo.
    echo ERRO: Falha na compilacao!
    pause
    exit /b 1
)

echo.
echo.
echo Iniciando interface gráfica...
call mvn exec:java -Dexec.mainClass=br.com.JAVA_TESTE2.SwingMain

echo.
echo Sistema encerrado.
pause
