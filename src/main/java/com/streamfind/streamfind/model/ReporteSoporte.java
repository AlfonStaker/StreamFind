package com.streamfind.streamfind.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reportes_soporte")
public class ReporteSoporte {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;
    @Column(nullable = false, length = 140)
    private String tema;
    @Column(nullable = false, length = 5000)
    private String descripcion;
    @Column(name = "archivo_nombre")
    private String archivoNombre;
    @Column(name = "archivo_tipo")
    private String archivoTipo;
    @Lob
    @Column(name = "archivo_datos", columnDefinition = "LONGBLOB")
    private byte[] archivoDatos;
    @Column(nullable = false, length = 30)
    private String estado = "En Revisión";
    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro = LocalDateTime.now();

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public String getTema() { return tema; }
    public void setTema(String tema) { this.tema = tema; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getArchivoNombre() { return archivoNombre; }
    public void setArchivoNombre(String archivoNombre) { this.archivoNombre = archivoNombre; }
    public String getArchivoTipo() { return archivoTipo; }
    public void setArchivoTipo(String archivoTipo) { this.archivoTipo = archivoTipo; }
    public byte[] getArchivoDatos() { return archivoDatos; }
    public void setArchivoDatos(byte[] archivoDatos) { this.archivoDatos = archivoDatos; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
}
