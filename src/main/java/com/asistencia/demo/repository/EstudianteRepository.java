package com.asistencia.demo.repository;

import com.asistencia.demo.model.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EstudianteRepository extends JpaRepository<Estudiante, Integer> {
    
    // Buscar por cédula de identidad
    Optional<Estudiante> findByCedulaIdentidad(String cedulaIdentidad);
    
    // Buscar por correo institucional
    Optional<Estudiante> findByCorreoInstitucional(String correoInstitucional);
    
    // Verificar si existe por cédula
    boolean existsByCedulaIdentidad(String cedulaIdentidad);
    
    // Verificar si existe por correo
    boolean existsByCorreoInstitucional(String correoInstitucional);
    
    // Buscar estudiantes por número de celular (puede haber múltiples)
    List<Estudiante> findByNroCelular(String nroCelular);
    
    // Búsqueda personalizada con LIKE
    @Query("SELECT e FROM Estudiante e WHERE e.cedulaIdentidad LIKE %:termino% OR e.correoInstitucional LIKE %:termino%")
    List<Estudiante> buscarPorTermino(@Param("termino") String termino);
}