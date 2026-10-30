package com.streamfind.streamfind.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "planes", uniqueConstraints = {
        @UniqueConstraint(name = "uk_plan_nombre_plataforma", columnNames = {"nombre", "plataforma_id"})
})
public class Plan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plataforma_id", nullable = false)
    private Plataforma plataforma;

    public Plan() {
    }

    public Plan(String nombre, BigDecimal precio, Plataforma plataforma) {
        this.nombre = nombre;
        this.precio = precio;
        this.plataforma = plataforma;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public Plataforma getPlataforma() {
        return plataforma;
    }

    public void setPlataforma(Plataforma plataforma) {
        this.plataforma = plataforma;
    }
}
