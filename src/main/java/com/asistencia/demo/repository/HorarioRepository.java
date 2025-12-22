package com.asistencia.demo.repository;

import com.asistencia.demo.model.Horario;
import com.asistencia.demo.model.Empleado;
import com.asistencia.demo.model.DiaSemana;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.List;
@Repository
public interface HorarioRepository extends JpaRepository<Horario, Integer> {
    List<Horario> findByEmpleado(Empleado empleado);
    List<Horario> findByEmpleadoAndDiaSemana(Empleado empleado, DiaSemana diaSemana);
    List<Horario> findByEmpleadoAndDiaSemanaIn(Empleado empleado, List<DiaSemana> dias);
    // Método para buscar horarios existentes que se solapen con el nuevo.
    // Usando una consulta JPQL o @Query.
    /* @Query("SELECT h FROM Horario h " +
           "WHERE h.diaSemana = :diaSemana " + // O h.fecha = :fecha
           "AND h.horaInicio < :horaFinNueva " + // El existente empieza antes de que el nuevo termine
           "AND h.horaFin > :horaInicioNueva") // El existente termina después de que el nuevo empiece
    List<Horario> findConflictingSchedules(
            DiaSemana diaSemana, // O LocalDate fecha
            LocalTime horaInicioNueva,
            LocalTime horaFinNueva);
            
    // Opcionalmente, para la edición (excluir el propio horario que se está editando)
    @Query("SELECT h FROM Horario h " +
           "WHERE h.diaSemana = :diaSemana " + 
           "AND h.horaInicio < :horaFinNueva " + 
           "AND h.horaFin > :horaInicioNueva " +
           "AND h.id <> :horarioIdAExcluir")
    List<Horario> findConflictingSchedulesExcludingSelf(
            DiaSemana diaSemana, 
            LocalTime horaInicioNueva,
            LocalTime horaFinNueva,
            Integer horarioIdAExcluir); */
    @Query("SELECT h FROM Horario h WHERE h.empleado = :empleado AND h.diaSemana = :diaSemana")
    List<Horario> findHorariosActivosDelDia(@Param("empleado") Empleado empleado, 
                                           @Param("diaSemana") DiaSemana diaSemana);
}