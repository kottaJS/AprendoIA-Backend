# ☕ AprendoIA Backend - Microservicios Spring Cloud + Eureka + API Gateway

Arquitectura distribuida de microservicios en **Spring Boot 4.2.0** y **Spring Cloud 2026.0.0** para la plataforma educativa móvil **"Aprendo IA Jugando en Santiago"** (DSY1105 · Duoc UC, Sección 006D · Triskeledu SpA).

* **App Móvil:** https://github.com/kottaJS/AprendoIA
* **Tablero Trello (Público):** https://trello.com/b/D9Kg6ruR/aprendo-ia-jugando-en-santiago-dsy1105-006d

---

## 🏗️ 1. Arquitectura de Microservicios (4 Servicios Independientes)

```text
[ App Móvil Android / Retrofit ]
               │
               ▼  (puerto único 8080)
       [ API Gateway ]  (api-gateway :8080)
        │           │
        │           └──────────────┐
        ▼  lb://USUARIOS-SERVICE   ▼  lb://PUNTOS-SERVICE
[ usuarios-service :8081 ]  [ puntos-service :8082 ]
        │                          │
        ▼                          ▼
  (H2: usuarios_db)          (H2: puntos_db)

        ▲  registro y descubrimiento (:8761)  ▲
        └────────── [ eureka-server :8761 ] ──┘
```

| Módulo Maven | Puerto | Función | Base de Datos |
| :--- | :---: | :--- | :--- |
| **`eureka-server`** | `8761` | Servidor de registro y descubrimiento Netflix Eureka (`http://localhost:8761/`) | N/A |
| **`api-gateway`** | `8080` | Puerta de enlace Spring Cloud Gateway (`lb://USUARIOS-SERVICE`, `lb://PUNTOS-SERVICE`, CORS global) | N/A |
| **`usuarios-service`** | `8081` | Microservicio independiente de autenticación, registro, recuperación de clave, 4 roles y ranking | H2 propia: `jdbc:h2:mem:usuarios_db` |
| **`puntos-service`** | `8082` | Microservicio independiente de hitos GPS de Santiago, QR, selfies y cápsulas educativas de IA | H2 propia: `jdbc:h2:mem:puntos_db` |

---

## 🚀 2. Cómo Levantar y Probar

### Opción rápida (Windows — 1 clic):
* Ejecuta **`INICIAR_BACKEND.bat`** (compila los 4 módulos y levanta en orden `eureka-server` → `usuarios-service` + `puntos-service` → `api-gateway`).
* Para apagar todos los puertos (`8761`, `8080`, `8081`, `8082`), ejecuta **`DETENER_BACKEND.bat`**.

### Por terminal (Maven multi-módulo):
```bash
# Compilar y correr las 21 pruebas unitarias (JUnit 5 + Mockito)
.\mvnw.cmd clean test package

# O levantar cada módulo en su consola:
java -Djava.net.preferIPv4Stack=true -jar eureka-server\target\eureka-server-1.0.0.jar
java -Djava.net.preferIPv4Stack=true -jar usuarios-service\target\usuarios-service-1.0.0.jar
java -Djava.net.preferIPv4Stack=true -jar puntos-service\target\puntos-service-1.0.0.jar
java -Djava.net.preferIPv4Stack=true -jar api-gateway\target\api-gateway-1.0.0.jar
```

### Dashboards y Consolas Web H2:
* **Eureka Server:** `http://localhost:8761/` (muestra `API-GATEWAY`, `USUARIOS-SERVICE` y `PUNTOS-SERVICE` en estado `UP`)
* **API Gateway Health:** `http://localhost:8080/actuator/health`
* **H2 `usuarios-service`:** `http://localhost:8081/h2-console` · JDBC URL `jdbc:h2:mem:usuarios_db` · Usuario `sa` · Clave *(vacía)*
* **H2 `puntos-service`:** `http://localhost:8082/h2-console` · JDBC URL `jdbc:h2:mem:puntos_db` · Usuario `sa` · Clave *(vacía)*

