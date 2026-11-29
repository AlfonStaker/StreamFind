package com.streamfind.streamfind.repository;

import com.streamfind.streamfind.model.PlanSuscripcion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PlanSuscripcionRepository
        extends JpaRepository<PlanSuscripcion, Long> {

    Optional<PlanSuscripcion> findByNombre(String nombre);
}
