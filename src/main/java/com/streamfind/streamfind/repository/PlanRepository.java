package com.streamfind.streamfind.repository;

import com.streamfind.streamfind.model.Plan;
import com.streamfind.streamfind.model.Plataforma;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlanRepository extends JpaRepository<Plan, Long> {
    
    // Método para obtener todos los planes de una plataforma específica
    List<Plan> findByPlataformaId(Long plataformaId);

    // Método fundamental para el Escenario 3: Validar que no se repita el nombre del plan en la misma plataforma
    boolean existsByNombreAndPlataforma(String nombre, Plataforma plataforma);
}