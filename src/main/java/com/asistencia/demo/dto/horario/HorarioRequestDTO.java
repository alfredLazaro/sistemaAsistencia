package com.asistencia.demo.dto.horario;

import jakarta.validation.constraints.*;
import com.asistencia.demo.model.DiaSemana;
import com.fasterxml.jackson.annotation.JsonFormat; // ¡IMPORTANTE! Este falta

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalTime;

public class HorarioRequestDTO {
    
    @NotNull(message = "El día de la semana es obligatorio")
    private DiaSemana diaSemana;
    
    @NotNull(message = "La hora de entrada es obligatoria")
    @Schema(example = "08:00")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime horaEntrada;
    
    @NotNull(message = "La hora de salida es obligatoria")
    @Schema(example = "17:00")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime horaSalida;
    
    @Min(value = 0, message = "La tolerancia no puede ser negativa")
    @Max(value = 60, message = "La tolerancia no puede exceder 60 minutos")
    @Schema(example = "15")
    private Integer toleranciaMinutos;
    
    @NotNull(message = "El ID del empleado es obligatorio")
    @Positive(message = "El ID del empleado debe ser positivo")
    @Schema(example = "2")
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