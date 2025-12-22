package com.asistencia.demo.dto.asistencia;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

public class AsistenciaResponseDTO {
    private Integer idAsistencia;
    private LocalDate fechaAsistencia;
    private LocalTime horaEntradaMarcada;
    private LocalTime horaSalidaMarcada;
    private String tipoMarcado;
    private String estado;
    private String observaciones;
    private LocalDateTime creationDate;
    private Integer idEmpleado;
    // Constructores
    public AsistenciaResponseDTO() {}

    public AsistenciaResponseDTO(Integer idAsistencia, LocalDate fechaAsistencia, 
                                LocalTime horaEntradaMarcada, LocalTime horaSalidaMarcada, 
                                String tipoMarcado, String estado, String observaciones,
                                LocalDateTime creationDate) {
        this.idAsistencia = idAsistencia;
        this.fechaAsistencia = fechaAsistencia;
        this.horaEntradaMarcada = horaEntradaMarcada;
        this.horaSalidaMarcada = horaSalidaMarcada;
        this.tipoMarcado = tipoMarcado;
        this.estado = estado;
        this.observaciones = observaciones;
        this.creationDate = creationDate;
    }
    // Getters y Setters
    public Integer getIdAsistencia() { return idAsistencia; }
    public void setIdAsistencia(Integer idAsistencia) { this.idAsistencia = idAsistencia; }

    public LocalDate getFechaAsistencia() { return fechaAsistencia; }
    public void setFechaAsistencia(LocalDate fechaAsistencia) { this.fechaAsistencia = fechaAsistencia; }

    public LocalTime getHoraEntradaMarcada() { return horaEntradaMarcada; }
    public void setHoraEntradaMarcada(LocalTime horaEntradaMarcada) { this.horaEntradaMarcada = horaEntradaMarcada; }

    public LocalTime getHoraSalidaMarcada() { return horaSalidaMarcada; }
    public void setHoraSalidaMarcada(LocalTime horaSalidaMarcada) { this.horaSalidaMarcada = horaSalidaMarcada; }

    public String getTipoMarcado() { return tipoMarcado; }
    public void setTipoMarcado(String tipoMarcado) { this.tipoMarcado = tipoMarcado; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public LocalDateTime getCreationDate() { return creationDate; }
    public void setCreationDate(LocalDateTime creationDate) { this.creationDate = creationDate; }
    public Integer getIdEmpleado(){ return idEmpleado;}
    public void setIdEmpleado(Integer idEmpleado){this.idEmpleado=idEmpleado;}
}