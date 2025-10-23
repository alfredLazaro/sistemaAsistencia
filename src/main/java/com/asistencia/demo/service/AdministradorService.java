package com.asistencia.demo.service;

import com.asistencia.demo.dto.administrador.AdministradorCreateDTO;
import com.asistencia.demo.dto.administrador.AdministradorResponseDTO;
import com.asistencia.demo.dto.administrador.AdministradorUpdateDTO;
import com.asistencia.demo.model.Administrador;
import com.asistencia.demo.model.Rol;
import com.asistencia.demo.repository.AdministradorRepository;
import com.asistencia.demo.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class AdministradorService {

    private AdministradorRepository administradorRepository;
    
    private UsuarioRepository usuarioRepository;

    private PasswordEncoder passwordEncoder;

    @Autowired
    public AdministradorService(AdministradorRepository administradorRepository,
                              UsuarioRepository usuarioRepository,
                              PasswordEncoder passwordEncoder) {
        this.administradorRepository = administradorRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // 🆕 CREAR Administrador
    public AdministradorResponseDTO registrarAdministrador(AdministradorCreateDTO adminDTO) {
        validarUnicidad(adminDTO.getCedulaIdentidad(), adminDTO.getCorreoInstitucional(), adminDTO.getNombreUsuario());
        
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
        administrador.setRol(Rol.ROLE_ADMIN);
        administrador.setCreationDate(LocalDateTime.now());
        administrador.setUpdateDate(LocalDateTime.now());
        // 🎯 Datos específicos del Administrador
        administrador.setNombreUsuario(dto.getNombreUsuario());
        administrador.setPassword(passwordEncoder.encode(dto.getpassword())); //contra codificada  
        return administrador;
    }

    private void actualizarEntidadDesdeDTO(Administrador administrador, AdministradorUpdateDTO dto) {
        // 🎯 Actualizar solo campos permitidos
        administrador.setNombre(dto.getNombre());
        administrador.setApellido(dto.getApellido());
        administrador.setTelefono(dto.getTelefono());
        
        //  Contraseña solo si se proporciona (y hashearla)
        if (dto.getpassword() != null && !dto.getpassword().trim().isEmpty()) {
            administrador.setPassword(passwordEncoder.encode(dto.getpassword())); //contra codificada
        }
    }

    private AdministradorResponseDTO convertirEntidadAResponseDTO(Administrador administrador) {
        AdministradorResponseDTO responseDTO = new AdministradorResponseDTO();
        
        //  Datos del Usuario
        responseDTO.setIdUsuario(administrador.getIdUsuario());
        responseDTO.setNombre(administrador.getNombre());
        responseDTO.setApellido(administrador.getApellido());
        responseDTO.setCedulaIdentidad(administrador.getCedulaIdentidad());
        responseDTO.setCorreoInstitucional(administrador.getCorreoInstitucional());
        responseDTO.setTelefono(administrador.getTelefono());
        responseDTO.setCreationDate(administrador.getCreationDate());
        
        //  Datos específicos del Administrador
        responseDTO.setNombreUsuario(administrador.getNombreUsuario());
        
        // 🚫 NO incluimos la contraseña por seguridad
        
        return responseDTO;
    }
    public boolean existePorNombreUsuario(String nombreUsuario) {
        return administradorRepository.findByNombreUsuario(nombreUsuario).isPresent();
    }
     public boolean existePorCorreo(String correo) {
        return usuarioRepository.existsByCorreoInstitucional(correo);
    }
     public Administrador obtenerEntidadPorNombreUsuario(String nombreUsuario) {
        return administradorRepository.findByNombreUsuario(nombreUsuario)
            .orElseThrow(() -> new RuntimeException("Administrador no encontrado con usuario: " + nombreUsuario));
    }
}