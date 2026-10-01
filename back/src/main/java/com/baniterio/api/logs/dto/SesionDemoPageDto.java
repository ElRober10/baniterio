package com.baniterio.api.logs.dto;

import java.util.List;

public record SesionDemoPageDto(List<SesionDemoDto> contenido, long total, int pagina, int tamano) {
}
