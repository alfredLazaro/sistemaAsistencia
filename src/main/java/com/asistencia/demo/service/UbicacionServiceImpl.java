package com.asistencia.demo.service;

import com.asistencia.demo.config.DuplicateResourceException;
import com.asistencia.demo.dto.ubicacion.*;
import com.asistencia.demo.model.Ubicacion;
import com.asistencia.demo.repository.UbicacionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class UbicacionServiceImpl implements UbicacionService {

    @Autowired
    private UbicacionRepository ubicacionRepository;
    @Override
    @Transactional(readOnly = true)
    public List<UbicacionResponseDTO> findAll() {
        return ubicacionRepository.findAll().stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UbicacionResponseDTO> findById(Integer id) {
        return ubicacionRepository.findById(id)
                .map(this::convertToResponseDTO);
    }

    @Override
    public UbicacionResponseDTO create(UbicacionRequestDTO request) {
        // Validar que no exista una ubicación con el mismo nombre
        if (ubicacionRepository.findByNombre(request.getNombre()).isPresent()) {
            System.err.println("nombre repetiddooooooooooooooooooooooo");
            throw new DuplicateResourceException("Ya existe una ubicación con el nombre: " + request.getNombre());
        }
        
        Ubicacion ubicacion = convertToEntity(request);
        Ubicacion guardada = ubicacionRepository.save(ubicacion);
        return convertToResponseDTO(guardada);
    }

    @Override
    public UbicacionResponseDTO update(Integer id, UbicacionRequestDTO request) {
        Ubicacion ubicacion = ubicacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ubicación no encontrada con ID: " + id));
        
        // Validar que no exista otra ubicación con el mismo nombre
        if (ubicacionRepository.existsByNombreAndIdNot(request.getNombre(), id)) {
            throw new RuntimeException("Ya existe otra ubicación con el nombre: " + request.getNombre());
        }
        
        // Actualizar campos
        ubicacion.setNombre(request.getNombre());
        ubicacion.setDireccion(request.getDireccion());
        ubicacion.setLatitud(request.getLatitud());
        ubicacion.setLongitud(request.getLongitud());
        ubicacion.setRadioPermitidoMetros(request.getRadioPermitidoMetros());
        
        Ubicacion actualizada = ubicacionRepository.save(ubicacion);
        return convertToResponseDTO(actualizada);
    }

    @Override
    public void deleteById(Integer id) {
        Ubicacion ubicacion = ubicacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ubicación no encontrada con ID: " + id));
        
        // Verificar si tiene asistencias asociadas
        if (!ubicacion.getAsistencias().isEmpty()) {
            throw new RuntimeException("No se puede eliminar la ubicación porque tiene asistencias asociadas");
        }
        
        ubicacionRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UbicacionResumenDTO> findByNombreContaining(String nombre) {
        return ubicacionRepository.findByNombreContainingIgnoreCase(nombre).stream()
                .map(this::convertToResumenDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UbicacionResumenDTO> findByDireccionContaining(String direccion) {
        return ubicacionRepository.findByDireccionContainingIgnoreCase(direccion).stream()
                .map(this::convertToResumenDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UbicacionResumenDTO> findUbicacionesActivas() {
        return ubicacionRepository.findByRadioPermitidoMetrosGreaterThan(0).stream()
                .map(this::convertToResumenDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ValidacionUbicacionResponseDTO validarUbicacionParaAsistencia(ValidacionUbicacionRequestDTO request) {
        Ubicacion ubicacion = ubicacionRepository.findById(request.getIdUbicacion())
                .orElseThrow(() -> new RuntimeException("Ubicación no encontrada con ID: " + request.getIdUbicacion()));
        
        // Verificar si la ubicación está activa
        if (ubicacion.getRadioPermitidoMetros() <= 0) {
            return ValidacionUbicacionResponseDTO.invalida(
                "La ubicación no está activa para marcar asistencia", 
                0.0, 
                ubicacion.getRadioPermitidoMetros(), 
                convertToResumenDTO(ubicacion)
            );
        }
        
        // Calcular distancia entre las coordenadas
        Double distancia = calcularDistancia(
            request.getLatitudUsuario(), request.getLongitudUsuario(),
            ubicacion.getLatitud(), ubicacion.getLongitud()
        );
        
        // Verificar si está dentro del radio permitido
        if (distancia <= ubicacion.getRadioPermitidoMetros()) {
            return ValidacionUbicacionResponseDTO.valida(
                distancia, 
                ubicacion.getRadioPermitidoMetros(), 
                convertToResumenDTO(ubicacion)
            );
        } else {
            return ValidacionUbicacionResponseDTO.invalida(
                "Está fuera del radio permitido. Distancia: " + String.format("%.2f", distancia) + " metros", 
                distancia, 
                ubicacion.getRadioPermitidoMetros(), 
                convertToResumenDTO(ubicacion)
            );
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<UbicacionResumenDTO> findUbicacionesCercanas(Double latitud, Double longitud, Double radioKm) {
        return ubicacionRepository.findUbicacionesCercanas(latitud, longitud, radioKm).stream()
                .map(this::convertToResumenDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByNombre(String nombre) {
        return ubicacionRepository.findByNombre(nombre).isPresent();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByNombreAndIdNot(String nombre, Integer id) {
        return ubicacionRepository.existsByNombreAndIdNot(nombre, id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Ubicacion> findEntityById(Integer id) {
        return ubicacionRepository.findById(id);
    }
/*     @Override
    public Ubicacion asociarImagenAUbicacion(Integer idUbicacion, Integer idImagen) {
        // Buscar la ubicación
        Ubicacion ubicacion = ubicacionRepository.findById(idUbicacion)
                .orElseThrow(() -> new RuntimeException("Ubicación no encontrada con id: " + idUbicacion));

        // Buscar la imagen
        Imagen imagen = imagenRepository.findById(idImagen)
                .orElseThrow(() -> new RuntimeException("Imagen no encontrada con id: " + idImagen));

        // Asociar la imagen a la ubicación
        ubicacion.setImagen(imagen);

        // Guardar y retornar la ubicación actualizada
        return ubicacionRepository.save(ubicacion);
    }
    @Override
    public Ubicacion removerImagenDeUbicacion(Integer idUbicacion) {
        Ubicacion ubicacion = ubicacionRepository.findById(idUbicacion)
                .orElseThrow(() -> new RuntimeException("Ubicación no encontrada con id: " + idUbicacion));

        ubicacion.setImagen(null);
        return ubicacionRepository.save(ubicacion);
    } */
    // ========== MÉTODOS DE CONVERSIÓN ==========
    
    private UbicacionResponseDTO convertToResponseDTO(Ubicacion ubicacion) {
        UbicacionResponseDTO dto = new UbicacionResponseDTO();
        dto.setIdUbicacion(ubicacion.getIdUbicacion());
        dto.setNombre(ubicacion.getNombre());
        dto.setDireccion(ubicacion.getDireccion());
        dto.setLatitud(ubicacion.getLatitud());
        dto.setLongitud(ubicacion.getLongitud());
        dto.setRadioPermitidoMetros(ubicacion.getRadioPermitidoMetros());
        dto.setTotalAsistencias(ubicacion.getAsistencias() != null ? ubicacion.getAsistencias().size() : 0);
        //dto.setUrlImagen(ubicacion.getImagen().getRutaCompleta());
        return dto;
    }
    
    private UbicacionResumenDTO convertToResumenDTO(Ubicacion ubicacion) {
        return new UbicacionResumenDTO(
            ubicacion.getIdUbicacion(),
            ubicacion.getNombre(),
            ubicacion.getDireccion(),
            ubicacion.getRadioPermitidoMetros() > 0
        );
    }
    
    private Ubicacion convertToEntity(UbicacionRequestDTO request) {
        Ubicacion ubicacion = new Ubicacion();
        ubicacion.setNombre(request.getNombre());
        ubicacion.setDireccion(request.getDireccion());
        ubicacion.setLatitud(request.getLatitud());
        ubicacion.setLongitud(request.getLongitud());
        ubicacion.setRadioPermitidoMetros(request.getRadioPermitidoMetros());
        return ubicacion;
    }
    
    // ========== MÉTODOS DE GEOLOCALIZACIÓN ==========
    
    /**
     * Calcula la distancia entre dos puntos geográficos usando la fórmula Haversine
     * @return Distancia en metros
     */
    private Double calcularDistancia(Double lat1, Double lon1, Double lat2, Double lon2) {
        final int RADIO_TIERRA_KM = 6371;
        
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        // Convertir a metros
        return RADIO_TIERRA_KM * c * 1000;
    }
}