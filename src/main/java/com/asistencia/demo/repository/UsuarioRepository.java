package com.asistencia.demo.repository;

import com.asistencia.demo.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    
    // Verificar si existe un usuario con la misma cédula
    @Query("SELECT COUNT(u) > 0 FROM Usuario u WHERE u.cedulaIdentidad = :cedula")
    boolean existsByCedulaIdentidad(@Param("cedula") String cedulaIdentidad);
    
    // Verificar si existe un usuario con el mismo correo
    @Query("SELECT COUNT(u) > 0 FROM Usuario u WHERE u.correoInstitucional = :correo")
    boolean existsByCorreoInstitucional(@Param("correo") String correoInstitucional);
}