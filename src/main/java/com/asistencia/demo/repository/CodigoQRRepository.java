package com.asistencia.demo.repository;

import com.asistencia.demo.model.CodigoQR;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CodigoQRRepository extends JpaRepository<CodigoQR, Integer> {
/*     Optional<CodigoQR> findByCodigoAndUtilizadoFalse(String codigo);
    List<CodigoQR> findByUtilizadoFalseAndFechaExpiracionAfter(LocalDateTime fecha);
 */
}