package com.asistencia.demo.dto.ubicacion;

import jakarta.validation.constraints.NotNull;

public class ValidacionUbicacionRequestDTO {
    
    @NotNull(message = "La latitud es obligatoria")
    private Double latitudUsuario;
    
    @NotNull(message = "La longitud es obligatoria")
    private Double longitudUsuario;
    
    @NotNull(message = "El ID de la ubicación es obligatorio")
    private Integer idUbicacion;
    
    // Constructores
    public ValidacionUbicacionRequestDTO() {}
    
    public ValidacionUbicacionRequestDTO(Double latitudUsuario, Double longitudUsuario, Integer idUbicacion) {
        this.latitudUsuario = latitudUsuario;
        this.longitudUsuario = longitudUsuario;
        this.idUbicacion = idUbicacion;
    }
    
    // Getters y Setters
    public Double getLatitudUsuario() { return latitudUsuario; }
    public void setLatitudUsuario(Double latitudUsuario) { this.latitudUsuario = latitudUsuario; }
    
    public Double getLongitudUsuario() { return longitudUsuario; }
    public void setLongitudUsuario(Double longitudUsuario) { this.longitudUsuario = longitudUsuario; }
    
    public Integer getIdUbicacion() { return idUbicacion; }
    public void setIdUbicacion(Integer idUbicacion) { this.idUbicacion = idUbicacion; }
}
