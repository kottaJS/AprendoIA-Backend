@echo off
echo ====================================================
echo   INICIANDO BACKEND APRENDO IA (SPRING BOOT)
echo ====================================================
echo.
echo Tu IP local en esta red (usa esta si conectas por Wi-Fi/Hotspot):
for /f "tokens=2 delims=:" %%a in ('ipconfig ^| findstr /c:"IPv4"') do echo   http:%%a:8080/
echo.
echo Iniciando servidor en puerto 8080 (IPv4 0.0.0.0)...
echo.
cd /d "%~dp0"
call mvnw.cmd spring-boot:run -Dspring-boot.run.jvmArguments="-Djava.net.preferIPv4Stack=true"
pause
