@echo off
cd /d "%~dp0"
echo ============================================================
echo   ARQUITECTURA MICROSERVICIOS APRENDO IA (SPRING CLOUD)
echo ============================================================
echo.
echo Tu IP local en esta red (para conectar por Wi-Fi/Hotspot):
for /f "tokens=2 delims=:" %%a in ('ipconfig ^| findstr /c:"IPv4"') do echo   http:%%a:8080/
echo.
echo [1/5] Compilando y empaquetando los 4 microservicios...
call mvnw.cmd -q -DskipTests package
if errorlevel 1 (
    echo [ERROR] Fallo la compilacion de Maven.
    pause
    exit /b 1
)

echo [2/5] Iniciando Eureka Server (puerto 8761)...
start "1. EUREKA-SERVER (8761)" cmd /k "java -Djava.net.preferIPv4Stack=true -jar "%~dp0eureka-server\target\eureka-server-1.0.0.jar""

echo Esperando a que Eureka Server quede arriba en http://127.0.0.1:8761 ...
powershell -NoProfile -Command "for($i=0;$i -lt 40;$i++){ try { $r=Invoke-WebRequest -UseBasicParsing 'http://127.0.0.1:8761/' -TimeoutSec 2; if($r.StatusCode -eq 200){ exit 0 } } catch {}; Start-Sleep -Seconds 1 }; exit 1"
if errorlevel 1 (
    echo [ERROR] Eureka Server no respondio a tiempo en el puerto 8761.
    pause
    exit /b 1
)

echo [3/5] Iniciando usuarios-service (puerto 8081) y puntos-service (puerto 8082)...
start "2. USUARIOS-SERVICE (8081)" cmd /k "java -Djava.net.preferIPv4Stack=true -jar "%~dp0usuarios-service\target\usuarios-service-1.0.0.jar""
start "3. PUNTOS-SERVICE (8082)" cmd /k "java -Djava.net.preferIPv4Stack=true -jar "%~dp0puntos-service\target\puntos-service-1.0.0.jar""

echo [4/5] Iniciando API Gateway (puerto 8080)...
start "4. API-GATEWAY (8080)" cmd /k "java -Djava.net.preferIPv4Stack=true -jar "%~dp0api-gateway\target\api-gateway-1.0.0.jar""

echo [5/5] Esperando registro en Eureka y rutas activas en API Gateway...
powershell -NoProfile -Command "for($i=0;$i -lt 45;$i++){ try { $p=Invoke-RestMethod 'http://127.0.0.1:8080/api/puntos' -TimeoutSec 2; $u=Invoke-RestMethod 'http://127.0.0.1:8080/api/usuarios' -TimeoutSec 2; if($p.exito -and $u.exito){ exit 0 } } catch {}; Start-Sleep -Seconds 1 }; exit 1"
if errorlevel 1 (
    echo [AVISO] Algunos servicios siguen terminando de registrarse en Eureka. Revisa http://localhost:8761/
) else (
    echo.
    echo [LISTO] Toda la arquitectura Spring Cloud esta operativa!
)
echo.
echo   * Eureka Dashboard : http://localhost:8761/
echo   * API Gateway      : http://localhost:8080/
echo   * Usuarios Service : http://localhost:8081/  (H2: /h2-console - jdbc:h2:mem:usuarios_db)
echo   * Puntos Service   : http://localhost:8082/  (H2: /h2-console - jdbc:h2:mem:puntos_db)
echo.
echo Para apagar los 4 servicios ejecuta DETENER_BACKEND.bat
pause
