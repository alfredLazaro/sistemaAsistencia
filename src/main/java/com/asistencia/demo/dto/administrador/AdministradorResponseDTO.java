package com.asistencia.demo.dto.administrador;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;

public class AdministradorResponseDTO {
    @Schema(example="1")
    private Integer idUsuario;
    private String nombre;
    private String apellido;
    private String cedulaIdentidad;
    private String correoInstitucional;
    private String telefono;
    private String nombreUsuario;
    private LocalDateTime creationDate;
    
    // Constructores
    public AdministradorResponseDTO() {}
    
    public AdministradorResponseDTO(Integer idUsuario, String nombre, String apellido, 
                                   String cedulaIdentidad, String correoInstitucional, 
                                   String telefono, String nombreUsuario, LocalDateTime creationDate) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.apellido = apellido;
        this.cedulaIdentidad = cedulaIdentidad;
        this.correoInstitucional = correoInstitucional;
        this.telefono = telefono;
        this.nombreUsuario = nombreUsuario;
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
    
    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    
    public LocalDateTime getCreationDate() { return creationDate; }
    public void setCreationDate(LocalDateTime creationDate) { this.creationDate = creationDate; }
}