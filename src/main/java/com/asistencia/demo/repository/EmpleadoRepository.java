package com.asistencia.demo.repository;

import com.asistencia.demo.model.Empleado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface EmpleadoRepository extends JpaRepository<Empleado,Integer>{
    /* List<Empleado> findByActivoTrue();
    List<Empleado> findByCargo(String cargo); */
}