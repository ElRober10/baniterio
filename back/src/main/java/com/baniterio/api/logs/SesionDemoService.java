package com.baniterio.api.logs;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import com.baniterio.api.admin.SinPermisoException;
import com.baniterio.api.auth.ServicioPermisos;
import com.baniterio.api.identidad.UsuarioRepository;
import com.baniterio.api.logs.dto.SesionDemoDto;
import com.baniterio.api.logs.dto.SesionDemoPageDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Registra cuándo entra la cuenta demo y cuánto rato se le ve navegar.
 * Nunca deja que un fallo suyo tumbe el login ni una petición normal.
 */
@Service
public class SesionDemoService {

    private static final Logger log = LoggerFactory.getLogger(SesionDemoService.class);

    private final SesionDemoRepository repo;
    private final UsuarioRepository usuarios;
    private final ServicioPermisos permisos;

    public SesionDemoService(SesionDemoRepository repo, UsuarioRepository usuarios, ServicioPermisos permisos) {
        this.repo = repo;
        this.usuarios = usuarios;
        this.permisos = permisos;
    }

    /**
     * Lo llama {@link com.baniterio.api.auth.AuthService#login} cuando entra la cuenta demo.
     * {@code REQUIRES_NEW} porque {@code login} corre en una transacción de solo lectura: esta
     * escritura necesita la suya propia aparte.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarEntrada(Long usuarioId) {
        try {
            Instant ahora = Instant.now();
            repo.save(SesionDemo.builder()
                    .usuario(usuarios.getReferenceById(usuarioId))
                    .inicio(ahora)
                    .ultimaActividad(ahora)
                    .build());
        } catch (Exception e) {
            log.warn("no se pudo registrar la entrada de la sesión demo", e);
        }
    }

    /** Lo llama {@link com.baniterio.api.auth.JwtAuthenticationFilter} en cada petición de la cuenta demo. */
    @Transactional
    public void registrarActividad(Long usuarioId) {
        try {
            SesionDemo sesion = repo.findTopByUsuarioIdOrderByInicioDesc(usuarioId);
            if (sesion != null) {
                sesion.setUltimaActividad(Instant.now());
            }
        } catch (Exception e) {
            log.warn("no se pudo actualizar la actividad de la sesión demo", e);
        }
    }

    /** Consulta paginada para la pantalla de admin. Solo administradores de verdad. */
    @Transactional(readOnly = true)
    public SesionDemoPageDto listar(Long usuarioIdSolicitante, int pagina, int tamano) {
        if (usuarioIdSolicitante == null || !permisos.esAdministrador(usuarioIdSolicitante)) {
            throw new SinPermisoException();
        }
        int paginaSegura = Math.max(pagina, 0);
        int tamanoSeguro = Math.min(Math.max(tamano, 1), 200);

        Page<SesionDemo> resultado = repo.findAllByOrderByInicioDesc(PageRequest.of(paginaSegura, tamanoSeguro));
        List<SesionDemoDto> contenido = resultado.getContent().stream().map(this::aDto).toList();
        return new SesionDemoPageDto(contenido, resultado.getTotalElements(), paginaSegura, tamanoSeguro);
    }

    private SesionDemoDto aDto(SesionDemo s) {
        long segundos = Duration.between(s.getInicio(), s.getUltimaActividad()).getSeconds();
        return new SesionDemoDto(s.getId(), s.getInicio(), s.getUltimaActividad(), segundos);
    }
}
