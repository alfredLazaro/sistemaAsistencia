package com.asistencia.demo.repository;

import com.asistencia.demo.model.Administrador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface AdministradorRepository extends JpaRepository<Administrador, Integer> {
    
    // Buscar por nombre de usuario (para login y validaciones)
    @Query("SELECT a FROM Administrador a WHERE a.nombreUsuario = :nombreUsuario")
    Optional<Administrador> findByNombreUsuario(@Param("nombreUsuario") String nombreUsuario);
    
    // Verificar si existe un nombre de usuario
    @Query("SELECT COUNT(a) > 0 FROM Administrador a WHERE a.nombreUsuario = :nombreUsuario")
    boolean existsByNombreUsuario(@Param("nombreUsuario") String nombreUsuario);
    
    // Buscar administradores activos (si implementas soft delete)
    @Query("SELECT a FROM Administrador a WHERE a.activo = true")
    List<Administrador> findByActivoTrue();
}