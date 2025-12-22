package com.asistencia.demo.service;

import com.asistencia.demo.dto.imagen.ImagenResponseDTO;
import com.asistencia.demo.model.Imagen;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

public interface ImagenService {
    
    // Operaciones CRUD
    ImagenResponseDTO subirImagen(MultipartFile file, Integer idEmpleado);
    Optional<ImagenResponseDTO> findById(Integer id);
    List<ImagenResponseDTO> findByEmpleado(Integer idEmpleado);
    void deleteById(Integer id);
    
    // Operaciones específicas
    Imagen findEntityById(Integer id);
    Imagen findEntityByNombreArchivo(String nombreArchivo);
    long contarImagenesPorEmpleado(Integer idEmpleado);
    void eliminarTodasImagenesEmpleado(Integer idEmpleado);
    // Subir múltiples imágenes para un empleado
    List<ImagenResponseDTO> subirImagenesMasivas(MultipartFile[] files, Integer idEmpleado);
}