package com.asistencia.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "Usuario")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idUsuario;
    @column(name = "nombre", length = 30, unique = true, nullable = false)
    private String nombre;

    @column(name = "apellido", length = 40, unique = true, nullable = false)
    private String apellido;

    @Column(name = "cedula_identidad", length = 20, unique = true, nullable = false)
    private String cedulaIdentidad;
    
    @Column(name = "correo_institucional", length = 100, unique = true, nullable = false)
    private String correoInstitucional;
    
    @Column(name = "nro_celular", length = 15)
    private String telefono;
    
    @Column(name = "creation_date")
    private LocalDateTime creationDate;
    
    @Column(name = "update_date")
    private LocalDateTime updateDate;

    public Usuario(){

    }
    public Usuario(String nombre, String apellido,String cedulaIdentidad, String correoInstitucional, String telefono) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.cedulaIdentidad = cedulaIdentidad;
        this.correoInstitucional = correoInstitucional;
        this.telefono = telefono;
        this.creationDate = LocalDateTime.now();
    }
    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }
    
    public String getCedulaIdentidad() { return cedulaIdentidad; }
    public void setCedulaIdentidad(String cedulaIdentidad) { this.cedulaIdentidad = cedulaIdentidad; }
    
    public String getCorreoInstitucional() { return correoInstitucional; }
    public void setCorreoInstitucional(String correoInstitucional) { this.correoInstitucional = correoInstitucional; }
    
    public String gettelefono() { return telefono; }
    public void settelefono(String telefono) { this.telefono = telefono; }
    
    public LocalDateTime getCreationDate() { return creationDate; }
    public void setCreationDate(LocalDateTime creationDate) { this.creationDate = creationDate; }
    
    public LocalDateTime getUpdateDate() { return updateDate; }
    public void setUpdateDate(LocalDateTime updateDate) { this.updateDate = updateDate; }

}