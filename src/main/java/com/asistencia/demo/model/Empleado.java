package com.asistencia.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="empleado")
public class Empleado{

    @Id 
    @GeneratedVAlue(strategy = GeneartionType.IDENTITY)
    private Integer idEmpleado;

    @Column( name ="puesto")
    private String puesto;
}