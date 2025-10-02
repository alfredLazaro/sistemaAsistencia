package com.asistencia.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name= "administrador")
public class Administrador{

    @Id
    @GenerativeValue(strategy = GeneratedType.IDENTITY)
    private Integer idEstudiante;

    @Column(name = "usuario", length = 20, unique = true, nullable = false)
    private String usuario;

    @column(name = "password", length = 30, nullable = false)
    private String password;

    public Administrador(){

    }
    
}