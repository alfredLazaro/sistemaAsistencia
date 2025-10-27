package com.asistencia.demo.dto.asistencia;

import java.time.LocalDate;
import java.time.LocalTime;

public class AsistenciaResumenDTO {
    private Integer idAsistencia;
    private LocalDate fechaAsistencia;
    private LocalTime horaEntradaMarcada;
    private LocalTime horaSalidaMarcada;
    private String tipoMarcado;
    private String estado;
    private String nombreEmpleado;
    private String ubicacionNombre;

    // Constructores
    public AsistenciaResumenDTO() {}

    public AsistenciaResumenDTO(Integer idAsistencia, LocalDate fechaAsistencia, 
                               LocalTime horaEntradaMarcada, LocalTime horaSalidaMarcada,
                               String tipoMarcado, String estado, String nombreEmpleado, 
                               String ubicacionNombre) {
        this.idAsistencia = idAsistencia;
        this.fechaAsistencia = fechaAsistencia;
        this.horaEntradaMarcada = horaEntradaMarcada;
        this.horaSalidaMarcada = horaSalidaMarcada;
        this.tipoMarcado = tipoMarcado;
        this.estado = estado;
        this.nombreEmpleado = nombreEmpleado;
        this.ubicacionNombre = ubicacionNombre;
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

    public String getNombreEmpleado() { return nombreEmpleado; }
    public void setNombreEmpleado(String nombreEmpleado) { this.nombreEmpleado = nombreEmpleado; }

    public String getUbicacionNombre() { return ubicacionNombre; }
    public void setUbicacionNombre(String ubicacionNombre) { this.ubicacionNombre = ubicacionNombre; }
}