package com.asistencia.demo.dto;

import jakarta.validation.constraints.*;
import com.asistencia.demo.model.DiaSemana;
import java.time.LocalDateTime;
import java.time.LocalTime;
public class HorarioResponseDTO {
    private Integer idHorario;
    private DiaSemana diaSemana;
    private LocalTime horaEntrada;
    private LocalTime horaSalida;
    private Integer toleranciaMinutos;
    private String nombreEmpleado;
    
    // Constructores, getters y setters
    public HorarioResponseDTO() {}
    
    // Getters y Setters
    public Integer getIdHorario() { return idHorario; }
    public void setIdHorario(Integer idHorario) { this.idHorario = idHorario; }
    public DiaSemana getDiaSemana() { return diaSemana; }
    public void setDiaSemana(DiaSemana diaSemana) { this.diaSemana = diaSemana; }
    public LocalTime getHoraEntrada() { return horaEntrada; }
    public void setHoraEntrada(LocalTime horaEntrada) { this.horaEntrada = horaEntrada; }
    public LocalTime getHoraSalida() { return horaSalida; }
    public void setHoraSalida(LocalTime horaSalida) { this.horaSalida = horaSalida; }
    public Integer getToleranciaMinutos() { return toleranciaMinutos; }
    public void setToleranciaMinutos(Integer toleranciaMinutos) { this.toleranciaMinutos = toleranciaMinutos; }
    public String getNombreEmpleado() { return nombreEmpleado; }
    public void setNombreEmpleado(String nombreEmpleado) { this.nombreEmpleado = nombreEmpleado; }
}