package com.asistencia.demo.repository;

import com.asistencia.demo.model.Asistencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AsistenciaRepository extends JpaRepository<Asistencia, Integer> {
    /* List<Asistencia> findByEmpleadoAndFechaAsistenciaBetween(Empleado empleado, LocalDate inicio, LocalDate fin);
    List<Asistencia> findByFechaAsistencia(LocalDate fecha); */
}