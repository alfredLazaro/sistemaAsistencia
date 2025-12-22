package com.asistencia.demo.service;

import com.asistencia.demo.dto.ubicacion.*;
import com.asistencia.demo.model.Ubicacion;

import java.util.List;
import java.util.Optional;

public interface UbicacionService {
    
    // Operaciones CRUD básicas
    List<UbicacionResponseDTO> findAll();
    Optional<UbicacionResponseDTO> findById(Integer id);
    UbicacionResponseDTO create(UbicacionRequestDTO request);
    UbicacionResponseDTO update(Integer id, UbicacionRequestDTO request);
    void deleteById(Integer id);
    
    // Operaciones de búsqueda
    List<UbicacionResumenDTO> findByNombreContaining(String nombre);
    List<UbicacionResumenDTO> findByDireccionContaining(String direccion);
    List<UbicacionResumenDTO> findUbicacionesActivas();
    
    // Operaciones de geolocalización
    ValidacionUbicacionResponseDTO validarUbicacionParaAsistencia(ValidacionUbicacionRequestDTO request);
    List<UbicacionResumenDTO> findUbicacionesCercanas(Double latitud, Double longitud, Double radioKm);
    
    // Operaciones de verificación
    boolean existsByNombre(String nombre);
    boolean existsByNombreAndIdNot(String nombre, Integer id);
    
    // Operaciones con entidades (para uso interno)
    Optional<Ubicacion> findEntityById(Integer id);
/*     Ubicacion asociarImagenAUbicacion(Integer idUbicacion, Integer idImagen);
    Ubicacion removerImagenDeUbicacion(Integer idUbicacion); */
}