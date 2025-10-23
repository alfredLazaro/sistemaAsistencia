package com.asistencia.demo.dto.empleado;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public class EmpleadoUpdateDTO {

    
    @Size(max = 15, message = "El teléfono no puede exceder 15 caracteres")
    @Schema( example = "+591 71302894")
    private String telefono;
    
    @NotBlank(message = "El cargo es obligatorio")
    @Size(min = 2, max = 100, message = "El cargo debe tener entre 2 y 100 caracteres")
    @Schema(example ="Software developer")
    private String cargo;
    
    @NotNull(message = "El estado activo es obligatorio")
    private Boolean activo;
    
    // Constructores
    public EmpleadoUpdateDTO() {}
    
    // Getters y Setters

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    
    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }
    
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
}