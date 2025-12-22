package com.asistencia.demo.service;

import com.asistencia.demo.dto.empleado.EmpleadoCompletoDTO;
import com.asistencia.demo.dto.empleado.EmpleadoCreateDTO;
import com.asistencia.demo.dto.empleado.EmpleadoResponseDTO;
import com.asistencia.demo.dto.empleado.EmpleadoUpdateDTO;
import com.asistencia.demo.model.Empleado;
import com.asistencia.demo.model.Ubicacion;
import com.asistencia.demo.repository.EmpleadoRepository;
import com.asistencia.demo.repository.UbicacionRepository;
import com.asistencia.demo.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class EmpleadoService {

    @Autowired
    private EmpleadoRepository empleadoRepository;
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private AuthService authService;
    @Autowired
    private UbicacionRepository ubicacionRepository;
    public EmpleadoResponseDTO crearEmpleado(EmpleadoCreateDTO empleadoDTO, Integer adminId) {
        if (!authService.validarAdministrador(adminId)) {
            throw new RuntimeException("No tiene permisos para crear empleados");
        }
        validarUnicidad(empleadoDTO.getCedulaIdentidad(), empleadoDTO.getCorreoInstitucional());
        
        Empleado empleado = convertirCreateDTOAEntidad(empleadoDTO);
        Empleado empleadoGuardado = empleadoRepository.save(empleado);
        
        return convertirEntidadAResponseDTO(empleadoGuardado);
    }

    public EmpleadoResponseDTO obtenerEmpleado(Integer id) {
        Empleado empleado = empleadoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Empleado no encontrado con ID: " + id));
        
        return convertirEntidadAResponseDTO(empleado);
    }

    public Empleado findById(Integer id) {
        Empleado empleado = empleadoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Empleado no encontrado con ID: " + id));
        
        return empleado;
    }
    // ========== LISTAR TODOS LOS EMPLEADOS ==========
    public List<EmpleadoResponseDTO> listarEmpleados() {
        List<Empleado> empleados = empleadoRepository.findAll();
        
        return empleados.stream()
            .map(this::convertirEntidadAResponseDTO)
            .collect(Collectors.toList());
    }
    @Transactional(readOnly = true)
    public List<EmpleadoCompletoDTO> listarEmpleadosCompletos() {
        // Usar consulta optimizada para evitar problema N+1
        List<Empleado> empleados = empleadoRepository.findAll();
                // Convertir a DTOs y completar la información
        return empleados.stream()
                .map(this::construirEmpleadoCompleto)
                .collect(Collectors.toList());
    }
    private EmpleadoCompletoDTO construirEmpleadoCompleto(Empleado empleado) {
        EmpleadoCompletoDTO dto = convertirEntidadBasicaADTO(empleado);
        return dto;
    }

    /**
     * Conversión básica de Empleado a DTO (solo datos del empleado)
     */
    private EmpleadoCompletoDTO convertirEntidadBasicaADTO(Empleado empleado) {
        EmpleadoCompletoDTO dto = new EmpleadoCompletoDTO();
        dto.setIdUsuario(empleado.getIdUsuario());
        dto.setNombre(empleado.getNombre());
        dto.setApellido(empleado.getApellido());
        dto.setEmail(empleado.getCorreoInstitucional());
        dto.setcedulaIdentidad(empleado.getCedulaIdentidad());
        dto.setCargo(empleado.getCargo());
        dto.setActivo(empleado.isActivo());
        dto.setTelefono(empleado.getTelefono());
        if(empleado.getUbicacion()!=null){
            dto.setIdUbicacion(empleado.getUbicacion().getIdUbicacion());
        }
        return dto;
    }
    // ========== ACTUALIZAR EMPLEADO ==========
    public EmpleadoResponseDTO actualizarEmpleado(Integer id, EmpleadoUpdateDTO empleadoDTO, Integer adminId) {
        // Validar permisos
        if (!authService.validarAdministrador(adminId)) {
            throw new RuntimeException("No tiene permisos para actualizar empleados");
        }
        // Buscar empleado existente
        Empleado empleado = empleadoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Empleado no encontrado con ID: " + id));
        
        // Actualizar campos permitidos
        actualizarEntidadDesdeDTO(empleado, empleadoDTO);
        
        // Guardar cambios
        Empleado empleadoActualizado = empleadoRepository.save(empleado);
        
        return convertirEntidadAResponseDTO(empleadoActualizado);
    }
    public EmpleadoResponseDTO actualizarEmpleadoTelf(Integer id, EmpleadoUpdateDTO empleadoDTO, Integer adminId) {
        // Validar permisos
        if (!authService.validarAdministrador(adminId)) {
            throw new RuntimeException("No tiene permisos para actualizar empleados");
        }
        // Buscar empleado existente
        Empleado empleado = empleadoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Empleado no encontrado con ID: " + id));
        
        // Actualizar campos permitidos
        actualizarTelfEmplead(empleado, empleadoDTO);
        
        // Guardar cambios
        Empleado empleadoActualizado = empleadoRepository.save(empleado);
        
        return convertirEntidadAResponseDTO(empleadoActualizado);
    }

    // ========== ELIMINAR EMPLEADO ==========
    public void eliminarEmpleado(Integer id, Integer adminId) {
        // Validar permisos
        if (!authService.validarAdministrador(adminId)) {
            throw new RuntimeException("No tiene permisos para actualizar empleados");
        }
        Empleado empleado = empleadoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Empleado no encontrado con ID: " + id));
        
        // ELIMINACIÓN PERMANENTE
        empleadoRepository.delete(empleado);
        
        /* empleado.setActivo(false);
        empleadoRepository.save(empleado); */
    }

    // ========== BUSCAR EMPLEADOS POR CARGO ==========
    public List<EmpleadoResponseDTO> buscarPorCargo(String cargo) {
        List<Empleado> empleados = empleadoRepository.findByCargo(cargo);
        
        return empleados.stream()
            .map(this::convertirEntidadAResponseDTO)
            .collect(Collectors.toList());
    }
    @Transactional
    public void actualizarUbicacion(Integer idEmpleado, Integer idUbicacion) {
        // Buscar empleado
        Empleado empleado = empleadoRepository.findById(idEmpleado)
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado con ID: " + idEmpleado));
        
        // Buscar ubicación
        Ubicacion ubicacion = ubicacionRepository.findById(idUbicacion)
                .orElseThrow(() -> new RuntimeException("Ubicación no encontrada con ID: " + idUbicacion));
        
        // Actualizar ubicación
        empleado.setUbicacion(ubicacion);
        
        // Guardar
        empleadoRepository.save(empleado);
    }
    // ========== MÉTODOS ADICIONALES ÚTILES ==========
    // BUSCAR EMPLEADOS ACTIVOS
    public List<EmpleadoResponseDTO> listarEmpleadosActivos() {
        List<Empleado> empleados = empleadoRepository.findByActivoTrue();
        return empleados.stream()
            .map(this::convertirEntidadAResponseDTO)
            .collect(Collectors.toList());
    }

    // REACTIVAR EMPLEADO
    public EmpleadoResponseDTO reactivarEmpleado(Integer id) {
        Empleado empleado = empleadoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Empleado no encontrado con ID: " + id));
        empleado.setActivo(true);
        Empleado empleadoReactivated = empleadoRepository.save(empleado);
        return convertirEntidadAResponseDTO(empleadoReactivated);
    }

    // BUSCAR POR CÉDULA
    public EmpleadoResponseDTO buscarPorCedula(String cedula) {
        Empleado empleado = empleadoRepository.findByCedulaIdentidad(cedula)
            .orElseThrow(() -> new RuntimeException("Empleado no encontrado con cédula: " + cedula));
        return convertirEntidadAResponseDTO(empleado);
    }

    // ========== MÉTODOS PRIVADOS DE APOYO ==========
    private void validarUnicidad(String cedulaIdentidad, String correoInstitucional) {
        if (usuarioRepository.existsByCedulaIdentidad(cedulaIdentidad)) {
            throw new RuntimeException("Ya existe un usuario con la cédula: " + cedulaIdentidad);
        }
        if (usuarioRepository.existsByCorreoInstitucional(correoInstitucional)) {
            throw new RuntimeException("Ya existe un usuario con el correo: " + correoInstitucional);
        }
    }

    private Empleado convertirCreateDTOAEntidad(EmpleadoCreateDTO dto) {
        Empleado empleado = new Empleado();
        // Datos del Usuario (padre)
        empleado.setNombre(dto.getNombre());
        empleado.setApellido(dto.getApellido());
        empleado.setCedulaIdentidad(dto.getCedulaIdentidad());
        empleado.setCorreoInstitucional(dto.getCorreoInstitucional());
        empleado.setTelefono(dto.getTelefono());
        // Datos específicos del Empleado
        empleado.setCargo(dto.getCargo());
        empleado.setActivo(true);
        empleado.setCreationDate(LocalDateTime.now());
        empleado.setUpdateDate(LocalDateTime.now());
        
        return empleado;
    }

    private void actualizarEntidadDesdeDTO(Empleado empleado, EmpleadoUpdateDTO dto) {
        // Actualizar solo campos permitidos
        empleado.setTelefono(dto.getTelefono());
        empleado.setCargo(dto.getCargo());
        empleado.setActivo(dto.getActivo());
        empleado.setUpdateDate(LocalDateTime.now());
        // NO actualizamos: cédula, correo (datos sensibles que no deberían cambiar)
    }
    private void actualizarTelfEmplead(Empleado empleado, EmpleadoUpdateDTO dto) {
        // Actualizar solo campos permitidos
        if (dto.getTelefono() != null) {
            empleado.setTelefono(dto.getTelefono());
        }
        if (dto.getCargo() != null) {
            empleado.setCargo(dto.getCargo());
        }
        if (dto.getActivo() != null) {
            empleado.setActivo(dto.getActivo());
        }
        empleado.setUpdateDate(LocalDateTime.now());
        // NO actualizamos: cédula, correo (datos sensibles que no deberían cambiar)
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