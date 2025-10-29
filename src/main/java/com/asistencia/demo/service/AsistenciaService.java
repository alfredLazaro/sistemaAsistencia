package com.asistencia.demo.service;

import com.asistencia.demo.dto.asistencia.AsistenciaEntradaRequestDTO;
import com.asistencia.demo.model.Asistencia;
import com.asistencia.demo.model.Empleado;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface AsistenciaService {
    
    // Operaciones CRUD básicas
    List<Asistencia> findAll();
    Optional<Asistencia> findById(Integer id);
    Asistencia save(Asistencia asistencia);
    void deleteById(Integer id);
    
    // Operaciones específicas de negocio
    Asistencia registrarEntrada(AsistenciaEntradaRequestDTO entradaRequestDTO);
    Asistencia registrarSalida(Empleado empleado, LocalDate fecha, LocalTime horaSalida, Integer idUbicacion);
    Asistencia registrarAsistenciaCompleta(Empleado empleado, LocalDate fecha, LocalTime horaEntrada, 
                                          LocalTime horaSalida, Integer idUbicacion);
    
    // Consultas
    List<Asistencia> findByEmpleado(Empleado empleado);
    List<Asistencia> findByEmpleadoAndFecha(Empleado empleado, LocalDate fecha);
    List<Asistencia> findByFecha(LocalDate fecha);
    List<Asistencia> findByRangoFechas(LocalDate startDate, LocalDate endDate);
    List<Asistencia> findByEmpleadoAndRangoFechas(Empleado empleado, LocalDate startDate, LocalDate endDate);
    
    // Operaciones de actualización
    Asistencia actualizarEstado(Integer idAsistencia, String estado, String observaciones);
    Asistencia agregarObservacion(Integer idAsistencia, String observacion);
    Asistencia asignarSupervisor(Integer idAsistencia, Integer idAdministrador);
    
    // Validaciones y verificaciones
    boolean existeAsistenciaDelDia(Empleado empleado, LocalDate fecha);
    Optional<Asistencia> obtenerAsistenciaDelDia(Empleado empleado, LocalDate fecha);
    
    // Reportes y estadísticas
    Long contarAsistenciasPorEmpleadoYRango(Empleado empleado, LocalDate startDate, LocalDate endDate);
    List<Asistencia> encontrarTardanzas(LocalDate fecha, LocalTime horaLimite);
}