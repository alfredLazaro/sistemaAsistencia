package com.asistencia.demo.repository;

import com.asistencia.demo.model.Descriptor;
import com.asistencia.demo.model.Empleado;
import com.asistencia.demo.model.Imagen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DescriptorRepository extends JpaRepository<Descriptor, Integer> {
    
    /**
     * Busca descriptor por ID de imagen
     */
    Optional<Descriptor> findByImagen_IdImagen(Integer idImagen);
    
    /**
     * Busca si existe un descriptor para una imagen específica
     */
    boolean existsByImagen_IdImagen(Integer idImagen);
    
    /**
     * Obtiene todos los descriptores válidos de un empleado
     * Útil para cargar todos los descriptores de referencia
     */
    @Query("SELECT d FROM Descriptor d " +
           "JOIN d.imagen i " +
           "WHERE i.empleado.id = :idEmpleado " +
           "AND d.valido = true")
    List<Descriptor> findDescriptoresValidosByEmpleado(@Param("idEmpleado") Integer idEmpleado);
    
    /**
     * Obtiene TODOS los descriptores válidos de TODOS los empleados activos
     * Este método es crítico para Face-API: carga todos los descriptores para reconocimiento
     */
    @Query("SELECT d FROM Descriptor d " +
           "LEFT JOIN FETCH d.imagen i " +           // Usar LEFT JOIN por si hay nulls
           "LEFT JOIN FETCH i.empleado e " +         // Asegurar que el empleado se carga
           "WHERE (e.activo IS NULL OR e.activo = true) " +  // Manejar nulls
           "AND (d.valido IS NULL OR d.valido = true) " +    // Solo descriptores válidos
           "AND d.confianzaDeteccion >= 0.7 " +               // Confianza mínima
           "ORDER BY e.nombre, e.apellido")
    List<Descriptor> findAllDescriptoresValidosConEmpleado();
       @Query("SELECT d FROM Descriptor d " +
           "LEFT JOIN FETCH d.imagen i " +           // Solo imagen si la necesitas
           "WHERE d.valido = true " +                // Solo descriptores válidos
           "AND d.confianzaDeteccion >= 0.7 " +      // Confianza mínima
           "ORDER BY d.idDescriptor DESC")           // Ordenar por ID o fecha
    List<Descriptor> findAllDescriptoresValidos();
    @Query("SELECT DISTINCT d FROM Descriptor d " +
       "LEFT JOIN FETCH d.imagen i " +
       "LEFT JOIN FETCH i.empleado e " +
       "WHERE d.valido = true " +
       "AND e.activo = true " +
       "AND d.confianzaDeteccion >= 0.7 " +
       "ORDER BY e.nombre, e.apellido")
    List<Descriptor> findAllParaReconocimiento();
       @Query("SELECT d FROM Descriptor d " +
           "WHERE d.valido = true " +
           "AND d.confianzaDeteccion >= 0.7 " +
           "AND d.vectorCaracteristicas IS NOT NULL " +
           "ORDER BY d.confianzaDeteccion DESC")
    List<Descriptor> findAllDescriptoresValidos1();
    /**
     * Obtiene descriptores por nivel de confianza
     */
    @Query("SELECT d FROM Descriptor d WHERE d.confianzaDeteccion >= :confianzaMinima AND d.valido = true")
    List<Descriptor> findByConfianzaMinima(@Param("confianzaMinima") Double confianzaMinima);
    
    /**
     * Cuenta cuántos descriptores tiene un empleado
     */
    @Query("SELECT COUNT(d) FROM Descriptor d " +
           "JOIN d.imagen i " +
           "WHERE i.empleado.id = :idEmpleado " +
           "AND d.valido = true")
    Long contarDescriptoresByEmpleado(@Param("idEmpleado") Long idEmpleado);
    
    /**
     * Busca descriptores de baja calidad para revisión
     */
    @Query("SELECT d FROM Descriptor d WHERE d.confianzaDeteccion < 0.7")
    List<Descriptor> findDescriptoresBajaCalidad();
    
    /**
     * Elimina descriptores inválidos antiguos (limpieza)
     */
    @Query("DELETE FROM Descriptor d WHERE d.valido = false")
    void eliminarDescriptoresInvalidos();
    
    /**
     * Obtiene el mejor descriptor (mayor confianza) de un empleado
     */
    @Query("SELECT d FROM Descriptor d " +
           "JOIN d.imagen i " +
           "WHERE i.empleado.id = :idEmpleado " +
           "AND d.valido = true " +
           "ORDER BY d.confianzaDeteccion DESC")
    List<Descriptor> findMejorDescriptorByEmpleado(@Param("idEmpleado") Long idEmpleado);
    
    /**
     * Verifica si un empleado tiene al menos un descriptor válido
     */
    @Query("SELECT CASE WHEN COUNT(d) > 0 THEN true ELSE false END " +
           "FROM Descriptor d " +
           "JOIN d.imagen i " +
           "WHERE i.empleado.id = :idEmpleado " +
           "AND d.valido = true")
    boolean empleadoTieneDescriptorValido(@Param("idEmpleado") Long idEmpleado);
}
