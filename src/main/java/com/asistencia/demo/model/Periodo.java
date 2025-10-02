package com.asistencia.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "periodo")

public class Periodo{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idPeriodo;

    @column(name = "dia_semana")
    private Integer diaSemana;

    @column(name = "hora_ingreso")
    private Integer horaIngreso;

    @column(name = "hora_salida")
    private Integer horaSalida;
}