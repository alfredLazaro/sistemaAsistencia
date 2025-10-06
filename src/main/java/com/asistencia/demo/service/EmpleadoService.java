package com.asistencia.demo.service;

import com.asistencia.demo.dto.EmpleadoCreateDTO;
import com.asistencia.demo.dto.EmpleadoResponseDTO;
import com.asistencia.demo.model.Empleado;
import com.asistencia.demo.repository.EmpleadoRepository;
import com.asistencia.demo.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EmpleadoService {

    @Autowired
    private EmpleadoRepository empleadoRepository;
    
    @Autowired
    private UsuarioRepository usuarioRepository;

    public EmpleadoResponseDTO crearEmpleado(EmpleadoCreateDTO empleadoDTO) {
        // 🔍 PASO 1: Validar que no exista otro usuario con misma cédula o correo
        validarUnicidad(empleadoDTO.getCedulaIdentidad(), empleadoDTO.getCorreoInstitucional());
        
        // 🏗️ PASO 2: Convertir DTO a Entidad
        Empleado empleado = convertirDTOAEntidad(empleadoDTO);
        
        // 💾 PASO 3: Guardar en base de datos
        Empleado empleadoGuardado = empleadoRepository.save(empleado);
        
        // 📤 PASO 4: Convertir Entidad a DTO de respuesta
        EmpleadoResponseDTO responseDTO = convertirEntidadAResponseDTO(empleadoGuardado);
        
        return responseDTO;
    }

    private void validarUnicidad(String cedulaIdentidad, String correoInstitucional) {
        // Validar que no exista otra cédula
        boolean existeCedula = usuarioRepository.existsByCedulaIdentidad(cedulaIdentidad);
        if (existeCedula) {
            throw new RuntimeException("Ya existe un usuario con la cédula: " + cedulaIdentidad);
        }
        
        // Validar que no exista otro correo
        boolean existeCorreo = usuarioRepository.existsByCorreoInstitucional(correoInstitucional);
        if (existeCorreo) {
            throw new RuntimeException("Ya existe un usuario con el correo: " + correoInstitucional);
        }
    }

    private Empleado convertirDTOAEntidad(EmpleadoCreateDTO dto) {
        Empleado empleado = new Empleado();
        
        // 🎯 Datos del Usuario (padre)
        empleado.setNombre(dto.getNombre());
        empleado.setApellido(dto.getApellido());
        empleado.setCedulaIdentidad(dto.getCedulaIdentidad());
        empleado.setCorreoInstitucional(dto.getCorreoInstitucional());
        empleado.setTelefono(dto.getTelefono());
        
        // 🎯 Datos específicos del Empleado
        empleado.setCargo(dto.getCargo());
        empleado.setActivo(true); // Por defecto activo al crear
        
        // ⏰ Las fechas (creationDate, updateDate) se generan automáticamente con @PrePersist
        
        return empleado;
    }

    private EmpleadoResponseDTO convertirEntidadAResponseDTO(Empleado empleado) {
        EmpleadoResponseDTO responseDTO = new EmpleadoResponseDTO();
        
        responseDTO.setIdUsuario(empleado.getIdUsuario());
        responseDTO.setNombre(empleado.getNombre());
        responseDTO.setApellido(empleado.getApellido());
        responseDTO.setCedulaIdentidad(empleado.getCedulaIdentidad());
        responseDTO.setCorreoInstitucional(empleado.getCorreoInstitucional());
        responseDTO.setTelefono(empleado.getTelefono());
        responseDTO.setCargo(empleado.getCargo());
        responseDTO.setActivo(empleado.isActivo());
        responseDTO.setCreationDate(empleado.getCreationDate());
        
        return responseDTO;
    }
}