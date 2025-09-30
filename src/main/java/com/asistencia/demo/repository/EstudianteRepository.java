package com.asistencia.demo.repository;

import com.asistencia.demo.model.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EstudianteRepository extends JpaRepository<Estudiante, Integer> {
    // Spring Data JPA provee automáticamente:
    // save(), findAll(), findById(), deleteById(), count(), etc.
}