package com.baniterio.api.logs;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SesionDemoRepository extends JpaRepository<SesionDemo, Long> {

    /** La sesión abierta más reciente del usuario, para actualizar su última actividad. */
    SesionDemo findTopByUsuarioIdOrderByInicioDesc(Long usuarioId);

    Page<SesionDemo> findAllByOrderByInicioDesc(Pageable pageable);
}
