package com.asistencia.demo.service;

import com.asistencia.demo.dto.horario.HorarioRequestDTO;
import com.asistencia.demo.dto.horario.HorarioResponseDTO;
import com.asistencia.demo.model.Horario;
import com.asistencia.demo.model.DiaSemana;
import com.asistencia.demo.model.Empleado;    
import com.asistencia.demo.repository.HorarioRepository;
import com.asistencia.demo.repository.EmpleadoRepository;
import com.asistencia.demo.repository.AdministradorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class HorarioService {
    @Autowired
    private HorarioRepository horarioRepository;
    @Autowired
    private EmpleadoRepository empleadoRepository;
    @Autowired
    private AdministradorRepository administradorRepository;
    
    // Crear nuevo horario
    public HorarioResponseDTO crearHorario(HorarioRequestDTO horarioDTO, Integer idAdministrador) {
        // Verificar que el administrador existe
        administradorRepository.findById(idAdministrador)
            .orElseThrow(() -> new RuntimeException("Administrador no encontrado"));
        // Verificar que el empleado existe
        Empleado empleado = empleadoRepository.findById(horarioDTO.getIdEmpleado())
            .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
        /* 
        if (horarioExistente.isPresent()) {
            throw new RuntimeException("El empleado ya tiene un horario para " + horarioDTO.getDiaSemana());
        } */
        Horario horario = new Horario();
        horario.setDiaSemana(horarioDTO.getDiaSemana());
        horario.setHoraEntrada(horarioDTO.getHoraEntrada());
        horario.setHoraSalida(horarioDTO.getHoraSalida());
        horario.setToleranciaMinutos(horarioDTO.getToleranciaMinutos());
        horario.setEmpleado(empleado);
        Horario horarioGuardado = horarioRepository.save(horario);
        return convertirAResponseDTO(horarioGuardado);
    }
    // Actualizar horario existente
    public HorarioResponseDTO actualizarHorario(Integer idHorario, HorarioRequestDTO horarioDTO, Integer idAdministrador) {
        // Verificar permisos del administrador
        administradorRepository.findById(idAdministrador)
            .orElseThrow(() -> new RuntimeException("Administrador no encontrado"));
        
        // Buscar horario existente
        Horario horario = horarioRepository.findById(idHorario)
            .orElseThrow(() -> new RuntimeException("Horario no encontrado"));
        
        // Actualizar datos
        horario.setDiaSemana(horarioDTO.getDiaSemana());
        horario.setHoraEntrada(horarioDTO.getHoraEntrada());
        horario.setHoraSalida(horarioDTO.getHoraSalida());
        horario.setToleranciaMinutos(horarioDTO.getToleranciaMinutos());
        
        Horario horarioActualizado = horarioRepository.save(horario);
        
        return convertirAResponseDTO(horarioActualizado);
    }
    // Eliminar horario
    public void eliminarHorario(Integer idHorario, Integer idAdministrador) {
        // Verificar permisos del administrador
        administradorRepository.findById(idAdministrador)
            .orElseThrow(() -> new RuntimeException("Administrador no encontrado"));
        
        // Verificar que el horario existe
        Horario horario = horarioRepository.findById(idHorario)
            .orElseThrow(() -> new RuntimeException("Horario no encontrado"));
        
        horarioRepository.delete(horario);
    }
    // Obtener horarios por empleado
    public List<HorarioResponseDTO> obtenerHorariosPorEmpleado(Integer idEmpleado) {
        Empleado empleado = empleadoRepository.findById(idEmpleado)
            .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
        
        return horarioRepository.findByEmpleado(empleado).stream()
            .map(this::convertirAResponseDTO)
            .collect(Collectors.toList());
    }
    //@Override
    public List<HorarioResponseDTO> crearHorariosMasivos(List<HorarioRequestDTO> horariosDTO, Integer idAdministrador) {
        // Verificar que el administrador existe
        administradorRepository.findById(idAdministrador)
            .orElseThrow(() -> new RuntimeException("Administrador no encontrado"));
        
        List<HorarioResponseDTO> horariosCreados = new ArrayList<>();
        
        for (HorarioRequestDTO horarioDTO : horariosDTO) {
            try {
                // Verificar que el empleado existe
                Empleado empleado = empleadoRepository.findById(horarioDTO.getIdEmpleado())
                    .orElseThrow(() -> new RuntimeException("Empleado no encontrado con ID: " + horarioDTO.getIdEmpleado()));
                
                Horario horario = new Horario();
                horario.setDiaSemana(horarioDTO.getDiaSemana());
                horario.setHoraEntrada(horarioDTO.getHoraEntrada());
                horario.setHoraSalida(horarioDTO.getHoraSalida());
                horario.setToleranciaMinutos(horarioDTO.getToleranciaMinutos());
                horario.setEmpleado(empleado);
                
                Horario horarioGuardado = horarioRepository.save(horario);
                horariosCreados.add(convertirAResponseDTO(horarioGuardado));
                
            } catch (Exception e) {
                // Log del error pero continuar con los demás horarios
                System.err.println("Error al crear horario: " + e.getMessage());
            }
        }
        
        return horariosCreados;
    }

    //@Override
    public List<HorarioResponseDTO> reemplazarHorariosEmpleado(Integer idEmpleado, List<HorarioRequestDTO> horariosDTO, Integer idAdministrador) {
        // Verificar que el administrador existe
        administradorRepository.findById(idAdministrador)
            .orElseThrow(() -> new RuntimeException("Administrador no encontrado"));
        
        // Verificar que el empleado existe
        Empleado empleado = empleadoRepository.findById(idEmpleado)
            .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
        
        // Eliminar horarios existentes
        List<Horario> horariosExistentes = horarioRepository.findByEmpleado(empleado);
        horarioRepository.deleteAll(horariosExistentes);
        
        // Crear nuevos horarios
        List<HorarioResponseDTO> horariosCreados = new ArrayList<>();
        
        for (HorarioRequestDTO horarioDTO : horariosDTO) {
            Horario horario = new Horario();
            horario.setDiaSemana(horarioDTO.getDiaSemana());
            horario.setHoraEntrada(horarioDTO.getHoraEntrada());
            horario.setHoraSalida(horarioDTO.getHoraSalida());
            horario.setToleranciaMinutos(horarioDTO.getToleranciaMinutos());
            horario.setEmpleado(empleado);
            
            Horario horarioGuardado = horarioRepository.save(horario);
            horariosCreados.add(convertirAResponseDTO(horarioGuardado));
        }
        
        return horariosCreados;
    }
    public List<Horario> obtenerHorariosDelDia(Empleado empleado, LocalDate fecha) {
        DiaSemana diaSemana = obtenerDiaSemana(fecha);
        return horarioRepository.findByEmpleadoAndDiaSemana(empleado, diaSemana);
    }
    
    public Optional<Horario> encontrarHorarioParaMarcado(Empleado empleado, LocalDate fecha, LocalTime hora) {
        List<Horario> horariosDelDia = obtenerHorariosDelDia(empleado, fecha);
        
        return horariosDelDia.stream()
                .filter(horario -> horario.estaDentroDelHorario(hora))
                .findFirst();
    }
    
    private DiaSemana obtenerDiaSemana(LocalDate fecha) {
        switch (fecha.getDayOfWeek()) {
            case MONDAY: return DiaSemana.LUNES;
            case TUESDAY: return DiaSemana.MARTES;
            case WEDNESDAY: return DiaSemana.MIERCOLES;
            case THURSDAY: return DiaSemana.JUEVES;
            case FRIDAY: return DiaSemana.VIERNES;
            case SATURDAY: return DiaSemana.SABADO;
            default: throw new IllegalArgumentException("Día no válido");
        }
    }
    // Método de conversión
    private HorarioResponseDTO convertirAResponseDTO(Horario horario) {
        HorarioResponseDTO dto = new HorarioResponseDTO();
        dto.setIdHorario(horario.getIdHorario());
        dto.setDiaSemana(horario.getDiaSemana());
        dto.setHoraEntrada(horario.getHoraEntrada());
        dto.setHoraSalida(horario.getHoraSalida());
        dto.setToleranciaMinutos(horario.getToleranciaMinutos());
        dto.setNombreEmpleado(horario.getEmpleado().getNombre() + " " + horario.getEmpleado().getApellido());
        return dto;
    }
}