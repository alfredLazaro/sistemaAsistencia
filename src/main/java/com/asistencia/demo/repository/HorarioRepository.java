package com.asistencia.demo.repository;

import com.asistencia.demo.model.Horario;
import com.asistencia.demo.model.Empleado;
import com.asistencia.demo.model.DiaSemana;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
public interface HorarioRepository extends JpaRepository<Horario, Integer> {
    List<Horario> findByEmpleado(Empleado empleado);
    Optional<Horario> findByEmpleadoAndDiaSemana(Empleado empleado, DiaSemana diaSemana);
    List<Horario> findByEmpleadoAndDiaSemanaIn(Empleado empleado, List<DiaSemana> dias);
}