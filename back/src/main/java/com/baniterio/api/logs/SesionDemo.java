package com.baniterio.api.logs;

import java.time.Instant;

import com.baniterio.api.identidad.Usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Una entrada de la cuenta demo ({@code 666666666}): cuándo entró y la última
 * vez que se le vio hacer una petición. La duración de la sesión es
 * {@code ultimaActividad - inicio}; no hay evento de logout explícito (el JWT
 * es stateless), así que se aproxima con la última petición vista.
 */
@Entity
@Table(name = "sesion_demo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SesionDemo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private Instant inicio;

    @Column(name = "ultima_actividad", nullable = false)
    private Instant ultimaActividad;
}
