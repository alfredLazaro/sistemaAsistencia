package com.asistencia.demo.dto;

import jakarta.validation.constraints.*;
import com.asistencia.demo.model.DiaSemana;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class HorarioRequestDTO {
    private DiaSemana diaSemana;
    private LocalTime horaEntrada;
    private LocalTime horaSalida;
    private Integer toleranciaMinutos;
    private Integer idEmpleado;
    
    // Constructores, getters y setters
    public HorarioRequestDTO() {}
    
    // Getters y Setters uno por uno
    public DiaSemana getDiaSemana() { return diaSemana; }
    public void setDiaSemana(DiaSemana diaSemana) { this.diaSemana = diaSemana; }
    public LocalTime getHoraEntrada() { return horaEntrada; }
    public void setHoraEntrada(LocalTime horaEntrada) { this.horaEntrada = horaEntrada; }
    public LocalTime getHoraSalida() { return horaSalida; }
    public void setHoraSalida(LocalTime horaSalida) { this.horaSalida = horaSalida; }
    public Integer getToleranciaMinutos() { return toleranciaMinutos; }
    public void setToleranciaMinutos(Integer toleranciaMinutos) { this.toleranciaMinutos = toleranciaMinutos; }
    public Integer getIdEmpleado() { return idEmpleado; }
    public void setIdEmpleado(Integer idEmpleado) { this.idEmpleado = idEmpleado; }
}