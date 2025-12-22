package com.asistencia.demo.service;

import com.asistencia.demo.dto.imagen.ImagenResponseDTO;
import com.asistencia.demo.model.Empleado;
import com.asistencia.demo.model.Imagen;
import com.asistencia.demo.repository.EmpleadoRepository;
import com.asistencia.demo.repository.ImagenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class ImagenServiceImpl implements ImagenService {

    @Autowired
    private ImagenRepository imagenRepository;
    
    @Autowired
    private EmpleadoRepository empleadoRepository;
    
    @Autowired
    private FileStorageService fileStorageService;

    @Override
    public ImagenResponseDTO subirImagen(MultipartFile file, Integer idEmpleado) {
        // Validar que el empleado existe
        Empleado empleado = empleadoRepository.findById(idEmpleado)
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado con ID: " + idEmpleado));
        
        // Validar el archivo
        if (file.isEmpty()) {
            throw new RuntimeException("El archivo está vacío");
        }
        
        // Validar tipo de contenido
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new RuntimeException("Solo se permiten archivos de imagen (PNG, JPG, JPEG)");
        }
        
        // Validar tamaño (opcional, ya está en application.properties pero validamos por seguridad)
        long maxSize = 5 * 1024 * 1024; // 5MB
        if (file.getSize() > maxSize) {
            throw new RuntimeException("El archivo excede el tamaño máximo permitido de 5MB");
        }
        
        try {
            // Guardar archivo físicamente
            String nombreArchivo = fileStorageService.storeFile(file);
            String rutaCompleta = fileStorageService.getFilePath(nombreArchivo);
            
            // Crear entidad Imagen
            Imagen imagen = new Imagen(
                nombreArchivo,
                file.getOriginalFilename(),
                rutaCompleta,
                file.getContentType(),
                file.getSize(),
                empleado
            );
            
            // Guardar en base de datos
            Imagen imagenGuardada = imagenRepository.save(imagen);
            
            // Retornar DTO
            return convertToResponseDTO(imagenGuardada);
            
        } catch (Exception e) {
            throw new RuntimeException("Error al subir la imagen: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ImagenResponseDTO> findById(Integer id) {
        return imagenRepository.findById(id)
                .map(this::convertToResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ImagenResponseDTO> findByEmpleado(Integer idEmpleado) {
        Empleado empleado = empleadoRepository.findById(idEmpleado)
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado con ID: " + idEmpleado));
        
        return imagenRepository.findByEmpleado(empleado)
                .stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Integer id) {
        Imagen imagen = imagenRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Imagen no encontrada con ID: " + id));
        
        try {
            // Eliminar archivo físico
            fileStorageService.deleteFile(imagen.getNombreArchivo());
            
            // Eliminar de base de datos
            imagenRepository.deleteById(id);
            
        } catch (Exception e) {
            throw new RuntimeException("Error al eliminar la imagen: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Imagen findEntityById(Integer id) {
        return imagenRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Imagen no encontrada con ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Imagen findEntityByNombreArchivo(String nombreArchivo) {
        return imagenRepository.findByNombreArchivo(nombreArchivo)
                .orElseThrow(() -> new RuntimeException("Imagen no encontrada con nombre: " + nombreArchivo));
    }

    @Override
    @Transactional(readOnly = true)
    public long contarImagenesPorEmpleado(Integer idEmpleado) {
        Empleado empleado = empleadoRepository.findById(idEmpleado)
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado con ID: " + idEmpleado));
        
        return imagenRepository.countByEmpleado(empleado);
    }

    @Override
    public void eliminarTodasImagenesEmpleado(Integer idEmpleado) {
        Empleado empleado = empleadoRepository.findById(idEmpleado)
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado con ID: " + idEmpleado));
        
        List<Imagen> imagenes = imagenRepository.findByEmpleado(empleado);
        
        // Eliminar archivos físicos
        for (Imagen imagen : imagenes) {
            try {
                fileStorageService.deleteFile(imagen.getNombreArchivo());
            } catch (Exception e) {
                // Log del error pero continuar eliminando
                System.err.println("Error al eliminar archivo: " + imagen.getNombreArchivo());
            }
        }
        
        // Eliminar de base de datos
        imagenRepository.deleteByEmpleado(empleado);
    }
    @Override
    public List<ImagenResponseDTO> subirImagenesMasivas(MultipartFile[] files, Integer idEmpleado) {
        // Validar que el empleado existe
        Empleado empleado = empleadoRepository.findById(idEmpleado)
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado con ID: " + idEmpleado));
        
        List<ImagenResponseDTO> imagenesSubidas = new ArrayList<>();
        
        for (MultipartFile file : files) {
            try {
                // Validar el archivo
                if (file.isEmpty()) {
                    System.err.println("Archivo vacío ignorado");
                    continue;
                }
                
                // Validar tipo de contenido
                String contentType = file.getContentType();
                if (contentType == null || !contentType.startsWith("image/")) {
                    System.err.println("Archivo no es imagen: " + file.getOriginalFilename());
                    continue;
                }
                
                // Validar tamaño
                long maxSize = 5 * 1024 * 1024; // 5MB
                if (file.getSize() > maxSize) {
                    System.err.println("Archivo excede tamaño máximo: " + file.getOriginalFilename());
                    continue;
                }
                
                // Guardar archivo físicamente
                String nombreArchivo = fileStorageService.storeFile(file);
                String rutaCompleta = fileStorageService.getFilePath(nombreArchivo);
                
                // Crear entidad Imagen
                Imagen imagen = new Imagen(
                    nombreArchivo,
                    file.getOriginalFilename(),
                    rutaCompleta,
                    file.getContentType(),
                    file.getSize(),
                    empleado
                );
                
                // Guardar en base de datos
                Imagen imagenGuardada = imagenRepository.save(imagen);
                imagenesSubidas.add(convertToResponseDTO(imagenGuardada));
                
            } catch (Exception e) {
                System.err.println("Error al subir imagen " + file.getOriginalFilename() + ": " + e.getMessage());
            }
        }
        
        return imagenesSubidas;
    }
    // ========== MÉTODOS DE CONVERSIÓN ==========
    
    private ImagenResponseDTO convertToResponseDTO(Imagen imagen) {
        ImagenResponseDTO dto = new ImagenResponseDTO();
        dto.setIdImagen(imagen.getIdImagen());
        dto.setNombreArchivo(imagen.getNombreArchivo());
        dto.setNombreOriginal(imagen.getNombreOriginal());
        dto.setMimeType(imagen.getMimeType());
        dto.setTamanioBytes(imagen.getTamanioBytes());
        dto.setTamanioFormateado(imagen.getTamanioFormateado());
        dto.setFechaSubida(imagen.getFechaSubida());
        if(imagen.getDescriptor()!=null){
            dto.setIdDescriptor(imagen.getDescriptor().getIdDescriptor());
        }
        // Información del empleado
        if (imagen.getEmpleado() != null) {
            dto.setIdEmpleado(imagen.getEmpleado().getIdUsuario());
            dto.setNombreEmpleado(imagen.getEmpleado().getNombre() + " " + imagen.getEmpleado().getApellido());
        }
        
        // Generar URL de descarga
        String urlDescarga = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/imagenes/descargar/")
                .path(imagen.getNombreArchivo())
                .toUriString();
        dto.setUrlDescarga(urlDescarga);
        
        return dto;
    }
}