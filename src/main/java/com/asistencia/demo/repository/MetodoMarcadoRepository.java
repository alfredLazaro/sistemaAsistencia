package com.asistencia.demo.repository;

import com.asistencia.demo.model.MetodoMarcado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
public interface MetodoMarcadoRepository extends JpaRepository<MetodoMarcado, Integer> {
    //Optional<MetodoMarcado> findByNombre(String nombre);
}