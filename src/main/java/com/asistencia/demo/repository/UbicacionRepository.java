package com.asistencia.demo.repository;

import com.asistencia.demo.model.Ubicacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UbicacionRepository extends JpaRepository<Ubicacion, Integer> {
    
    // Buscar por nombre (exacto)
    Optional<Ubicacion> findByNombre(String nombre);
    
    // Buscar por nombre (contiene)
    List<Ubicacion> findByNombreContainingIgnoreCase(String nombre);
    
    // Buscar por dirección (contiene)
    List<Ubicacion> findByDireccionContainingIgnoreCase(String direccion);
    
    // Buscar ubicaciones dentro de un radio (para geolocalización)
    @Query("SELECT u FROM Ubicacion u WHERE " +
           "(6371 * acos(cos(radians(:latitud)) * cos(radians(u.latitud)) * " +
           "cos(radians(u.longitud) - radians(:longitud)) + " +
           "sin(radians(:latitud)) * sin(radians(u.latitud)))) <= :radioKm")
    List<Ubicacion> findUbicacionesCercanas(@Param("latitud") Double latitud, 
                                           @Param("longitud") Double longitud, 
                                           @Param("radioKm") Double radioKm);
    
    // Verificar si existe una ubicación con el mismo nombre (excluyendo un id)
    @Query("SELECT COUNT(u) > 0 FROM Ubicacion u WHERE u.nombre = :nombre AND u.idUbicacion != :id")
    boolean existsByNombreAndIdNot(@Param("nombre") String nombre, @Param("id") Integer id);
    
    // Buscar ubicaciones activas (que tienen radio permitido > 0)
    List<Ubicacion> findByRadioPermitidoMetrosGreaterThan(Integer radioMinimo);
}