package com.asistencia.demo.dto.empleado;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * DTO para actualizar la ubicación de un empleado
 */
public class EmpleadoUbicacionUpdateDTO {
    
    @NotNull(message = "El ID de la ubicación es obligatorio")
    @Positive(message = "El ID de la ubicación debe ser positivo")
    private Integer idUbicacion;
    
    // ========== CONSTRUCTORES ==========
    
    public EmpleadoUbicacionUpdateDTO() {
    }
    
    public EmpleadoUbicacionUpdateDTO(Integer idUbicacion) {
        this.idUbicacion = idUbicacion;
    }
    
    // ========== GETTERS Y SETTERS ==========
    
    public Integer getIdUbicacion() {
        return idUbicacion;
    }
    
    public void setIdUbicacion(Integer idUbicacion) {
        this.idUbicacion = idUbicacion;
    }
}