CREATE TABLE sesion_demo (
    id BIGSERIAL PRIMARY KEY,
    usuario_id BIGINT NOT NULL REFERENCES usuario(id),
    inicio TIMESTAMP NOT NULL,
    ultima_actividad TIMESTAMP NOT NULL
);

CREATE INDEX idx_sesion_demo_usuario_inicio ON sesion_demo (usuario_id, inicio DESC);
