# TexAssist · Backend (Spring Boot 3 + Java 21 + MySQL 9.3)

API segura del asistente operativo textil. **Todas las rutas exigen JWT**, excepto `POST /api/auth/login` y `POST /api/auth/refresh`.

## Requisitos
- Java 21 · MySQL 9.3 en `localhost:3306` · IntelliJ IDEA (Maven viene incluido en el proyecto: `mvnw`)

## Pasos para ejecutar (Windows)
1. Abre la carpeta `texassist-backend` en **IntelliJ** (File > Open). Espera a que descargue las dependencias de Maven.
2. Copia `src/main/resources/application-local.example.properties` como **`application-local.properties`** (misma carpeta) y completa:
   - `DB_PASSWORD` = tu contraseña de MySQL.
   - `JWT_SECRET` = una cadena aleatoria de 64 caracteres o más.
   - `NLP_API_KEY` = la misma clave que pondrás en el `.env` del servicio Python.
3. Ejecuta `TexAssistApplication`. La base `texassist` se crea sola y se cargan los scripts `schema.sql` y `data.sql`
   (idempotentes, se pueden ejecutar varias veces). También están en `database/` para ejecutarlos a mano en Workbench.
4. Verás `Started TexAssistApplication` en el puerto **8080**.

> Si el servicio Python está apagado, el asistente **sigue funcionando** en *modo básico* (motor de respaldo en Java).

## Usuarios de demostración (clave `Demo2026!`)
| Usuario | Perfil | Área |
|---|---|---|
| operario.tin | Operario | Tintorería |
| operario.cos | Operario | Costura |
| supervisor.tin | Supervisor | Tintorería |
| supervisor.cos | Supervisor | Costura |
| planeamiento | Planeamiento | — |

## Pruebas
`mvnw.cmd test` (o clic derecho en `src/test/java` > Run Tests en IntelliJ). Incluye pruebas de:
reglas de visibilidad por perfil (RNF02), secuencia productiva al registrar avance, riesgo de entrega y motor de respaldo.

## Seguridad aplicada
- Contraseñas con **BCrypt**; bloqueo de cuenta tras 5 intentos fallidos (5 min) y límite de 10 intentos/min por IP.
- **JWT de 15 min** con rol en el token + **refresh token rotativo** (un solo uso, guardado como hash SHA-256; si se reutiliza, se cierran todas las sesiones).
- Autorización por rol con `@PreAuthorize` **y** filtrado de datos por perfil en los servicios (RNF02).
- CORS solo para `http://localhost:4200`; cabeceras de seguridad (CSP, X-Frame-Options DENY, no-referrer).
- Bean Validation en todos los DTOs; nunca se exponen entidades JPA.
- Errores uniformes sin stack traces ni mensajes internos; secretos solo por configuración local (sin valores por defecto).
- El servicio Python solo escucha en `127.0.0.1` y exige clave interna (`X-Internal-Key`).

## Endpoints principales
| Método | Ruta | Perfil |
|---|---|---|
| POST | /api/auth/login · /api/auth/refresh | público |
| POST | /api/auth/logout · GET /api/auth/me | autenticado |
| POST | /api/asistente/consultar | todos |
| GET | /api/pedidos | Supervisor, Planeamiento |
| GET | /api/pedidos/{codigo} | todos (vista filtrada por perfil) |
| PATCH | /api/pedidos/{codigo}/etapas/{area} | Supervisor del área |
| GET/POST | /api/incidencias | todos (lista filtrada por perfil) |
| PATCH | /api/incidencias/{id}/estado | Supervisor del área |
| GET | /api/procedimientos · /api/responsables · /api/catalogos | todos (filtrado por perfil) |
| GET | /api/consultas/sin-respuesta · /api/panel/resumen | Supervisor, Planeamiento |
