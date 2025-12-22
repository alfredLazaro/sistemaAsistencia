package com.asistencia.demo.repository;

import com.asistencia.demo.model.Imagen;
import com.asistencia.demo.model.Empleado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ImagenRepository extends JpaRepository<Imagen, Integer> {
    
    // Buscar imágenes por empleado
    List<Imagen> findByEmpleado(Empleado empleado);
    
    // Buscar por nombre de archivo
    Optional<Imagen> findByNombreArchivo(String nombreArchivo);
    
    // Contar imágenes de un empleado
    long countByEmpleado(Empleado empleado);
    
    // Eliminar todas las imágenes de un empleado
    void deleteByEmpleado(Empleado empleado);
}