package com.asistencia.demo.repository;

import com.asistencia.demo.model.Asistencia;
import com.asistencia.demo.model.Empleado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AsistenciaRepository extends JpaRepository<Asistencia, Integer> {
    
    // Buscar asistencias por empleado
    List<Asistencia> findByEmpleado(Empleado empleado);
    
    // Buscar asistencias por empleado y fecha
    List<Asistencia> findByEmpleadoAndFechaAsistencia(Empleado empleado, LocalDate fechaAsistencia);
    
    // Buscar asistencias por fecha
    List<Asistencia> findByFechaAsistencia(LocalDate fechaAsistencia);
    
    // Buscar asistencias por rango de fechas
    List<Asistencia> findByFechaAsistenciaBetween(LocalDate startDate, LocalDate endDate);
    
    // Buscar asistencias por empleado y rango de fechas
    List<Asistencia> findByEmpleadoAndFechaAsistenciaBetween(Empleado empleado, LocalDate startDate, LocalDate endDate);
    
    // Buscar asistencias por tipo de marcado
    List<Asistencia> findByTipoMarcado(String tipoMarcado);
    
    // Buscar asistencias por estado
    List<Asistencia> findByEstado(String estado);
    
    // Buscar asistencia específica de un empleado en una fecha (para evitar duplicados)
    Optional<Asistencia> findByEmpleadoAndFechaAsistenciaAndTipoMarcado(Empleado empleado, LocalDate fechaAsistencia, String tipoMarcado);
    
    // Contar asistencias por empleado en un rango de fechas
    Long countByEmpleadoAndFechaAsistenciaBetween(Empleado empleado, LocalDate startDate, LocalDate endDate);
    
    // Buscar asistencias con hora de entrada después de cierta hora (tardanzas)
    @Query("SELECT a FROM Asistencia a WHERE a.horaEntradaMarcada > :horaLimite AND a.fechaAsistencia = :fecha")
    List<Asistencia> findTardanzasByFecha(@Param("horaLimite") LocalTime horaLimite, @Param("fecha") LocalDate fecha);
}