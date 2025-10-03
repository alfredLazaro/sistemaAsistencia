package com.asistencia.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
@Table(name = "horario")
public class Horario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idHorario;
    
    
    @ElementCollection
    @CollectionTable(name = "horario_dias", joinColumns = @JoinColumn(name = "id_horario"))
    @Column(name = "dia_semana")
    private List<String> diasSemana;
    
    @Column(name = "hora_entrada", nullable = false)
    private LocalTime horaEntrada;
    
    @Column(name = "hora_salida", nullable = false)
    private LocalTime horaSalida;
    
    @Column(name = "tolerancia_minutos")
    private Integer toleranciaMinutos = 10; // Tolerancia para llegar tarde
    
    // Relación UNO a UNO: Un horario pertenece a UN empleado
    @OneToOne
    @JoinColumn(name = "id_empleado")
    private Empleado empleado;
    
    // Constructores, getters y setters
}