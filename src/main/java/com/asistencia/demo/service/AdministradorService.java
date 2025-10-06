package com.asistencia.demo.service;

import com.asistencia.demo.dto.AdministradorCreateDTO;
import com.asistencia.demo.dto.AdministradorResponseDTO;
import com.asistencia.demo.dto.AdministradorUpdateDTO;
import com.asistencia.demo.model.Administrador;
import com.asistencia.demo.repository.AdministradorRepository;
import com.asistencia.demo.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class AdministradorService {

    @Autowired
    private AdministradorRepository administradorRepository;
    
    @Autowired
    private UsuarioRepository usuarioRepository;

    // 🆕 CREAR Administrador
    public AdministradorResponseDTO crearAdministrador(AdministradorCreateDTO adminDTO) {
        // 🔍 PASO 1: Validar unicidad de datos
        validarUnicidad(adminDTO.getCedulaIdentidad(), adminDTO.getCorreoInstitucional(), adminDTO.getNombreUsuario());
        
        // 🏗️ PASO 2: Convertir DTO a Entidad
        Administrador administrador = convertirCreateDTOAEntidad(adminDTO);
        
        // 💾 PASO 3: Guardar en base de datos
        Administrador administradorGuardado = administradorRepository.save(administrador);
        
        // 📤 PASO 4: Convertir a DTO de respuesta
        return convertirEntidadAResponseDTO(administradorGuardado);
    }

    // 📖 OBTENER Administrador por ID
    public AdministradorResponseDTO obtenerAdministrador(Integer id) {
        Administrador administrador = administradorRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Administrador no encontrado con ID: " + id));
        
        return convertirEntidadAResponseDTO(administrador);
    }

    // 📋 LISTAR todos los Administradores
    public List<AdministradorResponseDTO> listarAdministradores() {
        List<Administrador> administradores = administradorRepository.findAll();
        
        return administradores.stream()
            .map(this::convertirEntidadAResponseDTO)
            .collect(Collectors.toList());
    }

    // ✏️ ACTUALIZAR Administrador
    public AdministradorResponseDTO actualizarAdministrador(Integer id, AdministradorUpdateDTO adminDTO) {
        // 🔍 PASO 1: Buscar administrador existente
        Administrador administrador = administradorRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Administrador no encontrado con ID: " + id));
        
        // 🏗️ PASO 2: Actualizar campos permitidos
        actualizarEntidadDesdeDTO(administrador, adminDTO);
        
        // 💾 PASO 3: Guardar cambios
        Administrador administradorActualizado = administradorRepository.save(administrador);
        
        // 📤 PASO 4: Convertir a DTO de respuesta
        return convertirEntidadAResponseDTO(administradorActualizado);
    }

    // 🗑️ ELIMINAR Administrador (soft delete)
    public void desactivarAdministrador(Integer id) {
        Administrador administrador = administradorRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Administrador no encontrado con ID: " + id));
        
        // En lugar de eliminar, podrías marcar como inactivo
        // administrador.setActivo(false);
        // administradorRepository.save(administrador);
        
        // O eliminar permanentemente
        administradorRepository.delete(administrador);
    }

    // 🔐 OBTENER Administrador por nombre de usuario (para login)
    public AdministradorResponseDTO obtenerPorNombreUsuario(String nombreUsuario) {
        Administrador administrador = administradorRepository.findByNombreUsuario(nombreUsuario)
            .orElseThrow(() -> new RuntimeException("Administrador no encontrado con usuario: " + nombreUsuario));
        
        return convertirEntidadAResponseDTO(administrador);
    }

    // ========== MÉTODOS PRIVADOS DE APOYO ==========

    private void validarUnicidad(String cedula, String correo, String nombreUsuario) {
        // Validar cédula única
        if (usuarioRepository.existsByCedulaIdentidad(cedula)) {
            throw new RuntimeException("Ya existe un usuario con la cédula: " + cedula);
        }
        
        // Validar correo único
        if (usuarioRepository.existsByCorreoInstitucional(correo)) {
            throw new RuntimeException("Ya existe un usuario con el correo: " + correo);
        }
        
        // Validar nombre de usuario único
        if (administradorRepository.findByNombreUsuario(nombreUsuario).isPresent()) {
            throw new RuntimeException("Ya existe un administrador con el nombre de usuario: " + nombreUsuario);
        }
    }

    private Administrador convertirCreateDTOAEntidad(AdministradorCreateDTO dto) {
        Administrador administrador = new Administrador();
        
        // 🎯 Datos del Usuario (clase padre)
        administrador.setNombre(dto.getNombre());
        administrador.setApellido(dto.getApellido());
        administrador.setCedulaIdentidad(dto.getCedulaIdentidad());
        administrador.setCorreoInstitucional(dto.getCorreoInstitucional());
        administrador.setTelefono(dto.getTelefono());
        
        // 🎯 Datos específicos del Administrador
        administrador.setNombreUsuario(dto.getNombreUsuario());
        administrador.setContrasena(dto.getContrasena()); // 🚨 En producción, hashear aquí
        
        return administrador;
    }

    private void actualizarEntidadDesdeDTO(Administrador administrador, AdministradorUpdateDTO dto) {
        // 🎯 Actualizar solo campos permitidos
        administrador.setNombre(dto.getNombre());
        administrador.setApellido(dto.getApellido());
        administrador.setTelefono(dto.getTelefono());
        
        // 🎯 Contraseña solo si se proporciona (y hashearla)
        if (dto.getContrasena() != null && !dto.getContrasena().trim().isEmpty()) {
            administrador.setContrasena(dto.getContrasena()); // 🚨 Hashear en producción
        }
    }

    private AdministradorResponseDTO convertirEntidadAResponseDTO(Administrador administrador) {
        AdministradorResponseDTO responseDTO = new AdministradorResponseDTO();
        
        // 🎯 Datos del Usuario
        responseDTO.setIdUsuario(administrador.getIdUsuario());
        responseDTO.setNombre(administrador.getNombre());
        responseDTO.setApellido(administrador.getApellido());
        responseDTO.setCedulaIdentidad(administrador.getCedulaIdentidad());
        responseDTO.setCorreoInstitucional(administrador.getCorreoInstitucional());
        responseDTO.setTelefono(administrador.getTelefono());
        responseDTO.setCreationDate(administrador.getCreationDate());
        
        // 🎯 Datos específicos del Administrador
        responseDTO.setNombreUsuario(administrador.getNombreUsuario());
        
        // 🚫 NO incluimos la contraseña por seguridad
        
        return responseDTO;
    }
}