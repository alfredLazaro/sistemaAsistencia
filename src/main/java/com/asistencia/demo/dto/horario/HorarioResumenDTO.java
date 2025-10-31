package com.asistencia.demo.dto.horario;


import com.asistencia.demo.model.DiaSemana;
import java.time.LocalTime;

/**
 * DTO resumen de horario para incluir en respuestas
 */
public class HorarioResumenDTO {
    
    private Integer idHorario;
    private DiaSemana diaSemana;
    private LocalTime horaEntrada;
    private LocalTime horaSalida;
    private Integer toleranciaMinutos;
    
    // ========== CONSTRUCTORES ==========
    
    public HorarioResumenDTO() {
    }
    
    public HorarioResumenDTO(Integer idHorario, DiaSemana diaSemana, 
                            LocalTime horaEntrada, LocalTime horaSalida, 
                            Integer toleranciaMinutos) {
        this.idHorario = idHorario;
        this.diaSemana = diaSemana;
        this.horaEntrada = horaEntrada;
        this.horaSalida = horaSalida;
        this.toleranciaMinutos = toleranciaMinutos;
    }
    
    // ========== GETTERS Y SETTERS ==========
    
    public Integer getIdHorario() {
        return idHorario;
    }
    
    public void setIdHorario(Integer idHorario) {
        this.idHorario = idHorario;
    }
    
    public DiaSemana getDiaSemana() {
        return diaSemana;
    }
    
    public void setDiaSemana(DiaSemana diaSemana) {
        this.diaSemana = diaSemana;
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
    
    public Integer getToleranciaMinutos() {
        return toleranciaMinutos;
    }
    
    public void setToleranciaMinutos(Integer toleranciaMinutos) {
        this.toleranciaMinutos = toleranciaMinutos;
    }
    
    @Override
    public String toString() {
        return "HorarioResumenDTO{" +
                "idHorario=" + idHorario +
                ", diaSemana=" + diaSemana +
                ", horaEntrada=" + horaEntrada +
                ", horaSalida=" + horaSalida +
                ", toleranciaMinutos=" + toleranciaMinutos +
                '}';
    }
}