package com.asistencia.demo.repository;

import com.asistencia.demo.model.Horario;
import com.asistencia.demo.model.Empleado;
import com.asistencia.demo.model.DiaSemana;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface HorarioRepository extends JpaRepository<Horario, Integer> {
    List<Horario> findByEmpleado(Empleado empleado);
    List<Horario> findByEmpleadoAndDiaSemana(Empleado empleado, DiaSemana diaSemana);
    List<Horario> findByEmpleadoAndDiaSemanaIn(Empleado empleado, List<DiaSemana> dias);
    @Query("SELECT h FROM Horario h WHERE h.empleado = :empleado AND h.diaSemana = :diaSemana")
    List<Horario> findHorariosActivosDelDia(@Param("empleado") Empleado empleado, 
                                           @Param("diaSemana") DiaSemana diaSemana);
}