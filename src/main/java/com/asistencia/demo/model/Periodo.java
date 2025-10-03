package com.asistencia.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "periodo")

public class Periodo{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idPeriodo;

    @Column(name = "dia_semana")
    private Integer diaSemana;

    @Column(name = "hora_ingreso")
    private Integer horaIngreso;

    @Column(name = "hora_salida")
    private Integer horaSalida;
}