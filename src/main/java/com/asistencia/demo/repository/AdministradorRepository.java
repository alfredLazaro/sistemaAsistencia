package com.asistencia.demo.repository;

import com.asistencia.demo.model.Administrador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AdministradorRepository extends JpaRepository<Administrador,Integer>{
    //Optional<Administrador> findByNombreUsuario(String nombreUsuario);
}