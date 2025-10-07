package com.asistencia.demo.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
@Entity
@Table(name = "codigo_qr")
public class CodigoQR {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idCodigoQR;
    
    @Column(name = "codigo", length = 255, nullable = false, unique = true)
    private String codigo; // Código único del QR
    
    @Column(name = "fecha_generacion", nullable = false)
    private LocalDateTime fechaGeneracion;
    
    @Column(name = "fecha_expiracion", nullable = false)
    private LocalDateTime fechaExpiracion;
    
    @Column(name = "utilizado")
    private Boolean utilizado = false;
    
    @Column(name = "fecha_utilizacion")
    private LocalDateTime fechaUtilizacion;
    
    @ManyToOne
    @JoinColumn(name = "id_ubicacion", nullable = false)
    private Ubicacion ubicacion;
    
    @ManyToOne
    @JoinColumn(name = "id_administrador_generador")
    private Administrador administradorGenerador;
    
    public CodigoQR(){}
    // Getters y setters
}