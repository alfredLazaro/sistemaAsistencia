package com.asistencia.demo.dto.asistencia;

import java.time.LocalDate;
import java.time.LocalTime;

public class AsistenciaCompletaRequestDTO {
    private Integer idEmpleado;
    private LocalDate fecha;
    private LocalTime horaEntrada;
    private LocalTime horaSalida;
    private Integer idUbicacion;
    private Double latitudUsuario;
    private Double longitudUsuario;
}