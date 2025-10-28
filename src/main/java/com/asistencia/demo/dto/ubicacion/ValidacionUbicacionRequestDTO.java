package com.asistencia.demo.dto.ubicacion;

import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;
@Schema(
    description = "DTO para validar si un usuario se encuentra dentro del radio permitido de una ubicación"
)
public class ValidacionUbicacionRequestDTO {
    
    @NotNull(message = "La latitud es obligatoria")
    @Schema(
        description = "Latitud actual del usuario obtenida desde el dispositivo móvil",
        example = "-12.046374",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Double latitudUsuario;
    
    @NotNull(message = "La longitud es obligatoria")
    @Schema(
        description = "Longitud actual del usuario obtenida desde el dispositivo móvil",
        example = "-77.042793",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Double longitudUsuario;
    
    @NotNull(message = "El ID de la ubicación es obligatorio")
    @Schema(
        description = "ID de la ubicación contra la cual se validarán las coordenadas del usuario",
        example = "1",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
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
