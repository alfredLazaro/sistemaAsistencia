package com.asistencia.demo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "metodo_marcado")
public class MetodoMarcado {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idMetodo;
    
    @Column(name = "nombre", length = 50, nullable = false, unique = true)
    private String nombre; // "QR", "RECONOCIMIENTO_FACIAL"
    
    @Column(name = "descripcion", length = 255)
    private String descripcion;
    
    @Column(name = "activo")
    private Boolean activo = true;
    
    public MetodoMarcado(){}
    // Getters y setters
}