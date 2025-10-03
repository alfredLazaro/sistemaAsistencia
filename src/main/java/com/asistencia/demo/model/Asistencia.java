package com.asistencia.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
@Table(name = "asistencia")
public class Asistencia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idAsistencia;
    
    @Column(name = "fecha_asistencia", nullable = false)
    private LocalDate fechaAsistencia;
    
    @Column(name = "hora_entrada_marcada")
    private LocalTime horaEntradaMarcada;
    
    @Column(name = "hora_salida_marcada")
    private LocalTime horaSalidaMarcada;
    
    @Column(name = "tipo_marcado", length = 20) // "ENTRADA", "SALIDA", "COMPLETO"
    private String tipoMarcado;
    
    @Column(name = "estado", length = 20) // "PUNTUAL", "TARDANZA", "AUSENTE", "VACACION"
    private String estado;
    
    @Column(name = "observaciones", length = 255)
    private String observaciones;
    
    // Relación MUCHOS a UNO: Muchas asistencias pertenecen a UN empleado
    @ManyToOne
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;
    
    // Relación MUCHOS a UNO: Una asistencia puede ser supervisada por UN administrador
    @ManyToOne
    @JoinColumn(name = "id_administrador_supervisor")
    private Administrador administradorSupervisor;
    
    // Relación MUCHOS a UNO: Una asistencia se marca desde UNA ubicación
    @ManyToOne
    @JoinColumn(name = "id_ubicacion")
    private Ubicacion ubicacion;
    
    @Column(name = "creation_date")
    private LocalDateTime creationDate;
    
    @PrePersist
    protected void onCreate() {
        creationDate = LocalDateTime.now();
    }
    
    // Constructores, getters y setters
}