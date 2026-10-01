package com.baniterio.api.logs;

import com.baniterio.api.auth.UsuarioPrincipal;
import com.baniterio.api.logs.dto.SesionDemoPageDto;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Seguimiento de cuándo entra la cuenta demo y cuánto rato navega. */
@Tag(name = "Sesiones demo", description = "Seguimiento de entradas de la cuenta demo pública.")
@RestController
@RequestMapping("/api/v1/sesiones-demo")
public class SesionDemoController {

    private final SesionDemoService service;

    public SesionDemoController(SesionDemoService service) {
        this.service = service;
    }

    /** Consulta paginada. Solo administrador (lo comprueba el servicio). */
    @GetMapping
    public SesionDemoPageDto listar(@AuthenticationPrincipal UsuarioPrincipal principal,
            @RequestParam(defaultValue = "0") int pagina, @RequestParam(defaultValue = "50") int tamano) {
        return service.listar(principal == null ? null : principal.id(), pagina, tamano);
    }
}
