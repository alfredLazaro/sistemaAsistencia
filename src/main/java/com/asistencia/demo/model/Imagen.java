package com.asistencia.demo.model;

import jakarta.persistence.*;
@Entity
@Table(name = "imagen")
public class Imagen {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idImagen;
    @Column( name = "nombre_archivo", nullable = false)
    private String nombre_archivo;
    @Column( name = "ruta_completa", nullable = false)
    private String ruta_completa;
    @Column( name = "mime_type", nullable = false)
    private String mime_type; //image/png o el formato requerido

}
