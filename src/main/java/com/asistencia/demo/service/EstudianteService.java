package com.asistencia.demo.service;

import com.asistencia.demo.dto.EstudianteDTO;
import com.asistencia.demo.model.Estudiante;
import com.asistencia.demo.repository.EstudianteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class EstudianteService {

    @Autowired
    private EstudianteRepository estudianteRepository;

    // Convertir Entity a DTO
    private EstudianteDTO convertToDTO(Estudiante estudiante) {
        EstudianteDTO dto = new EstudianteDTO();
        dto.setIdEstudiante(estudiante.getIdEstudiante());
        dto.setCedulaIdentidad(estudiante.getCedulaIdentidad());
        dto.setCorreoInstitucional(estudiante.getCorreoInstitucional());
        dto.setNroCelular(estudiante.getNroCelular());
        dto.setCreationDate(estudiante.getCreationDate());
        dto.setUpdateDate(estudiante.getUpdateDate());
        return dto;
    }

    // Convertir DTO a Entity
    private Estudiante convertToEntity(EstudianteDTO dto) {
        Estudiante estudiante = new Estudiante();
        estudiante.setIdEstudiante(dto.getIdEstudiante());
        estudiante.setCedulaIdentidad(dto.getCedulaIdentidad());
        estudiante.setCorreoInstitucional(dto.getCorreoInstitucional());
        estudiante.setNroCelular(dto.getNroCelular());
        estudiante.setCreationDate(dto.getCreationDate());
        estudiante.setUpdateDate(dto.getUpdateDate());
        return estudiante;
    }

    // Crear nuevo estudiante
    public EstudianteDTO crearEstudiante(EstudianteDTO estudianteDTO) {
        // Validar que no exista la cédula
        if (estudianteRepository.existsByCedulaIdentidad(estudianteDTO.getCedulaIdentidad())) {
            throw new RuntimeException("Ya existe un estudiante con la cédula: " + estudianteDTO.getCedulaIdentidad());
        }
        
        // Validar que no exista el correo
        if (estudianteRepository.existsByCorreoInstitucional(estudianteDTO.getCorreoInstitucional())) {
            throw new RuntimeException("Ya existe un estudiante con el correo: " + estudianteDTO.getCorreoInstitucional());
        }
        
        Estudiante estudiante = convertToEntity(estudianteDTO);
        estudiante.setCreationDate(LocalDateTime.now());
        Estudiante estudianteGuardado = estudianteRepository.save(estudiante);
        
        return convertToDTO(estudianteGuardado);
    }

    // Obtener todos los estudiantes
    @Transactional(readOnly = true)
    public List<EstudianteDTO> obtenerTodos() {
        return estudianteRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Obtener estudiante por ID
    @Transactional(readOnly = true)
    public Optional<EstudianteDTO> obtenerPorId(Integer id) {
        return estudianteRepository.findById(id)
                .map(this::convertToDTO);
    }

    // Obtener estudiante por cédula
    @Transactional(readOnly = true)
    public Optional<EstudianteDTO> obtenerPorCedula(String cedula) {
        return estudianteRepository.findByCedulaIdentidad(cedula)
                .map(this::convertToDTO);
    }

    // Obtener estudiante por correo
    @Transactional(readOnly = true)
    public Optional<EstudianteDTO> obtenerPorCorreo(String correo) {
        return estudianteRepository.findByCorreoInstitucional(correo)
                .map(this::convertToDTO);
    }

    // Actualizar estudiante
    public EstudianteDTO actualizarEstudiante(Integer id, EstudianteDTO estudianteDTO) {
        Optional<Estudiante> estudianteExistente = estudianteRepository.findById(id);
        
        if (estudianteExistente.isPresent()) {
            Estudiante estudiante = estudianteExistente.get();
            
            // Validar cédula única (si cambió)
            if (!estudiante.getCedulaIdentidad().equals(estudianteDTO.getCedulaIdentidad()) &&
                estudianteRepository.existsByCedulaIdentidad(estudianteDTO.getCedulaIdentidad())) {
                throw new RuntimeException("Ya existe un estudiante con la cédula: " + estudianteDTO.getCedulaIdentidad());
            }
            
            // Validar correo único (si cambió)
            if (!estudiante.getCorreoInstitucional().equals(estudianteDTO.getCorreoInstitucional()) &&
                estudianteRepository.existsByCorreoInstitucional(estudianteDTO.getCorreoInstitucional())) {
                throw new RuntimeException("Ya existe un estudiante con el correo: " + estudianteDTO.getCorreoInstitucional());
            }
            
            // Actualizar campos
            estudiante.setCedulaIdentidad(estudianteDTO.getCedulaIdentidad());
            estudiante.setCorreoInstitucional(estudianteDTO.getCorreoInstitucional());
            estudiante.setNroCelular(estudianteDTO.getNroCelular());
            estudiante.setUpdateDate(LocalDateTime.now());
            
            Estudiante estudianteActualizado = estudianteRepository.save(estudiante);
            return convertToDTO(estudianteActualizado);
        }
        
        throw new RuntimeException("Estudiante no encontrado con ID: " + id);
    }

    // Eliminar estudiante
    public void eliminarEstudiante(Integer id) {
        if (estudianteRepository.existsById(id)) {
            estudianteRepository.deleteById(id);
        } else {
            throw new RuntimeException("Estudiante no encontrado con ID: " + id);
        }
    }

    // Búsqueda por término
    @Transactional(readOnly = true)
    public List<EstudianteDTO> buscarPorTermino(String termino) {
        return estudianteRepository.buscarPorTermino(termino)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Verificar existencia por cédula
    @Transactional(readOnly = true)
    public boolean existePorCedula(String cedula) {
        return estudianteRepository.existsByCedulaIdentidad(cedula);
    }

    // Verificar existencia por correo
    @Transactional(readOnly = true)
    public boolean existePorCorreo(String correo) {
        return estudianteRepository.existsByCorreoInstitucional(correo);
    }
}