---

## 📡 3. Catálogo de Endpoints (enrutados por `api-gateway` en `:8080`)

### 👤 `usuarios-service` (`/api/usuarios/**` → `lb://USUARIOS-SERVICE`)

| Método | Endpoint | Descripción | Body / Parámetros |
| :--- | :--- | :--- | :--- |
| **GET** | `/api/usuarios` | Listar todos los usuarios | Ninguno |
| **GET** | `/api/usuarios/ranking` | Listar usuarios ordenados por puntaje | Ninguno |
| **GET** | `/api/usuarios/{id}` | Obtener usuario por ID | Ninguno |
| **POST** | `/api/usuarios` | Registrar nuevo usuario | JSON de `Usuario` |
| **POST** | `/api/usuarios/login` | Iniciar sesión / Autenticación | `{"emailOrAlias": "...", "password": "..."}` |
| **PUT** | `/api/usuarios/{id}/puntaje` | Sumar puntos y QRs al jugador | `{"puntosGanados": 20, "incrementoQr": true}` |
| **PUT** | `/api/usuarios/{id}/perfil` | Modificar datos de perfil | JSON con campos a actualizar |
| **PUT** | `/api/usuarios/recuperar-password` | Recuperar o restablecer contraseña | `{"emailOrAlias": "...", "nuevaPassword": "..."}` |
| **DELETE** | `/api/usuarios/{id}` | Eliminar usuario por ID | Ninguno |

### 📍 `puntos-service` (`/api/puntos/**` → `lb://PUNTOS-SERVICE`)

| Método | Endpoint | Descripción | Body / Parámetros |
| :--- | :--- | :--- | :--- |
| **GET** | `/api/puntos` | Listar todos los puntos o filtrar | Opcional: `?comuna=...` o `?categoria=...` |
| **GET** | `/api/puntos/{id}` | Obtener detalle de un punto por ID | Ninguno |
| **GET** | `/api/puntos/qr/{codigoQr}` | Validar hito por código QR | Parámetro `codigoQr` en URL |
| **POST** | `/api/puntos` | Crear nuevo punto en terreno | JSON de `PuntoInteres` |
| **PUT** | `/api/puntos/{id}` | Editar punto o cápsula educativa IA | JSON con nuevos datos |
| **DELETE** | `/api/puntos/{id}` | Eliminar un punto | Ninguno |
| **PATCH** | `/api/puntos/{id}/completar` | Marcar punto como completado | Opcional: `?selfie=true` |

---

## 🛡️ 4. POO y Datos Iniciales Precargados
* **Herencia y Polimorfismo (`EntidadBase`):** Cada microservicio de dominio define `@MappedSuperclass EntidadBase` con `fechaRegistro` y el método abstracto `obtenerResumen()`, sobrescrito con `@Override` en `Usuario` y `PuntoInteres`.
* **4 Roles precargados (`usuarios_db`, clave `123`):**
  * `admin@duocuc.cl` (`Admin`)
  * `gencont@duocuc.cl` (`GenCont`)
  * `supervisor@duocuc.cl` (`Supervisor`)
  * `estudiante@duocuc.cl` (`Cliente`)
* **6 Hitos de Santiago precargados (`puntos_db`):** La Moneda, Plaza de Armas, Parque Forestal, Sede Duoc UC CITT Alonso de Ovalle, Cerro Santa Lucía y Museo Nacional de Bellas Artes.

---

## 👥 5. Equipo, Repositorios y Trello
* **Integrantes:** Maximiliano Dinamarca (`@kottaJS`), Matías Carrasco (`@matiascarrasco-gif`), Constanza Arellano (`@coniarellano04`).
* **App Móvil Android:** https://github.com/kottaJS/AprendoIA
* **Microservicios Spring Cloud:** https://github.com/kottaJS/AprendoIA-Backend
* **Tablero Trello:** https://trello.com/b/D9Kg6ruR/aprendo-ia-jugando-en-santiago-dsy1105-006d
