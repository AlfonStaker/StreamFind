package com.streamfind.streamfind.repository;

import com.streamfind.streamfind.model.Suscripcion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SuscripcionRepository extends JpaRepository<Suscripcion, Long> {

    List<Suscripcion> findByUsuarioId(Long usuarioId);

    Optional<Suscripcion> findFirstByUsuarioIdOrderByFechaInicioDesc(Long usuarioId);

    Optional<Suscripcion> findFirstByUsuarioIdAndEstadoOrderByFechaInicioDesc(
            Long usuarioId, String estado);
}