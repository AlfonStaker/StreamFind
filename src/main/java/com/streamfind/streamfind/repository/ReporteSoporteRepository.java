package com.streamfind.streamfind.repository;

import com.streamfind.streamfind.model.ReporteSoporte;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReporteSoporteRepository extends JpaRepository<ReporteSoporte, Long> {
    List<ReporteSoporte> findAllByOrderByFechaRegistroDesc();
    List<ReporteSoporte> findByUsuarioIdOrderByFechaRegistroDesc(Long usuarioId);
}
