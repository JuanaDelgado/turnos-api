# Turnos API

![CI](https://github.com/JuanaDelgado/turnos-api/actions/workflows/ci.yml/badge.svg)

API REST para gestionar los turnos de un consultorio: profesionales, clientes y reservas, con reglas de negocio, autenticación con JWT y permisos por rol.

**Demo:** https://turnos-api-d3mj.onrender.com/swagger-ui.html
(La primera carga puede tardar un minuto: el servidor gratuito se duerme cuando no se usa).

## Cómo probarla

1. En Swagger, registrate con `POST /auth/register` (quedás como CLIENTE).
2. Hacé login con `POST /auth/login` y copiá el token.
3. Tocá **Authorize**, pegá el token y probá los endpoints.

Usuario de prueba con rol PROFESIONAL (puede confirmar turnos): `sebastian@turnos.com` / `Sebastian2026!`

## Tecnologías

- Java 21 y Spring Boot 4
- Spring Web, Spring Data JPA (Hibernate) y Bean Validation
- Spring Security con JWT (JJWT)
- PostgreSQL y Flyway
- JUnit 5, Mockito, MockMvc y Testcontainers; cobertura con JaCoCo
- Docker y Docker Compose
- GitHub Actions (CI) y Render (deploy)
- Swagger (springdoc-openapi)

## Funcionalidades

- Registro y login con token JWT; contraseñas encriptadas con BCrypt.
- Roles ADMIN, PROFESIONAL y CLIENTE, con permisos por URL y por método.
- CRUD de profesionales y clientes.
- Reserva de turnos con reglas de negocio:
    - No se puede reservar en el pasado ni fuera del horario de atención (9 a 18 hs).
    - Un profesional no puede tener dos turnos activos a la misma hora.
    - Un cliente no puede tener más de 3 turnos pendientes.
- Ciclo de vida del turno: PENDIENTE → CONFIRMADO → COMPLETADO, o CANCELADO. Un turno cancelado libera su horario.
- Consultas con filtros, agenda por profesional entre fechas y paginación.
- Errores con formato único y el código HTTP correcto (400, 401, 403, 404, 409).

## Arquitectura

Arquitectura en capas: **controller** (HTTP) → **service** (reglas de negocio) → **repository** (acceso a datos). Los controllers reciben y devuelven DTOs, nunca entidades.

## Modelo de datos

```mermaid
erDiagram
    CLIENTES ||--o{ TURNOS : reserva
    PROFESIONALES ||--o{ TURNOS : atiende
    CLIENTES {
        bigint id PK
        varchar nombre
        varchar email
        varchar telefono
    }
    PROFESIONALES {
        bigint id PK
        varchar nombre
        varchar especialidad
    }
    TURNOS {
        bigint id PK
        bigint cliente_id FK
        bigint profesional_id FK
        timestamp fecha_hora
        varchar estado
    }
    USUARIOS {
        bigint id PK
        varchar email
        varchar password
        varchar rol
    }
```

## Cómo correrla en tu compu

Requisitos: Docker.

```bash
git clone https://github.com/TU-USUARIO/turnos-api.git
cd turnos-api
cp .env.example .env    # completá los valores
docker compose up --build
```

La API queda en http://localhost:8080 y Swagger en http://localhost:8080/swagger-ui.html.

Para correr los tests (con Docker prendido): `./mvnw verify`

## Decisiones técnicas

- **DTOs:** separan la API de las entidades, así se puede cambiar la base sin romper la API, y nunca se exponen datos sensibles como contraseñas.
- **JWT stateless:** el servidor no guarda sesiones; cada pedido trae su token firmado y con vencimiento.
- **Reglas en dos capas:** el service valida y da mensajes claros; la base hace cumplir las restricciones críticas (por ejemplo, un índice único parcial que impide dos turnos activos en el mismo horario).
- **Flyway en lugar de `ddl-auto`:** la estructura de la base está versionada en scripts SQL.
- **Testcontainers:** los tests de integración corren contra un PostgreSQL real en Docker, no contra una base en memoria.
- **Secretos en variables de entorno:** nada sensible queda en el código.

## Próximos pasos

- Vincular cada usuario CLIENTE con su cliente, para que solo vea y cancele sus propios turnos.
- Marcar automáticamente como COMPLETADOS los turnos que ya pasaron.

## Autora

Juana Delgado · [LinkedIn](https://www.linkedin.com/in/juana-delgado-826499291) · [GitHub](https://github.com/JuanaDelgado)
