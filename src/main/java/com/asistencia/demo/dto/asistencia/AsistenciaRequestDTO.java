package com.asistencia.demo.dto.asistencia;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;

import io.swagger.v3.oas.annotations.media.Schema;
@Schema(
    description = "DTO para el registro de entrada y salida de asistencia de empleados"
)
public class AsistenciaRequestDTO {
    
    @NotNull(message = "El ID del empleado es obligatorio")
    @Schema(
        description = "ID único del empleado que registra la asistencia",
        example = "123",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Integer idEmpleado;
    
    @NotNull(message = "La fecha de asistencia es obligatoria")
    @PastOrPresent(message = "La fecha de asistencia no puede ser futura")
    @Schema(
        description = "Fecha en la que se registra la asistencia. No puede ser una fecha futura",
        example = "2024-01-15",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private LocalDate fechaAsistencia;
    
    @NotNull(message = "La hora de entrada es obligatoria para registro de entrada")
    @Schema(
        description = "Hora de entrada del empleado. Obligatoria para registro de entrada",
        example = "08:30:00",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private LocalTime horaEntrada;
    
    @Schema(
        description = "Hora de salida del empleado. Obligatoria para registro de salida",
        example = "17:45:00",
        requiredMode = Schema.RequiredMode.NOT_REQUIRED
    )
    private LocalTime horaSalida;
    
    @NotNull(message = "El ID de la ubicación es obligatorio")
    @Schema(
        description = "ID de la ubicación física donde se registra la asistencia",
        example = "1",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Integer idUbicacion;
    
    @Size(max = 255, message = "Las observaciones no pueden exceder los 255 caracteres")
    @Schema(
        description = "Observaciones opcionales sobre el registro de asistencia",
        example = "Empleado llegó 15 minutos tarde por tráfico",
        maxLength = 255,
        requiredMode = Schema.RequiredMode.NOT_REQUIRED
    )
    private String observaciones;

    // Constructores
    public AsistenciaRequestDTO() {}

    public AsistenciaRequestDTO(Integer idEmpleado, LocalDate fechaAsistencia, LocalTime horaEntrada, 
                               LocalTime horaSalida, Integer idUbicacion) {
        this.idEmpleado = idEmpleado;
        this.fechaAsistencia = fechaAsistencia;
        this.horaEntrada = horaEntrada;
        this.horaSalida = horaSalida;
        this.idUbicacion = idUbicacion;
    }
    // Getters y Setters
    public Integer getIdEmpleado() { 
        return idEmpleado; 
    }
    public void setIdEmpleado(Integer idEmpleado) { 
        this.idEmpleado = idEmpleado; 
    }
    public LocalDate getFechaAsistencia() { 
        return fechaAsistencia; 
    }
    public void setFechaAsistencia(LocalDate fechaAsistencia) { 
        this.fechaAsistencia = fechaAsistencia; 
    }
    public LocalTime getHoraEntrada() { 
        return horaEntrada; 
    }
    public void setHoraEntrada(LocalTime horaEntrada) { 
        this.horaEntrada = horaEntrada; 
    }
    public LocalTime getHoraSalida() { 
        return horaSalida; 
    }
    public void setHoraSalida(LocalTime horaSalida) { 
        this.horaSalida = horaSalida; 
    }
    public Integer getIdUbicacion() { 
        return idUbicacion; 
    }
    public void setIdUbicacion(Integer idUbicacion) { 
        this.idUbicacion = idUbicacion; 
    }
    public String getObservaciones() { 
        return observaciones; 
    }
    public void setObservaciones(String observaciones) { 
        this.observaciones = observaciones; 
    }
}