package com.streamfind.streamfind.repository;

import com.streamfind.streamfind.model.Favorito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface FavoritoRepository extends JpaRepository<Favorito, Long> {
    
    // Buscar todos los favoritos de un usuario en específico
    List<Favorito> findByUsuarioId(Long usuarioId);

    // Evitar duplicados (Escenario de validación)
    boolean existsByUsuarioIdAndTmdbId(Long usuarioId, int tmdbId);
    
    // Eliminar favorito por usuario y tmdbId
    @Transactional
    void deleteByUsuarioIdAndTmdbId(Long usuarioId, int tmdbId);
}