package com.asistencia.demo.dto.asistencia;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;

public class AsistenciaRequestDTO {
    
    @NotNull(message = "El ID del empleado es obligatorio")
    private Integer idEmpleado;
    
    @NotNull(message = "La fecha de asistencia es obligatoria")
    @PastOrPresent(message = "La fecha de asistencia no puede ser futura")
    private LocalDate fechaAsistencia;
    
    @NotNull(message = "La hora de entrada es obligatoria para registro de entrada")
    private LocalTime horaEntrada;
    
    private LocalTime horaSalida;
    
    @NotNull(message = "El ID de la ubicación es obligatorio")
    private Integer idUbicacion;
    
    @Size(max = 255, message = "Las observaciones no pueden exceder los 255 caracteres")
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