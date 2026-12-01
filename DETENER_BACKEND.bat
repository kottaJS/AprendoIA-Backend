@echo off
echo Deteniendo Eureka Server (8761), API Gateway (8080), usuarios-service (8081) y puntos-service (8082)...
powershell -NoProfile -Command "$ports = 8761,8080,8081,8082; $pids = Get-NetTCPConnection -State Listen -ErrorAction SilentlyContinue | Where-Object { $ports -contains $_.LocalPort } | Select-Object -ExpandProperty OwningProcess -Unique; foreach($p in $pids){ try { Stop-Process -Id $p -Force; Write-Host ('Proceso detenido PID ' + $p) } catch {} }"
echo Listo.
pause
