package com.baniterio.api.identidad;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a BBDD para {@link Cuenta}. */
public interface CuentaRepository extends JpaRepository<Cuenta, Long> {

    /** Cuentas de la peña. El orden de la sección Cuentas lo pone {@code CuentaConsultaService}. */
    List<Cuenta> findByPenaId(Long penaId);

    /**
     * Una cuenta de la peña del que pregunta, o vacío si no es suya (aunque exista con
     * ese id en otra peña). Único punto de acceso a una {@link Cuenta} por id: evita el
     * IDOR de leer/editar la cuenta de otra peña adivinando su id.
     */
    Optional<Cuenta> findByIdAndPenaId(Long id, Long penaId);

    Optional<Cuenta> findByPenaIdAndNombre(Long penaId, String nombre);

    boolean existsByPenaIdAndNombreIgnoreCase(Long penaId, String nombre);
}
