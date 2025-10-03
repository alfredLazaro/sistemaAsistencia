package com.asistencia.demo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "ubicacion")
public class Ubicacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idUbicacion;
    
    @Column(name = "nombre", length = 100, nullable = false)
    private String nombre; // Ej: "Oficina Central", "Sucursal Norte"
    
    @Column(name = "direccion", length = 255)
    private String direccion;
    
    @Column(name = "latitud")
    private Double latitud;
    
    @Column(name = "longitud")
    private Double longitud;
    
    @Column(name = "radio_permitido_metros")
    private Integer radioPermitidoMetros = 100; // Radio permitido para marcar asistencia
    
    // Relación UNO a MUCHOS: Una ubicación tiene MUCHAS asistencias
    @OneToMany(mappedBy = "ubicacion")
    private List<Asistencia> asistencias;
    
    // Constructores, getters y setters
}