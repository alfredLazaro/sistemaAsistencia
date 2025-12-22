package com.asistencia.demo.service;

import com.asistencia.demo.dto.asistencia.*;
import com.asistencia.demo.model.Asistencia;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
public interface AsistenciaService {
    // ========== OPERACIONES CRUD BÁSICAS ==========
    List<AsistenciaResponseDTO> findAll();
    Optional<AsistenciaResponseDTO> findById(Integer id);
    AsistenciaResponseDTO save(Asistencia asistencia);
    void deleteById(Integer id);
    
    // ========== MARCADO AUTOMÁTICO (NUEVO) ==========
    /**
     * Marca asistencia de forma automática (entrada o salida según contexto)
     * - Detecta automáticamente si es entrada o salida
     * - Valida ubicación geográfica
     * - Valida horario del empleado
     * - Calcula estado (PUNTUAL, TARDANZA, etc.)
     */
    AsistenciaRegistroResponseDTO marcarAsistencia(AsistenciaMarcadoRequestDTO requestDTO);
    
    // ========== MARCADO MANUAL (MANTENER PARA CASOS ESPECIALES) ==========
    /**
     * Registro manual de entrada (para administradores o correcciones)
     */
    AsistenciaRegistroResponseDTO registrarEntradaManual(AsistenciaEntradaRequestDTO entradaRequestDTO);
    
    /**
     * Registro manual de salida (para administradores o correcciones)
     */
    AsistenciaRegistroResponseDTO registrarSalidaManual(AsistenciaSalidaRequestDTO salidaRequestDTO);
    
    // ========== CONSULTAS ==========
    List<AsistenciaResponseDTO> findByEmpleado(Integer idEmpleado);
    List<AsistenciaResponseDTO> findByEmpleadoAndFecha(Integer idEmpleado, LocalDate fecha);
    List<AsistenciaResponseDTO> findByFecha(LocalDate fecha);
    List<AsistenciaResponseDTO> findByRangoFechas(LocalDate startDate, LocalDate endDate);
    List<AsistenciaResumenDTO> findByEmpleadoAndRangoFechas(Integer idEmpleado, LocalDate startDate, LocalDate endDate);
    
    // ========== OPERACIONES DE ACTUALIZACIÓN ==========
    AsistenciaResponseDTO actualizarEstado(Integer idAsistencia, String estado, String observaciones);
    AsistenciaResponseDTO agregarObservacion(Integer idAsistencia, String observacion);
    AsistenciaResponseDTO asignarSupervisor(Integer idAsistencia, Integer idAdministrador);
    
    // ========== VALIDACIONES Y VERIFICACIONES ==========
    boolean existeAsistenciaDelDia(Integer idEmpleado, LocalDate fecha);
    Optional<AsistenciaResponseDTO> obtenerAsistenciaDelDia(Integer idEmpleado, LocalDate fecha);
    boolean yaMarcoEntradaHoy(Integer idEmpleado, LocalDate fecha);
    boolean yaMarcoSalidaHoy(Integer idEmpleado, LocalDate fecha);
    
    // ========== REPORTES Y ESTADÍSTICAS ==========
    Long contarAsistenciasPorEmpleadoYRango(Integer idEmpleado, LocalDate startDate, LocalDate endDate);
    List<AsistenciaResumenDTO> encontrarTardanzas(LocalDate fecha, LocalTime horaLimite);
    List<AsistenciaResumenDTO> encontrarAsistenciasIncompletas(LocalDate startDate, LocalDate endDate);
    
    // ========== MÉTODOS AUXILIARES ==========
    Asistencia findEntityById(Integer id);

    // En la interfaz AsistenciaService
    void crearAsistenciasAusentesDelDia(LocalDate fecha);
    void procesarAsistenciasAusentesDelDiaAnterior();
}