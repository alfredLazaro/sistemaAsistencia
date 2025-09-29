package com.asistencia.model;

import javax.persistence.*;
//import javax.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "estudiante")
public class Estudiante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Corregido
    private Integer idEstudiante;
    
    
    @Column(name = "cedula_identidad", length = 20, unique = true, nullable = false)
    private String cedulaIdentidad;
    
    @Column(name = "correo_institucional", length = 100, unique = true, nullable = false)
    private String correoInstitucional;
    
    @Column(name = "nro_celular", length = 15)
    private String nroCelular;
    
    @Column(name = "creation_date")
    private LocalDateTime creationDate;
    
    @Column(name = "update_date")
    private LocalDateTime updateDate;

    // Constructor vacío (OBLIGATORIO para JPA)
    public Estudiante() {
    }

    // Constructor con parámetros
    public Estudiante(String cedulaIdentidad, String correoInstitucional, String nroCelular) {
        this.cedulaIdentidad = cedulaIdentidad;
        this.correoInstitucional = correoInstitucional;
        this.nroCelular = nroCelular;
        this.creationDate = LocalDateTime.now();
    }

    // 🔄 Método para actualización automática de fechas
    @PrePersist
    protected void onCreate() {
        creationDate = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updateDate = LocalDateTime.now();
    }

    // 📝 Getters y Setters (OBLIGATORIOS)
    public Integer getIdEstudiante() {
        return idEstudiante;
    }

    public void setIdEstudiante(Integer idEstudiante) {
        this.idEstudiante = idEstudiante;
    }

    public String getCedulaIdentidad() {
        return cedulaIdentidad;
    }

    public void setCedulaIdentidad(String cedulaIdentidad) {
        this.cedulaIdentidad = cedulaIdentidad;
    }

    public String getCorreoInstitucional() {
        return correoInstitucional;
    }

    public void setCorreoInstitucional(String correoInstitucional) {
        this.correoInstitucional = correoInstitucional;
    }

    public String getNroCelular() {
        return nroCelular;
    }

    public void setNroCelular(String nroCelular) {
        this.nroCelular = nroCelular;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }

    public LocalDateTime getUpdateDate() {
        return updateDate;
    }

    public void setUpdateDate(LocalDateTime updateDate) {
        this.updateDate = updateDate;
    }
}