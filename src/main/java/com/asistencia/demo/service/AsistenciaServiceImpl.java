package com.asistencia.demo.service;

import com.asistencia.demo.model.Asistencia;
import com.asistencia.demo.model.Empleado;
import com.asistencia.demo.model.Horario;
import com.asistencia.demo.model.Imagen;
import com.asistencia.demo.dto.asistencia.*;
import com.asistencia.demo.dto.horario.HorarioResumenDTO;
import com.asistencia.demo.dto.ubicacion.ValidacionUbicacionRequestDTO;
import com.asistencia.demo.dto.ubicacion.ValidacionUbicacionResponseDTO;
import com.asistencia.demo.model.Administrador;
import com.asistencia.demo.model.Ubicacion;
import com.asistencia.demo.repository.AsistenciaRepository;
import com.asistencia.demo.repository.EmpleadoRepository;
import com.asistencia.demo.repository.ImagenRepository;
import com.asistencia.demo.repository.AdministradorRepository;
import com.asistencia.demo.repository.UbicacionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.Set;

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
    @Autowired
    private ImagenRepository imagenRepository;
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

    // ========== MARCADO AUTOMÁTICO (NUEVO) ==========
    
    @Override
    public AsistenciaRegistroResponseDTO marcarAsistencia(AsistenciaMarcadoRequestDTO request) {
        // Validar datos del request
        if (!request.esValido()) {
            return AsistenciaRegistroResponseDTO.error("Datos incompletos para el marcado de asistencia");
        }
        //obtener imagen
        Imagen imagen = imagenRepository.findById(request.getIdImagen())
                .orElseThrow(() -> new RuntimeException("Imagen no encontrada con ID: " + request.getIdImagen()));
        Integer idEmpleado= imagen.getEmpleado().getIdUsuario();
        if(idEmpleado==null){
            System.err.println("la imagen no tiene empleado");
        }
        // 1. Obtener empleado
        Empleado empleado = empleadoRepository.findById(idEmpleado)
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado con ID: " + idEmpleado));
        
        // 2. Determinar fecha y hora del marcado
        LocalDateTime fechaHoraMarcado = request.tieneFechaHoraMarcado() ? 
                request.getFechaHoraMarcado() : LocalDateTime.now();
        LocalDate fecha = fechaHoraMarcado.toLocalDate();
        LocalTime hora = fechaHoraMarcado.toLocalTime();
        
        // 3. Validar ubicación geográfica
        Ubicacion idUbi=empleado.getUbicacion();
        ValidacionUbicacionResponseDTO validacionUbicacion = validarUbicacionMarcado(request, idUbi);
        if (!validacionUbicacion.getEsValida()) {
            AsistenciaRegistroResponseDTO response = AsistenciaRegistroResponseDTO.error(
                "Ubicación inválida: " + validacionUbicacion.getMensaje()
            );
            response.agregarAdvertencia("Distancia: " + String.format("%.2f", validacionUbicacion.getDistanciaMetros()) + " metros");
            response.agregarAdvertencia("Radio permitido: " + validacionUbicacion.getRadioPermitido() + " metros");
            return response;
        }
        
        Ubicacion ubicacion = ubicacionRepository.findById(
            request.tieneUbicacionEspecificada() ? 
            request.getIdUbicacion() : 
            validacionUbicacion.getUbicacion().getIdUbicacion()
        ).orElseThrow(() -> new RuntimeException("Ubicación no encontrada"));
        
        // 4. Buscar horarios del día
        List<Horario> horariosDelDia = horarioService.obtenerHorariosDelDia(empleado, fecha);
        if (horariosDelDia.isEmpty()) {
            return AsistenciaRegistroResponseDTO.error(
                "No tiene horarios asignados para " + fecha.getDayOfWeek()
            );
        }
        
        // 5. Buscar horario que corresponda a la hora actual
        Optional<Horario> horarioOpt = horarioService.encontrarHorarioParaMarcado(empleado, fecha, hora);
        if (horarioOpt.isEmpty()) {
            return AsistenciaRegistroResponseDTO.error(
                "La hora " + hora + " no corresponde a ningún horario asignado"
            );
        }
        Horario horario = horarioOpt.get();
        
        // 6. Verificar si ya existe asistencia del día
        Optional<Asistencia> asistenciaExistenteOpt = asistenciaRepository
                .findByEmpleadoAndFechaAsistencia(empleado, fecha)
                .stream()
                .findFirst();
        
        // 7. Determinar automáticamente si es ENTRADA o SALIDA
        if (asistenciaExistenteOpt.isEmpty()) {
            // NO HAY ASISTENCIA -> ES ENTRADA
            return registrarEntradaAutomatica(empleado, fecha, hora, ubicacion, horario);
        } else {
            Asistencia asistenciaExistente = asistenciaExistenteOpt.get();
            
            // YA HAY ASISTENCIA -> Verificar si ya marcó salida
            if (asistenciaExistente.getHoraSalidaMarcada() != null) {
                // YA MARCÓ ENTRADA Y SALIDA -> ERROR
                return AsistenciaRegistroResponseDTO.error(
                    "Ya tiene registrada la entrada y salida para el día de hoy"
                );
            } else {
                // TIENE ENTRADA PERO NO SALIDA -> ES SALIDA
                return registrarSalidaAutomatica(asistenciaExistente, hora, ubicacion);
            }
        }
    }
    
    // ========== MÉTODOS AUXILIARES PARA MARCADO AUTOMÁTICO ==========
    
    private AsistenciaRegistroResponseDTO registrarEntradaAutomatica(
            Empleado empleado, 
            LocalDate fecha, 
            LocalTime hora, 
            Ubicacion ubicacion, 
            Horario horario) {
        
        // Determinar estado (PUNTUAL/TARDANZA)
        String estado = horario.esPuntual(hora) ? "PUNTUAL" : "TARDANZA";
        
        // Crear asistencia
        Asistencia asistencia = new Asistencia(fecha, hora, empleado, ubicacion, horario);
        asistencia.setEstado(estado);
        asistencia.setCreationDate(LocalDateTime.now());
        asistencia.setTipoMarcado("ENTRADA");
        
        // Guardar
        Asistencia savedAsistencia = asistenciaRepository.save(asistencia);
        
        // Crear respuesta
        AsistenciaRegistroResponseDTO response = AsistenciaRegistroResponseDTO.entradaExitosa(
            savedAsistencia.getIdAsistencia(),
            fecha,
            hora,
            empleado.getNombre() + " " + empleado.getApellido(),
            estado
        );
        
        response.setUbicacionNombre(ubicacion.getNombre());
        response.setHorarioAplicado(convertirHorarioAResumen(horario));
        
        // Agregar advertencia si llegó tarde
        if ("TARDANZA".equals(estado)) {
            long minutosRetraso = java.time.Duration.between(
                horario.getHoraEntrada().plusMinutes(horario.getToleranciaMinutos()), 
                hora
            ).toMinutes();
            response.agregarAdvertencia("Llegó " + minutosRetraso + " minutos tarde");
        }
        
        return response;
    }
    
    private AsistenciaRegistroResponseDTO registrarSalidaAutomatica(
            Asistencia asistenciaExistente, 
            LocalTime horaSalida, 
            Ubicacion ubicacion) {
        
        // Marcar salida
        asistenciaExistente.marcarSalida(horaSalida);
        asistenciaExistente.setUbicacion(ubicacion); // Actualizar ubicación de salida
        
        // Si el estado era PUNTUAL y sigue así, actualizar a COMPLETO
        if ("PUNTUAL".equals(asistenciaExistente.getEstado())) {
            asistenciaExistente.setEstado("COMPLETO");
        }
        
        // Guardar
        Asistencia savedAsistencia = asistenciaRepository.save(asistenciaExistente);
        
        // Crear respuesta
        AsistenciaRegistroResponseDTO response = AsistenciaRegistroResponseDTO.salidaExitosa(
            savedAsistencia.getIdAsistencia(),
            savedAsistencia.getFechaAsistencia(),
            horaSalida,
            savedAsistencia.getEmpleado().getNombre() + " " + savedAsistencia.getEmpleado().getApellido()
        );
        
        response.setHoraEntradaMarcada(savedAsistencia.getHoraEntradaMarcada());
        response.setHoraSalidaMarcada(horaSalida);
        response.setUbicacionNombre(ubicacion.getNombre());
        response.setEstadoAsistencia(savedAsistencia.getEstado());
        
        // Calcular duración de jornada
        String duracion = calcularDuracionJornada(savedAsistencia);
        response.agregarAdvertencia("Duración de jornada: " + duracion);
        
        return response;
    }
    
    private ValidacionUbicacionResponseDTO validarUbicacionMarcado(AsistenciaMarcadoRequestDTO request,Ubicacion ubi) {
        Integer idUbicacion = request.getIdUbicacion();
        
        // Si no especificó ubicación, buscar la más cercana (opcional)
        if (idUbicacion == null) {
            // Aquí podrías implementar lógica para encontrar la ubicación más cercana
            // Por ahora lanzamos error
            if(ubi==null){
                throw new RuntimeException("Debe especificar una ubicación");
            }else{
                //request.setIdUbicacion(ubi.getIdUbicacion());
                idUbicacion=ubi.getIdUbicacion();
            }
        }
        ValidacionUbicacionRequestDTO validacionRequest = new ValidacionUbicacionRequestDTO(
            request.getLatitud(),
            request.getLongitud(),
            idUbicacion
        );
        
        return ubicacionService.validarUbicacionParaAsistencia(validacionRequest);
    }

    // ========== MARCADO MANUAL (MANTENER PARA CASOS ESPECIALES) ==========
    
    @Override
    public AsistenciaRegistroResponseDTO registrarEntradaManual(AsistenciaEntradaRequestDTO request) {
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
        return convertToRegistroResponseDTO(savedAsistencia, "Entrada registrada manualmente");
    }

    @Override
    public AsistenciaRegistroResponseDTO registrarSalidaManual(AsistenciaSalidaRequestDTO request) {
        Empleado empleado = empleadoRepository.findById(request.getIdEmpleado())
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
        
        // Buscar asistencia de entrada del día
        Optional<Asistencia> asistenciaEntrada = asistenciaRepository
                .findByEmpleadoAndFechaAsistencia(empleado, request.getFechaAsistencia())
                .stream()
                .filter(a -> "ENTRADA".equals(a.getTipoMarcado()) || a.getHoraEntradaMarcada() != null)
                .findFirst();
        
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
            // Crear nueva asistencia solo de salida (caso especial - PERMITIDO)
            Ubicacion ubicacion = ubicacionRepository.findById(request.getIdUbicacion())
                    .orElseThrow(() -> new RuntimeException("Ubicación no encontrada"));
            
            asistencia = new Asistencia();
            asistencia.setFechaAsistencia(request.getFechaAsistencia());
            asistencia.setHoraSalidaMarcada(request.getHoraSalida());
            asistencia.setTipoMarcado("SALIDA_SIN_ENTRADA");
            asistencia.setEmpleado(empleado);
            asistencia.setUbicacion(ubicacion);
            asistencia.setEstado("INCOMPLETO");
            asistencia.agregarObservacion("Salida marcada sin registro de entrada");
        }
        
        Asistencia savedAsistencia = asistenciaRepository.save(asistencia);
        return convertToRegistroResponseDTO(savedAsistencia, "Salida registrada manualmente");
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

    @Override
    public void crearAsistenciasAusentesDelDia(LocalDate fecha) {
        // Obtener día de la semana
        //DiaSemana diaSemana = DiaSemana.valueOf(fecha.getDayOfWeek().name());
        
        // Obtener todos los empleados activos
        List<Empleado> empleadosActivos = empleadoRepository.findByActivoTrue();
        
        int ausentesCreados = 0;
        
        for (Empleado empleado : empleadosActivos) {
            try {
                // Obtener horarios del empleado para este día
                List<Horario> horariosDelDia = horarioService.obtenerHorariosDelDia(empleado, fecha);
                
                // Si no tiene horarios para este día, saltar
                if (horariosDelDia.isEmpty()) {
                    continue;
                }
                
                // Verificar si ya existe asistencia para este empleado en esta fecha
                List<Asistencia> asistenciasExistentes = asistenciaRepository
                        .findByEmpleadoAndFechaAsistencia(empleado, fecha);
                
                // Si ya tiene la misma cantidad de asistencias y horarios, saltar
                if (asistenciasExistentes.size()==horariosDelDia.size()) {
                    continue;
                }
                // Crear un Set con los IDs de horarios que YA tienen asistencia
                Set<Integer> horariosConAsistencia = asistenciasExistentes.stream()
                        .filter(a -> a.getHorario() != null)
                        .map(a -> a.getHorario().getIdHorario())
                        .collect(Collectors.toSet());
                // RECORRER CADA HORARIO y verificar si tiene asistencia
            for (Horario horario : horariosDelDia) {
                // Si este horario YA tiene asistencia, saltar
                if (horariosConAsistencia.contains(horario.getIdHorario())) {
                    continue;
                }
                
                // CREAR ASISTENCIA AUSENTE para este horario específico
                Asistencia asistenciaAusente = new Asistencia();
                asistenciaAusente.setFechaAsistencia(fecha);
                asistenciaAusente.setEmpleado(empleado);
                asistenciaAusente.setHorario(horario); // Asociar al horario específico
                asistenciaAusente.setEstado("AUSENTE");
                asistenciaAusente.setTipoMarcado("AUSENTE");
                asistenciaAusente.setObservaciones(String.format(
                    "Ausencia automática: No marcó asistencia para horario %s - %s",
                    horario.getHoraEntrada(),
                    horario.getHoraSalida()
                ));
                // No se establece ubicación porque no marcó
                
                asistenciaRepository.save(asistenciaAusente);
                ausentesCreados++;
            }
                
            } catch (Exception e) {
                System.err.println("Error al procesar ausencia para empleado " + 
                                empleado.getIdUsuario() + ": " + e.getMessage());
            }
        }
        
        System.out.println("Se crearon " + ausentesCreados + " asistencias ausentes para la fecha: " + fecha);
    }

    @Override
    public void procesarAsistenciasAusentesDelDiaAnterior() {
        LocalDate ayer = LocalDate.now().minusDays(1);
        crearAsistenciasAusentesDelDia(ayer);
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
    
    @Override
    @Transactional(readOnly = true)
    public boolean yaMarcoEntradaHoy(Integer idEmpleado, LocalDate fecha) {
        Empleado empleado = empleadoRepository.findById(idEmpleado)
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
                
        return asistenciaRepository.findByEmpleadoAndFechaAsistencia(empleado, fecha)
                .stream()
                .anyMatch(a -> a.getHoraEntradaMarcada() != null);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean yaMarcoSalidaHoy(Integer idEmpleado, LocalDate fecha) {
        Empleado empleado = empleadoRepository.findById(idEmpleado)
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
                
        return asistenciaRepository.findByEmpleadoAndFechaAsistencia(empleado, fecha)
                .stream()
                .anyMatch(a -> a.getHoraSalidaMarcada() != null);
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
    
    @Override
    @Transactional(readOnly = true)
    public List<AsistenciaResumenDTO> encontrarAsistenciasIncompletas(LocalDate startDate, LocalDate endDate) {
        return asistenciaRepository.findByFechaAsistenciaBetween(startDate, endDate)
                .stream()
                .filter(a -> a.getHoraSalidaMarcada() == null || a.getHoraEntradaMarcada() == null)
                .map(this::convertToResumenDTO)
                .collect(Collectors.toList());
    }

    // ========== MÉTODOS DE CONVERSIÓN PRIVADOS ==========
    
    private AsistenciaResponseDTO convertToResponseDTO(Asistencia asistencia) {
        AsistenciaResponseDTO dto = new AsistenciaResponseDTO();
        dto.setIdAsistencia(asistencia.getIdAsistencia());
        dto.setFechaAsistencia(asistencia.getFechaAsistencia());
        dto.setHoraEntradaMarcada(asistencia.getHoraEntradaMarcada());
        dto.setHoraSalidaMarcada(asistencia.getHoraSalidaMarcada());
        dto.setTipoMarcado(asistencia.getTipoMarcado());
        dto.setEstado(asistencia.getEstado());
        dto.setObservaciones(asistencia.getObservaciones());
        dto.setIdEmpleado(asistencia.getEmpleado().getIdUsuario());
        dto.setCreationDate(asistencia.getCreationDate());
        return dto;
    }

    private AsistenciaRegistroResponseDTO convertToRegistroResponseDTO(Asistencia asistencia, String mensaje) {
        AsistenciaRegistroResponseDTO dto = new AsistenciaRegistroResponseDTO();
        dto.setIdAsistencia(asistencia.getIdAsistencia());
        dto.setTipoMarcado(asistencia.getTipoMarcado());
        dto.setEstadoAsistencia(asistencia.getEstado());
        dto.setFecha(asistencia.getFechaAsistencia());
        dto.setHoraMarcada(asistencia.getHoraEntradaMarcada() != null ? 
                asistencia.getHoraEntradaMarcada() : asistencia.getHoraSalidaMarcada());
        dto.setHoraEntradaMarcada(asistencia.getHoraEntradaMarcada());
        dto.setHoraSalidaMarcada(asistencia.getHoraSalidaMarcada());
        dto.setMensaje(mensaje);
        dto.setExitoso(true);
        dto.setNombreEmpleado(asistencia.getEmpleado().getNombre() + " " + asistencia.getEmpleado().getApellido());
        dto.setUbicacionNombre(asistencia.getUbicacion().getNombre());
        
/*         if (asistencia.getHorario() != null) {
            dto.setHorarioAplicado(convertirHorarioAResumen(asistencia.getHorario()));
        } */
        
        return dto;
    }

    private AsistenciaResumenDTO convertToResumenDTO(Asistencia asistencia) {
        AsistenciaResumenDTO dto = new AsistenciaResumenDTO();
        dto.setIdAsistencia(asistencia.getIdAsistencia());
        dto.setFechaAsistencia(asistencia.getFechaAsistencia());
        dto.setHoraEntradaMarcada(asistencia.getHoraEntradaMarcada());
        dto.setHoraSalidaMarcada(asistencia.getHoraSalidaMarcada());
        dto.setEstado(asistencia.getEstado());
        dto.setNombreEmpleado(asistencia.getEmpleado().getNombre() + " " + asistencia.getEmpleado().getApellido());
        return dto;
    }
    
    private HorarioResumenDTO convertirHorarioAResumen(Horario horario) {
        return new HorarioResumenDTO(
            horario.getIdHorario(),
            horario.getDiaSemana(),
            horario.getHoraEntrada(),
            horario.getHoraSalida(),
            horario.getToleranciaMinutos()
        );
    }

    // ========== MÉTODOS PRIVADOS DE APOYO ==========
    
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

    // ========== MÉTODOS PARA USO INTERNO ==========
    
    @Override
    @Transactional(readOnly = true)
    public Asistencia findEntityById(Integer id) {
        return asistenciaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Asistencia no encontrada con ID: " + id));
    }
}