package com.streamfind.streamfind.repository;

import com.streamfind.streamfind.model.Plataforma;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlataformaRepository
        extends JpaRepository<Plataforma, Long> {

    List<Plataforma> findByActivaTrue();

    Optional<Plataforma> findByNombreIgnoreCase(String nombre);
}