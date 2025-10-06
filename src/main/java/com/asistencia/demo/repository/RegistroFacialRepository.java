package com.asistencia.demo.repository;

import com.asistencia.demo.model.RegistroFacial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RegistroFacialRepository extends JpaRepository<RegistroFacial, Integer> {
/*     Optional<RegistroFacial> findByEmpleadoAndActivoTrue(Empleado empleado);
    List<RegistroFacial> findByActivoTrue(); */
}