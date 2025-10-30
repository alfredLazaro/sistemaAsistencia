/* package com.asistencia.demo.service;

import com.asistencia.demo.model.Asistencia;
import com.asistencia.demo.model.Empleado;
import com.asistencia.demo.model.Horario;
import com.asistencia.demo.dto.asistencia.*;
import com.asistencia.demo.dto.ubicacion.ValidacionUbicacionRequestDTO;
import com.asistencia.demo.dto.ubicacion.ValidacionUbicacionResponseDTO;
import com.asistencia.demo.model.Administrador;
import com.asistencia.demo.model.Ubicacion;
import com.asistencia.demo.repository.AsistenciaRepository;
import com.asistencia.demo.repository.EmpleadoRepository;
import com.asistencia.demo.repository.AdministradorRepository;
import com.asistencia.demo.repository.UbicacionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class AsistenciaServiceImpl implements AsistenciaService {

    @Autowired
    private AsistenciaRepository asistenciaRepository;
    
    @Autowired
    private EmpleadoRepository empleadoRepository;
    
    @Autowired
    private UbicacionRepository ubicacionRepository;
    
    @Autowired
    private AdministradorRepository administradorRepository;
    
    @Autowired
    private HorarioService horarioService;
    
    @Autowired
    private UbicacionService ubicacionService;

    // ========== OPERACIONES CRUD BÁSICAS ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<AsistenciaResponseDTO> findAll() {
        return asistenciaRepository.findAll()
                .stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AsistenciaResponseDTO> findById(Integer id) {
        return asistenciaRepository.findById(id)
                .map(this::convertToResponseDTO);
    }

    @Override
    public AsistenciaResponseDTO save(Asistencia asistencia) {
        Asistencia savedAsistencia = asistenciaRepository.save(asistencia);
        return convertToResponseDTO(savedAsistencia);
    }

    @Override
    public void deleteById(Integer id) {
        asistenciaRepository.deleteById(id);
    }

    // ========== OPERACIONES ESPECÍFICAS DE NEGOCIO ==========
    
    @Override
    public AsistenciaRegistroResponseDTO registrarEntrada(AsistenciaEntradaRequestDTO request) {
        Empleado empleado = empleadoRepository.findById(request.getIdEmpleado())
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
        
        // 1. Encontrar el horario correspondiente
        Horario horario = horarioService.encontrarHorarioParaMarcado(
            empleado, 
            request.getFechaAsistencia(), 
            request.getHoraEntrada()
        ).orElseThrow(() -> new RuntimeException("No hay horario asignado para esta hora"));
        
        // 2. Validar ubicación
        ValidacionUbicacionRequestDTO ubiDto = new ValidacionUbicacionRequestDTO(
            request.getLatitudUsuario(), 
            request.getLongitudUsuario(), 
            request.getIdUbicacion()
        );
        ValidacionUbicacionResponseDTO ubicRes = ubicacionService.validarUbicacionParaAsistencia(ubiDto);
        
        Ubicacion ubicacion = ubicacionRepository.findById(request.getIdUbicacion())
                .orElseThrow(() -> new RuntimeException("Ubicación no encontrada"));
        
        if (!ubicRes.getEsValida()) {
            throw new RuntimeException("Ubicación no válida para el registro de asistencia");
        }

        // 3. Determinar estado (PUNTUAL/TARDANZA)
        String estado = horario.esPuntual(request.getHoraEntrada()) ? "PUNTUAL" : "TARDANZA";
        
        // 4. Crear asistencia
        Asistencia asistencia = new Asistencia(
            request.getFechaAsistencia(),
            request.getHoraEntrada(),
            empleado,
            ubicacion,
            horario
        );
        asistencia.setEstado(estado);
        
        Asistencia savedAsistencia = asistenciaRepository.save(asistencia);
        return convertToRegistroResponseDTO(savedAsistencia, "Entrada registrada exitosamente");
    }

    @Override
    public AsistenciaRegistroResponseDTO registrarSalida(AsistenciaSalidaRequestDTO request) {
        Empleado empleado = empleadoRepository.findById(request.getIdEmpleado())
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
        
        // Buscar asistencia de entrada del día
        Optional<Asistencia> asistenciaEntrada = asistenciaRepository
                .findByEmpleadoAndFechaAsistenciaAndTipoMarcado(empleado, request.getFechaAsistencia(), "ENTRADA");
        
        Asistencia asistencia;
        
        if (asistenciaEntrada.isPresent()) {
            // Actualizar la asistencia existente con la salida
            asistencia = asistenciaEntrada.get();
            asistencia.marcarSalida(request.getHoraSalida());
            
            // Obtener y actualizar ubicación si es diferente
            Ubicacion ubicacion = ubicacionRepository.findById(request.getIdUbicacion())
                    .orElseThrow(() -> new RuntimeException("Ubicación no encontrada"));
            asistencia.setUbicacion(ubicacion);
            
        } else {
            // Crear nueva asistencia solo de salida (caso especial)
            Ubicacion ubicacion = ubicacionRepository.findById(request.getIdUbicacion())
                    .orElseThrow(() -> new RuntimeException("Ubicación no encontrada"));
            
            asistencia = new Asistencia();
            asistencia.setFechaAsistencia(request.getFechaAsistencia());
            asistencia.setHoraSalidaMarcada(request.getHoraSalida());
            asistencia.setTipoMarcado("SALIDA");
            asistencia.setEmpleado(empleado);
            asistencia.setUbicacion(ubicacion);
            asistencia.setEstado("REGISTRADO");
        }
        
        Asistencia savedAsistencia = asistenciaRepository.save(asistencia);
        return convertToRegistroResponseDTO(savedAsistencia, "Salida registrada exitosamente");
    }

 

    // ========== CONSULTAS ==========
    
    @Override
    @Transactional(readOnly = true)
    public List<AsistenciaResponseDTO> findByEmpleado(Integer idEmpleado) {
        Empleado empleado = empleadoRepository.findById(idEmpleado)
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
                
        return asistenciaRepository.findByEmpleado(empleado)
                .stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AsistenciaResponseDTO> findByEmpleadoAndFecha(Integer idEmpleado, LocalDate fecha) {
        Empleado empleado = empleadoRepository.findById(idEmpleado)
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
                
        return asistenciaRepository.findByEmpleadoAndFechaAsistencia(empleado, fecha)
                .stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AsistenciaResponseDTO> findByFecha(LocalDate fecha) {
        return asistenciaRepository.findByFechaAsistencia(fecha)
                .stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AsistenciaResponseDTO> findByRangoFechas(LocalDate startDate, LocalDate endDate) {
        return asistenciaRepository.findByFechaAsistenciaBetween(startDate, endDate)
                .stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AsistenciaResumenDTO> findByEmpleadoAndRangoFechas(Integer idEmpleado, LocalDate startDate, LocalDate endDate) {
        Empleado empleado = empleadoRepository.findById(idEmpleado)
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
                
        return asistenciaRepository.findByEmpleadoAndFechaAsistenciaBetween(empleado, startDate, endDate)
                .stream()
                .map(this::convertToResumenDTO)
                .collect(Collectors.toList());
    }

    // ========== OPERACIONES DE ACTUALIZACIÓN ==========
    
    @Override
    public AsistenciaResponseDTO actualizarEstado(Integer idAsistencia, String estado, String observaciones) {
        Asistencia asistencia = asistenciaRepository.findById(idAsistencia)
                .orElseThrow(() -> new RuntimeException("Asistencia no encontrada"));
        
        asistencia.setEstado(estado);
        if (observaciones != null && !observaciones.trim().isEmpty()) {
            asistencia.agregarObservacion(observaciones);
        }
        
        Asistencia updatedAsistencia = asistenciaRepository.save(asistencia);
        return convertToResponseDTO(updatedAsistencia);
    }

    @Override
    public AsistenciaResponseDTO agregarObservacion(Integer idAsistencia, String observacion) {
        Asistencia asistencia = asistenciaRepository.findById(idAsistencia)
                .orElseThrow(() -> new RuntimeException("Asistencia no encontrada"));
        
        asistencia.agregarObservacion(observacion);
        Asistencia updatedAsistencia = asistenciaRepository.save(asistencia);
        return convertToResponseDTO(updatedAsistencia);
    }

    @Override
    public AsistenciaResponseDTO asignarSupervisor(Integer idAsistencia, Integer idAdministrador) {
        Asistencia asistencia = asistenciaRepository.findById(idAsistencia)
                .orElseThrow(() -> new RuntimeException("Asistencia no encontrada"));
        
        Administrador administrador = administradorRepository.findById(idAdministrador)
                .orElseThrow(() -> new RuntimeException("Administrador no encontrado"));
        
        asistencia.setAdministradorSupervisor(administrador);
        Asistencia updatedAsistencia = asistenciaRepository.save(asistencia);
        return convertToResponseDTO(updatedAsistencia);
    }

    // ========== VALIDACIONES Y VERIFICACIONES ==========
    
    @Override
    @Transactional(readOnly = true)
    public boolean existeAsistenciaDelDia(Integer idEmpleado, LocalDate fecha) {
        Empleado empleado = empleadoRepository.findById(idEmpleado)
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
                
        return !asistenciaRepository.findByEmpleadoAndFechaAsistencia(empleado, fecha).isEmpty();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AsistenciaResponseDTO> obtenerAsistenciaDelDia(Integer idEmpleado, LocalDate fecha) {
        Empleado empleado = empleadoRepository.findById(idEmpleado)
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
                
        List<Asistencia> asistencias = asistenciaRepository.findByEmpleadoAndFechaAsistencia(empleado, fecha);
        return asistencias.isEmpty() ? 
                Optional.empty() : 
                Optional.of(convertToResponseDTO(asistencias.get(0)));
    }

    // ========== REPORTES Y ESTADÍSTICAS ==========
    
    @Override
    @Transactional(readOnly = true)
    public Long contarAsistenciasPorEmpleadoYRango(Integer idEmpleado, LocalDate startDate, LocalDate endDate) {
        Empleado empleado = empleadoRepository.findById(idEmpleado)
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
                
        return asistenciaRepository.countByEmpleadoAndFechaAsistenciaBetween(empleado, startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AsistenciaResumenDTO> encontrarTardanzas(LocalDate fecha, LocalTime horaLimite) {
        return asistenciaRepository.findTardanzasByFecha(horaLimite, fecha)
                .stream()
                .map(this::convertToResumenDTO)
                .collect(Collectors.toList());
    }

    // ========== MÉTODOS DE CONVERSIÓN PRIVADOS ==========
    
    private AsistenciaResponseDTO convertToResponseDTO(Asistencia asistencia) {
        return AsistenciaResponseDTO.builder()
                .id(asistencia.getIdAsistencia())
                .fechaAsistencia(asistencia.getFechaAsistencia())
                .horaEntradaMarcada(asistencia.getHoraEntradaMarcada())
                .horaSalidaMarcada(asistencia.getHoraSalidaMarcada())
                .tipoMarcado(asistencia.getTipoMarcado())
                .estado(asistencia.getEstado())
                .observaciones(asistencia.getObservaciones())
                .idEmpleado(asistencia.getEmpleado().getIdUsuario())
                .nombreEmpleado(asistencia.getEmpleado().getNombre()+" "+asistencia.getEmpleado().getApellido())
                .idUbicacion(asistencia.getUbicacion().getId())
                .nombreUbicacion(asistencia.getUbicacion().getNombre())
                .idHorario(asistencia.getHorarios() != null ? asistencia.getHorarios().getId() : null)
                .idAdministradorSupervisor(asistencia.getAdministradorSupervisor() != null ? 
                        asistencia.getAdministradorSupervisor().getIdUsuario() : null)
                .build();
    }

    private AsistenciaRegistroResponseDTO convertToRegistroResponseDTO(Asistencia asistencia, String mensaje) {
        return AsistenciaRegistroResponseDTO.builder()
                .id(asistencia.getIdAsistencia())
                .fechaAsistencia(asistencia.getFechaAsistencia())
                .horaEntradaMarcada(asistencia.getHoraEntradaMarcada())
                .horaSalidaMarcada(asistencia.getHoraSalidaMarcada())
                .tipoMarcado(asistencia.getTipoMarcado())
                .estado(asistencia.getEstado())
                .idEmpleado(asistencia.getEmpleado().getIdUsuario())
                .nombreEmpleado(asistencia.getEmpleado().getNombreCompleto())
                .mensaje(mensaje)
                .fechaRegistro(LocalDate.now())
                .horaRegistro(LocalTime.now())
                .build();
    }

    private AsistenciaResumenDTO convertToResumenDTO(Asistencia asistencia) {
        return AsistenciaResumenDTO.builder()
                .id(asistencia.getIdAsistencia())
                .fechaAsistencia(asistencia.getFechaAsistencia())
                .horaEntradaMarcada(asistencia.getHoraEntradaMarcada())
                .horaSalidaMarcada(asistencia.getHoraSalidaMarcada())
                .estado(asistencia.getEstado())
                .idEmpleado(asistencia.getEmpleado().getIdUsuario())
                .nombreEmpleado(asistencia.getEmpleado().getNombreCompleto())
                .duracionJornada(calcularDuracionJornada(asistencia))
                .build();
    }

    // ========== MÉTODOS PRIVADOS DE APOYO ==========
    
    private String determinarEstadoEntrada(LocalTime horaEntrada) {
        LocalTime horaLimite = LocalTime.of(9, 0); // Ejemplo: límite a las 9:00 AM
        return horaEntrada.isAfter(horaLimite) ? "TARDANZA" : "PUNTUAL";
    }
    
    private String determinarEstadoCompleto(LocalTime horaEntrada, LocalTime horaSalida) {
        String estadoEntrada = determinarEstadoEntrada(horaEntrada);
        // Puedes agregar más lógica aquí para determinar el estado completo
        return estadoEntrada; // Por simplicidad, retornamos el estado de entrada
    }

    private String calcularDuracionJornada(Asistencia asistencia) {
        if (asistencia.getHoraEntradaMarcada() != null && asistencia.getHoraSalidaMarcada() != null) {
            long minutos = java.time.Duration.between(
                asistencia.getHoraEntradaMarcada(), 
                asistencia.getHoraSalidaMarcada()
            ).toMinutes();
            
            long horas = minutos / 60;
            long minRestantes = minutos % 60;
            return String.format("%02d:%02d", horas, minRestantes);
        }
        return "00:00";
    }

    // ========== MÉTODOS PARA USO INTERNO (si necesitas la entidad) ==========
    
    @Transactional(readOnly = true)
    public Asistencia findEntityById(Integer id) {
        return asistenciaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Asistencia no encontrada con ID: " + id));
    }

    @Transactional(readOnly = true)
    public List<Asistencia> findEntitiesByEmpleado(Empleado empleado) {
        return asistenciaRepository.findByEmpleado(empleado);
    }
} */
 /*   @Override
    public AsistenciaRegistroResponseDTO registrarAsistenciaCompleta(AsistenciaCompletaRequestDTO request) {
        Empleado empleado = empleadoRepository.findById(request.getIdEmpleado())
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
        
        // Verificar si ya existe asistencia para este día
        if (existeAsistenciaDelDia(request.getIdEmpleado(), request.getFecha())) {
            throw new RuntimeException("Ya existe un registro de asistencia para este empleado en la fecha especificada");
        }
        
        Ubicacion ubicacion = ubicacionRepository.findById(request.getIdUbicacion())
                .orElseThrow(() -> new RuntimeException("Ubicación no encontrada"));
        
        Asistencia asistencia = new Asistencia(
            request.getFecha(), 
            request.getHoraEntrada(), 
            request.getHoraSalida(), 
            empleado, 
            ubicacion
        );
        asistencia.setEstado(determinarEstadoCompleto(request.getHoraEntrada(), request.getHoraSalida()));
        
        Asistencia savedAsistencia = asistenciaRepository.save(asistencia);
        return convertToRegistroResponseDTO(savedAsistencia, "Asistencia completa registrada exitosamente");
    } */