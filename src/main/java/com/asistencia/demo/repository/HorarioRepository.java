package com.asistencia.demo.repository;

import com.asistencia.demo.model.Horario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface HorarioRepository extends JpaRepository<Horario, Integer> {
    /* List<Horario> findByEmpleado(Empleado empleado);
    List<Horario> findByEmpleadoAndDiaSemana(Empleado empleado, DiaSemana diaSemana);
    Optional<Horario> findByEmpleadoAndDiaSemanaAndHoraEntrada(Empleado empleado, DiaSemana diaSemana, LocalTime horaEntrada); */
}