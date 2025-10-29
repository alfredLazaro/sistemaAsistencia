package com.asistencia.demo.service;

import com.asistencia.demo.dto.asistencia.*;
import com.asistencia.demo.model.Asistencia;
import com.asistencia.demo.model.Empleado;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface AsistenciaService {
    // Operaciones CRUD básicas
    List<AsistenciaResponseDTO> findAll();
    Optional<AsistenciaResponseDTO> findById(Integer id);
    AsistenciaResponseDTO save(Asistencia asistencia);
    void deleteById(Integer id);
    
    // Operaciones específicas de negocio
    AsistenciaRegistroResponseDTO registrarEntrada(AsistenciaEntradaRequestDTO entradaRequestDTO);
    AsistenciaRegistroResponseDTO registrarSalida(AsistenciaSalidaRequestDTO salidaRequestDTO);
    //AsistenciaRegistroResponseDTO registrarAsistenciaCompleta(AsistenciaCompletaRequestDTO requestDTO);
    
    // Consultas
    List<AsistenciaResponseDTO> findByEmpleado(Integer idEmpleado);
    List<AsistenciaResponseDTO> findByEmpleadoAndFecha(Integer idEmpleado, LocalDate fecha);
    List<AsistenciaResponseDTO> findByFecha(LocalDate fecha);
    List<AsistenciaResponseDTO> findByRangoFechas(LocalDate startDate, LocalDate endDate);
    List<AsistenciaResumenDTO> findByEmpleadoAndRangoFechas(Integer idEmpleado, LocalDate startDate, LocalDate endDate);
    
    // Operaciones de actualización
    AsistenciaResponseDTO actualizarEstado(Integer idAsistencia, String estado, String observaciones);
    AsistenciaResponseDTO agregarObservacion(Integer idAsistencia, String observacion);
    AsistenciaResponseDTO asignarSupervisor(Integer idAsistencia, Integer idAdministrador);
    
    // Validaciones y verificaciones
    boolean existeAsistenciaDelDia(Integer idEmpleado, LocalDate fecha);
    Optional<AsistenciaResponseDTO> obtenerAsistenciaDelDia(Integer idEmpleado, LocalDate fecha);
    
    // Reportes y estadísticas
    Long contarAsistenciasPorEmpleadoYRango(Integer idEmpleado, LocalDate startDate, LocalDate endDate);
    List<AsistenciaResumenDTO> encontrarTardanzas(LocalDate fecha, LocalTime horaLimite);
    
    // Métodos adicionales para compatibilidad (opcionales)
    List<Asistencia> findAllEntities();
    Optional<Asistencia> findEntityById(Integer id);
}