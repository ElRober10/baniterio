package com.baniterio.api.logs.dto;

import java.time.Instant;

/** Fila del listado `GET /api/v1/sesiones-demo`. `segundosNavegando` ya viene calculado. */
public record SesionDemoDto(long id, Instant inicio, Instant ultimaActividad, long segundosNavegando) {
}
