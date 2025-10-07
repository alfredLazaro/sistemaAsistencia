package com.asistencia.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
@Table(name = "registro_facial")
public class RegistroFacial {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idRegistroFacial;
    
    @ManyToOne
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;
    
    @Column(name = "hash_facial", length = 512)
    private String hashFacial; // Hash o embedding facial (NO almacenar imagen)
    
    @Column(name = "modelo_ia", length = 100)
    private String modeloIA; // Modelo de IA usado para el embedding
    
    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;
    
    @Column(name = "activo")
    private Boolean activo = true;
    
    @Column(name = "confianza_minima")
    private Double confianzaMinima = 0.85; // % mínimo de confianza
    
    public RegistroFacial(){}
    // Getters y setters
}