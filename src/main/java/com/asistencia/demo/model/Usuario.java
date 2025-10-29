package com.asistencia.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "usuario")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idUsuario;
    @Column(name = "nombre", length = 100, nullable = false)
    private String nombre;

    @Column(name = "apellido", length = 100, nullable = false)
    private String apellido;

    @Column(name = "cedula_identidad", length = 15, unique = true, nullable = false)
    private String cedulaIdentidad;
    
    @Column(name = "correo_institucional", length = 100, unique = true, nullable = false)
    private String correoInstitucional;
    
    @Column(name = "nro_celular", length = 15)
    private String telefono;

    @Enumerated(EnumType.STRING)
    private Rol rol;
    
    @Column(name = "creation_date")
    private LocalDateTime creationDate;
    
    @Column(name = "update_date")
    private LocalDateTime updateDate;

    public Usuario(){

    }
    public Usuario(String nombre, String apellido,String cedulaIdentidad, String correoInstitucional, String telefono, Rol rol) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.cedulaIdentidad = cedulaIdentidad;
        this.correoInstitucional = correoInstitucional;
        this.telefono = telefono;
        this.rol = rol;
        this.creationDate = LocalDateTime.now();
    }
    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }
    
    public String getNombre(){ return nombre;}
    public void setNombre(String nombre){ this.nombre=nombre;}
    public String getApellido(){ return apellido;}
    public void setApellido(String apellido){ this.apellido=apellido;}
    public String getCedulaIdentidad() { return cedulaIdentidad; }
    public void setCedulaIdentidad(String cedulaIdentidad) { this.cedulaIdentidad = cedulaIdentidad; }
    
    public String getCorreoInstitucional() { return correoInstitucional; }
    public void setCorreoInstitucional(String correoInstitucional) { this.correoInstitucional = correoInstitucional; }
    
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
    public LocalDateTime getCreationDate() { return creationDate; }
    public void setCreationDate(LocalDateTime creationDate) { this.creationDate = creationDate; }
    
    public LocalDateTime getUpdateDate() { return updateDate; }
    public void setUpdateDate(LocalDateTime updateDate) { this.updateDate = updateDate; }

    @PreUpdate
    public void preUpdate(){
        this.updateDate = LocalDateTime.now();
    }
    public String getNombreCompleto(){ return nombre + " "+apellido;}
}