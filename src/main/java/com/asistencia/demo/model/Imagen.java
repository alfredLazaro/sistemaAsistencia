package com.asistencia.demo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "imagen")
public class Imagen {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idImagen;

    @Column(name = "nombre_archivo", nullable = false)
    private String nombre_archivo;

    @Column(name = "ruta_completa", nullable = false)
    private String ruta_completa;

    @Column(name = "mime_type", nullable = false)
    private String mime_type; //image/png o el formato requerido

    // Relacion muchos a uno: muchas imagenes pertenecen a un empleado
    @ManyToOne
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    // --- 1. CONSTRUCTOR SIN ARGUMENTOS (Requerido por JPA) ---
    public Imagen() {
    }

    // --- 2. CONSTRUCTOR CON ARGUMENTOS (Excluyendo el ID auto-generado) ---
    public Imagen(String nombre_archivo, String ruta_completa, String mime_type, Empleado empleado) {
        this.nombre_archivo = nombre_archivo;
        this.ruta_completa = ruta_completa;
        this.mime_type = mime_type;
        this.empleado = empleado;
    }

    // --- 3. GETTERS Y SETTERS ---

    public Integer getIdImagen() {
        return idImagen;
    }

    public void setIdImagen(Integer idImagen) {
        this.idImagen = idImagen;
    }

    public String getNombre_archivo() {
        return nombre_archivo;
    }

    public void setNombre_archivo(String nombre_archivo) {
        this.nombre_archivo = nombre_archivo;
    }

    public String getRuta_completa() {
        return ruta_completa;
    }

    public void setRuta_completa(String ruta_completa) {
        this.ruta_completa = ruta_completa;
    }

    public String getMime_type() {
        return mime_type;
    }

    public void setMime_type(String mime_type) {
        this.mime_type = mime_type;
    }

    public Empleado getEmpleado() {
        return empleado;
    }

    public void setEmpleado(Empleado empleado) {
        this.empleado = empleado;
    }
}