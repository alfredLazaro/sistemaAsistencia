package com.asistencia.demo.dto.asistencia;

import java.time.LocalDate;
import java.time.LocalTime;

public class AsistenciaRegistroResponseDTO {
    private Integer idAsistencia;
    private LocalDate fechaAsistencia;
    private LocalTime horaEntradaMarcada;
    private LocalTime horaSalidaMarcada;
    private String tipoMarcado;
    private String estado;
    private String mensaje;
    private Boolean registroExitoso;

    // Constructores
    public AsistenciaRegistroResponseDTO() {}

    public AsistenciaRegistroResponseDTO(Integer idAsistencia, LocalDate fechaAsistencia, 
                                       LocalTime horaEntradaMarcada, LocalTime horaSalidaMarcada,
                                       String tipoMarcado, String estado, String mensaje, 
                                       Boolean registroExitoso) {
        this.idAsistencia = idAsistencia;
        this.fechaAsistencia = fechaAsistencia;
        this.horaEntradaMarcada = horaEntradaMarcada;
        this.horaSalidaMarcada = horaSalidaMarcada;
        this.tipoMarcado = tipoMarcado;
        this.estado = estado;
        this.mensaje = mensaje;
        this.registroExitoso = registroExitoso;
    }

    // Factory methods
    public static AsistenciaRegistroResponseDTO exito(Integer idAsistencia, LocalDate fechaAsistencia,
                                                     LocalTime horaEntradaMarcada, LocalTime horaSalidaMarcada,
                                                     String tipoMarcado, String estado) {
        return new AsistenciaRegistroResponseDTO(
            idAsistencia, fechaAsistencia, horaEntradaMarcada, horaSalidaMarcada,
            tipoMarcado, estado, "Registro de asistencia exitoso", true
        );
    }

    public static AsistenciaRegistroResponseDTO error(String mensaje) {
        AsistenciaRegistroResponseDTO response = new AsistenciaRegistroResponseDTO();
        response.setMensaje(mensaje);
        response.setRegistroExitoso(false);
        return response;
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

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    public Boolean getRegistroExitoso() { return registroExitoso; }
    public void setRegistroExitoso(Boolean registroExitoso) { this.registroExitoso = registroExitoso; }
}