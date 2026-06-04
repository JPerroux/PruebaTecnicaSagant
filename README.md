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

Crear una notificacion:

```bash
curl -X POST http://localhost:8080/api/notifications \
  -H "Content-Type: application/json" \
  -d '{"recipient":"user@example.com","subject":"Demo","body":"Mensaje de prueba","channel":"EMAIL","priority":"HIGH"}'
```

El worker con scheduler procesa notificaciones pendientes cada `30000` ms por defecto. Se puede ajustar con la variable `NOTIFICATIONS_WORKER_DELAY_MS`.

## Base de datos

Liquibase crea la tabla `notifications` al iniciar la aplicacion. La configuracion local por defecto apunta a:

- URL: `jdbc:postgresql://localhost:5432/sagant_notifications`
- Usuario: `sagant`
- Password: `sagant`
