CREATE TABLE clientes (
                          id        BIGSERIAL PRIMARY KEY,
                          nombre    VARCHAR(100) NOT NULL,
                          email     VARCHAR(100) NOT NULL UNIQUE,
                          telefono  VARCHAR(20)
);

CREATE TABLE profesionales (
                               id            BIGSERIAL PRIMARY KEY,
                               nombre        VARCHAR(100) NOT NULL,
                               especialidad  VARCHAR(100) NOT NULL
);

CREATE TABLE turnos (
                        id              BIGSERIAL PRIMARY KEY,
                        cliente_id      BIGINT NOT NULL REFERENCES clientes(id),
                        profesional_id  BIGINT NOT NULL REFERENCES profesionales(id),
                        fecha_hora      TIMESTAMP NOT NULL,
                        estado          VARCHAR(20) NOT NULL
);

CREATE INDEX idx_turnos_fecha_hora ON turnos (fecha_hora);

CREATE UNIQUE INDEX uq_turnos_profesional_fecha_activos
    ON turnos (profesional_id, fecha_hora)
    WHERE estado <> 'CANCELADO';

CREATE TABLE usuarios (
                          id        BIGSERIAL PRIMARY KEY,
                          email     VARCHAR(255) NOT NULL UNIQUE,
                          password  VARCHAR(255) NOT NULL,
                          rol       VARCHAR(20) NOT NULL
);