package com.asistencia.demo.repository;

import com.asistencia.demo.model.Empleado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmpleadoRepository extends JpaRepository<Empleado, Integer> {
    
    // Buscar empleados por cargo
    @Query("SELECT e FROM Empleado e WHERE e.cargo = :cargo")
    List<Empleado> findByCargo(@Param("cargo") String cargo);
    
    // Buscar empleados activos
    @Query("SELECT e FROM Empleado e WHERE e.activo = true")
    List<Empleado> findByActivoTrue();
    
    // Buscar empleado por cédula
    @Query("SELECT e FROM Empleado e WHERE e.cedulaIdentidad = :cedula")
    Optional<Empleado> findByCedulaIdentidad(@Param("cedula") String cedula);
    
    // Buscar empleados por nombre (búsqueda parcial)
    @Query("SELECT e FROM Empleado e WHERE LOWER(e.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))")
    List<Empleado> findByNombreContainingIgnoreCase(@Param("nombre") String nombre);
    
    // Contar empleados activos
    @Query("SELECT COUNT(e) FROM Empleado e WHERE e.activo = true")
    long countByActivoTrue();

    @Query("SELECT DISTINCT e FROM Empleado e LEFT JOIN FETCH e.horarios WHERE e.idUsuario = :id")
    Optional<Empleado> findByIdWithHorarios(@Param("id") Integer id);
    @Query("SELECT DISTINCT e FROM Empleado e " +
           "LEFT JOIN FETCH e.horarios h " +
           "LEFT JOIN FETCH e.asistencias a " +
           "ORDER BY e.nombre, e.apellido")
    List<Empleado> findAllWithHorariosAndAsistencias();
        // Método 1: Solo empleados con horarios
    @Query("SELECT DISTINCT e FROM Empleado e " +
           "LEFT JOIN FETCH e.horarios h " +
           "ORDER BY e.nombre, e.apellido")
    List<Empleado> findAllWithHorarios();
    
    // Método 2: Solo empleados con asistencias
    @Query("SELECT DISTINCT e FROM Empleado e " +
           "LEFT JOIN FETCH e.asistencias a " +
           "ORDER BY e.nombre, e.apellido")
    List<Empleado> findAllWithAsistencias();
    
    // Método 3: Empleado específico con todo
    @Query("SELECT DISTINCT e FROM Empleado e " +
           "LEFT JOIN FETCH e.horarios h " +
           "LEFT JOIN FETCH e.asistencias a " +
           "WHERE e.idUsuario = :id")
    Optional<Empleado> findByIdWithHorariosAndAsistencias(@Param("id") Integer id);
}