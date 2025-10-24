package com.asistencia.demo.dto.horario;

import jakarta.validation.constraints.*;
import com.asistencia.demo.model.DiaSemana;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalTime;
public class HorarioResponseDTO {
    @NotNull(message = "El ID del horario no puede ser nulo")
    private Integer idHorario;

    @NotNull(message = "El día de la semana es obligatorio")
    private DiaSemana diaSemana;

    @NotNull(message = "La hora de entrada es obligatoria")
    @Schema(example = "08:00")
    private LocalTime horaEntrada;
    
    @NotNull(message = "La hora de salida es obligatoria")
    @Schema(example = "14:00")
    private LocalTime horaSalida;
    
    @NotNull(message = "La tolerancia en minutos es obligatoria")
    @Min(value = 0, message = "La tolerancia no puede ser negativa")
    @Max(value = 120, message = "La tolerancia no puede exceder 120 minutos")
    @Schema(example = "15")
    private Integer toleranciaMinutos;
    
    @NotBlank(message = "El nombre del empleado no puede estar vacío")
    @Size(max = 100, message = "El nombre del empleado no puede exceder 100 caracteres")
    @Schema(example = "Rodrigo Hernandez")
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