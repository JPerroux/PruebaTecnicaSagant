# PruebaTecnicaSagant

Prueba tecnica de notificaciones para Sagant.

## Stack

- Java 17
- Spring Boot 3.5.14
- Maven
- PostgreSQL
- Liquibase
- Docker y Docker Compose

## Arquitectura

El proyecto sigue una arquitectura de puertos y adaptadores:

- `domain`: modelo y reglas de dominio.
- `application`: casos de uso y puertos de entrada/salida.
- `adapters`: adaptadores de entrada REST/worker y adaptador de salida JPA.
- `common`: componentes transversales como manejo de errores.

## Ejecutar con Docker

```bash
docker compose up --build
```

La API queda disponible en `http://localhost:8080`.

Swagger UI queda disponible en `http://localhost:8080/swagger-ui.html`.

## Endpoints

Obtener token JWT:

```bash
curl -X POST http://localhost:8080/api/auth/token \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin"}'
```

Crear una notificacion:

```bash
curl -X POST http://localhost:8080/api/notifications \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <accessToken>" \
  -d '{"recipient":"user@example.com","subject":"Demo","body":"Mensaje de prueba","channel":"LOG","priority":"HIGH"}'
```

El endpoint `POST /api/notifications` requiere JWT. El endpoint `POST /api/auth/token`, Swagger UI y `GET /actuator/health` son publicos.

Variables de autenticacion:

- `JWT_SECRET`: secreto HMAC para firmar y validar JWT. Debe tener al menos 32 bytes.
- `JWT_EXPIRES_IN_MINUTES`: expiracion del token en minutos. Por defecto `60`.
- `AUTH_USERNAME`: usuario para emitir tokens. Por defecto `admin`.
- `AUTH_PASSWORD`: password para emitir tokens. Por defecto `admin`.

El worker con scheduler procesa notificaciones pendientes cada `30000` ms por defecto. Se puede ajustar con la variable `NOTIFICATIONS_WORKER_DELAY_MS`.

Actualmente los canales implementados para despacho son `LOG` y `EMAIL`.

Para `LOG`, la notificacion se emite como una linea JSON estructurada en logs y luego se marca como `PROCESSED`.

Para `EMAIL`, la notificacion se envia usando la configuracion SMTP de Spring Mail. El remitente por defecto es `no-reply@javier.local` y se puede ajustar con `NOTIFICATIONS_EMAIL_FROM`.

Si no se configura SMTP, el dispatcher `EMAIL` no se registra y la aplicacion arranca normalmente. Las notificaciones `EMAIL` pendientes fallaran como canal no soportado, quedaran `PENDING`, aumentaran prioridad y generaran un registro en `notification_dispatch_errors`.

Variables SMTP habituales:

- `NOTIFICATIONS_EMAIL_FROM`
- `SPRING_MAIL_HOST`
- `SPRING_MAIL_PORT`
- `SPRING_MAIL_USERNAME`
- `SPRING_MAIL_PASSWORD`
- `SPRING_MAIL_SMTP_AUTH`
- `SPRING_MAIL_SMTP_STARTTLS_ENABLE`

Ejemplo con Docker Compose:

```bash
SPRING_MAIL_HOST=smtp.example.com \
SPRING_MAIL_PORT=587 \
SPRING_MAIL_USERNAME=user@example.com \
SPRING_MAIL_PASSWORD=secret \
NOTIFICATIONS_EMAIL_FROM=user@example.com \
docker compose up --build
```

Tambien se pueden definir esas variables en un archivo `.env` junto a `docker-compose.yml`.

Las notificaciones pendientes se procesan por prioridad: `HIGH`, luego `MEDIUM`, luego `LOW`. Dentro de una misma prioridad se procesan por fecha de creacion ascendente.

Si falla el despacho de una notificacion:

- Se registra el error en logs.
- La notificacion permanece en estado `PENDING`.
- La prioridad aumenta de `LOW` a `MEDIUM`, o de `MEDIUM` a `HIGH`. Si ya es `HIGH`, se mantiene.
- Se guarda un registro en la tabla `notification_dispatch_errors`.
- El worker continua procesando las siguientes notificaciones pendientes.

La tabla `notification_dispatch_errors` guarda:

- `notification_id`: id de la notificacion que fallo.
- `channel`: canal usado para el despacho.
- `priority`: prioridad resultante luego del fallo.
- `error_type`: clase de la excepcion.
- `error_message`: mensaje del error.
- `failed_at`: fecha y hora del fallo.

## Base de datos

Liquibase crea las tablas `notifications` y `notification_dispatch_errors` al iniciar la aplicacion. La configuracion local por defecto apunta a:

- URL: `jdbc:postgresql://localhost:5432/sagant_notifications`
- Usuario: `sagant`
- Password: `sagant`
