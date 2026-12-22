package com.baniterio.api.identidad;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PagoDeclaradoRepository extends JpaRepository<PagoDeclarado, Long> {

    Optional<PagoDeclarado> findByEventoIdAndDeclaradoPorIdAndEstado(
            Long eventoId, Long declaradoPorId, EstadoPagoDeclarado estado);

    /** La última declaración de ese usuario en ese evento, sea cual sea su estado. */
    Optional<PagoDeclarado> findFirstByEventoIdAndDeclaradoPorIdOrderByCreatedAtDesc(
            Long eventoId, Long declaradoPorId);

    /** Sin acotar por peña: úsala solo si ya has filtrado por peña de otro modo (hoy no hay ningún caso así). */
    List<PagoDeclarado> findByEstadoOrderByCreatedAtAsc(EstadoPagoDeclarado estado);

    /** Igual que {@link #findByEstadoOrderByCreatedAtAsc}, pero solo de la peña dada: evita que un admin vea pagos declarados de otra peña. */
    List<PagoDeclarado> findByEstadoAndEvento_Pena_IdOrderByCreatedAtAsc(EstadoPagoDeclarado estado, Long penaId);

    List<PagoDeclarado> findByEventoIdAndEstado(Long eventoId, EstadoPagoDeclarado estado);

    /** Una declaración de pago de un evento de la peña dada, o vacío si es de otra peña. Evita el IDOR de confirmar/rechazar el pago de otra peña adivinando su id. */
    Optional<PagoDeclarado> findByIdAndEvento_Pena_Id(Long id, Long penaId);
}
