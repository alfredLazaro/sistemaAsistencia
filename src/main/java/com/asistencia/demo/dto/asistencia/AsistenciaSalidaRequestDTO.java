package com.asistencia.demo.dto.asistencia;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.LocalDate;
import java.time.LocalTime;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(
    description = "DTO específico para el registro exclusivo de salida de asistencia de empleados"
)
public class AsistenciaSalidaRequestDTO {
    
    @NotNull(message = "El ID del empleado es obligatorio")
    @Schema(
        description = "ID único del empleado que registra la salida",
        example = "123",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Integer idEmpleado;
    
    @NotNull(message = "La fecha de asistencia es obligatoria")
    @PastOrPresent(message = "La fecha de asistencia no puede ser futura")
     @Schema(
        description = "Fecha en la que se registra la salida. Debe coincidir con la fecha de entrada registrada",
        example = "2024-01-15",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private LocalDate fechaAsistencia;
    
    @NotNull(message = "La hora de salida es obligatoria")
    @Schema(
        description = "Hora de salida del empleado. Debe ser posterior a la hora de entrada registrada",
        example = "17:45:00",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private LocalTime horaSalida;
    
    @NotNull(message = "El ID de la ubicación es obligatorio")
    @Schema(
        description = "ID de la ubicación física donde se registra la salida. Debe coincidir con la ubicación de entrada",
        example = "1",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Integer idUbicacion;
    
    // Getters y Setters
    public Integer getIdEmpleado() { return idEmpleado; }
    public void setIdEmpleado(Integer idEmpleado) { this.idEmpleado = idEmpleado; }
    
    public LocalDate getFechaAsistencia() { return fechaAsistencia; }
    public void setFechaAsistencia(LocalDate fechaAsistencia) { this.fechaAsistencia = fechaAsistencia; }
    
    public LocalTime getHoraSalida() { return horaSalida; }
    public void setHoraSalida(LocalTime horaSalida) { this.horaSalida = horaSalida; }
    
    public Integer getIdUbicacion() { return idUbicacion; }
    public void setIdUbicacion(Integer idUbicacion) { this.idUbicacion = idUbicacion; }
}
