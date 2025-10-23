package com.asistencia.demo.dto.empleado;

import java.time.LocalDateTime;

public class EmpleadoResponseDTO {
    private Integer idUsuario;
    private String nombre;
    private String apellido;
    private String cedulaIdentidad;
    private String correoInstitucional;
    private String telefono;
    private String cargo;
    private Boolean activo;
    private LocalDateTime creationDate;
    
    // Constructores
    public EmpleadoResponseDTO() {}
    
    public EmpleadoResponseDTO(Integer idUsuario, String nombre, String apellido, 
                              String cedulaIdentidad, String correoInstitucional, 
                              String telefono, String cargo, Boolean activo, 
                              LocalDateTime creationDate) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.apellido = apellido;
        this.cedulaIdentidad = cedulaIdentidad;
        this.correoInstitucional = correoInstitucional;
        this.telefono = telefono;
        this.cargo = cargo;
        this.activo = activo;
        this.creationDate = creationDate;
    }
    
    // Getters y Setters
    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }
    
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    
    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }
    
    public String getCedulaIdentidad() { return cedulaIdentidad; }
    public void setCedulaIdentidad(String cedulaIdentidad) { this.cedulaIdentidad = cedulaIdentidad; }
    
    public String getCorreoInstitucional() { return correoInstitucional; }
    public void setCorreoInstitucional(String correoInstitucional) { this.correoInstitucional = correoInstitucional; }
    
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    
    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }
    
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
    
    public LocalDateTime getCreationDate() { return creationDate; }
    public void setCreationDate(LocalDateTime creationDate) { this.creationDate = creationDate; }
}