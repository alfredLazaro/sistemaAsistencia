package com.asistencia.demo.dto.asistencia;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.LocalDate;
import java.time.LocalTime;
import io.swagger.v3.oas.annotations.media.Schema;

public class AsistenciaEntradaRequestDTO {
    
    @NotNull(message = "El ID del empleado es obligatorio")
    @Schema(
        description = "ID único del empleado",
        example = "1",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Integer idEmpleado;
    
    @NotNull(message = "La fecha de asistencia es obligatoria")
    @PastOrPresent(message = "La fecha de asistencia no puede ser futura")
    @Schema(
        description = "Fecha de la asistencia (no puede ser una fecha futura)",
        example = "2024-01-15",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private LocalDate fechaAsistencia;
    
    @NotNull(message = "La hora de entrada es obligatoria")
    @Schema(
        description = "Hora de entrada del empleado",
        example = "08:30:00",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private LocalTime horaEntrada;
    
    @NotNull(message = "El ID de la ubicación es obligatorio")
    @Schema(
        description = "ID de la ubicación donde se registra la asistencia",
        example = "1",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Integer idUbicacion;

    @NotNull(message = "La latitud es obligatoria")
    @Schema(
        description = "Coordenada de latitud para geolocalización",
        example = "-12.046374",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Double latitudUsuario;  // Para validación de ubicación
    @NotNull(message = "La longitud es obligatoria")
    @Schema(
        description = "Coordenada de longitud para geolocalización",
        example = "-77.042793",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Double longitudUsuario; // Para validación de ubicación
    // Getters y Setters
    public Integer getIdEmpleado() { return idEmpleado; }
    public void setIdEmpleado(Integer idEmpleado) { this.idEmpleado = idEmpleado; }
    
    public LocalDate getFechaAsistencia() { return fechaAsistencia; }
    public void setFechaAsistencia(LocalDate fechaAsistencia) { this.fechaAsistencia = fechaAsistencia; }
    
    public LocalTime getHoraEntrada() { return horaEntrada; }
    public void setHoraEntrada(LocalTime horaEntrada) { this.horaEntrada = horaEntrada; }
    
    public Integer getIdUbicacion() { return idUbicacion; }
    public void setIdUbicacion(Integer idUbicacion) { this.idUbicacion = idUbicacion; }
    public Double getLatitudUsuario() { return latitudUsuario;}
    public void setLatitudUsuario(Double latitud){ latitudUsuario=latitud;}
    public Double getLongitudUsuario(){ return longitudUsuario;}
    public void setLongitudUsuario(Double longitud){  longitudUsuario=longitud;}

}