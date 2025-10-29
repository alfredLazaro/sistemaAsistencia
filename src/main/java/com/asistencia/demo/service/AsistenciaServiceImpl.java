package com.asistencia.demo.service;

import com.asistencia.demo.model.Asistencia;
import com.asistencia.demo.model.Empleado;
import com.asistencia.demo.model.Horario;
import com.asistencia.demo.dto.asistencia.AsistenciaEntradaRequestDTO;
import com.asistencia.demo.dto.asistencia.AsistenciaRequestDTO;
import com.asistencia.demo.dto.ubicacion.UbicacionResponseDTO;
import com.asistencia.demo.dto.ubicacion.ValidacionUbicacionRequestDTO;
import com.asistencia.demo.dto.ubicacion.ValidacionUbicacionResponseDTO;
import com.asistencia.demo.model.Administrador;
import com.asistencia.demo.model.Ubicacion;
import com.asistencia.demo.repository.AsistenciaRepository;
import com.asistencia.demo.repository.EmpleadoRepository;
import com.asistencia.demo.repository.AdministradorRepository;
import com.asistencia.demo.repository.UbicacionRepository;
import com.asistencia.demo.service.AsistenciaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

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
    @Override
    @Transactional(readOnly = true)
    public List<Asistencia> findAll() {
        return asistenciaRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Asistencia> findById(Integer id) {
        return asistenciaRepository.findById(id);
    }

    @Override
    public Asistencia save(Asistencia asistencia) {
        return asistenciaRepository.save(asistencia);
    }

    @Override
    public void deleteById(Integer id) {
        asistenciaRepository.deleteById(id);
    }

    @Override
    public Asistencia registrarEntrada(AsistenciaEntradaRequestDTO request) {
        Empleado empleado = empleadoRepository.findById(request.getIdEmpleado())
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
        
        // 1. Encontrar el horario correspondiente
        Horario horario = horarioService.encontrarHorarioParaMarcado(
            empleado, 
            request.getFechaAsistencia(), 
            request.getHoraEntrada()
        ).orElseThrow(() -> new RuntimeException("No hay horario asignado para esta hora"));
        
        ValidacionUbicacionRequestDTO ubiDto= new ValidacionUbicacionRequestDTO(
            request.getLatitudUsuario(), 
            request.getLongitudUsuario(),request.getIdUbicacion());
        ValidacionUbicacionResponseDTO ubicRes = ubicacionService.validarUbicacionParaAsistencia(ubiDto);
        Ubicacion ubicacion= new Ubicacion();
        ubicacion.setLatitud(request.getLatitudUsuario());
        ubicacion.setLongitud(request.getLongitudUsuario());
        if(ubicRes.getEsValida()){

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
        
        return asistenciaRepository.save(asistencia);
    }

    @Override
    public Asistencia registrarSalida(Empleado empleado, LocalDate fecha, LocalTime horaSalida, Integer idUbicacion) {
        // Buscar asistencia de entrada del día
        Optional<Asistencia> asistenciaEntrada = asistenciaRepository
                .findByEmpleadoAndFechaAsistenciaAndTipoMarcado(empleado, fecha, "ENTRADA");
        
        if (asistenciaEntrada.isPresent()) {
            // Actualizar la asistencia existente con la salida
            Asistencia asistencia = asistenciaEntrada.get();
            asistencia.marcarSalida(horaSalida);
            
            // Obtener y actualizar ubicación si es diferente
            Ubicacion ubicacion = ubicacionRepository.findById(idUbicacion)
                    .orElseThrow(() -> new RuntimeException("Ubicación no encontrada"));
            asistencia.setUbicacion(ubicacion);
            
            return asistenciaRepository.save(asistencia);
        } else {
            // Crear nueva asistencia solo de salida (caso especial)
            Ubicacion ubicacion = ubicacionRepository.findById(idUbicacion)
                    .orElseThrow(() -> new RuntimeException("Ubicación no encontrada"));
            
            Asistencia asistencia = new Asistencia();
            asistencia.setFechaAsistencia(fecha);
            asistencia.setHoraSalidaMarcada(horaSalida);
            asistencia.setTipoMarcado("SALIDA");
            asistencia.setEmpleado(empleado);
            asistencia.setUbicacion(ubicacion);
            asistencia.setEstado("REGISTRADO");
            
            return asistenciaRepository.save(asistencia);
        }
    }

    @Override
    public Asistencia registrarAsistenciaCompleta(Empleado empleado, LocalDate fecha, LocalTime horaEntrada, 
                                                 LocalTime horaSalida, Integer idUbicacion) {
        // Verificar si ya existe asistencia para este día
        if (existeAsistenciaDelDia(empleado, fecha)) {
            throw new RuntimeException("Ya existe un registro de asistencia para este empleado en la fecha especificada");
        }
        
        Ubicacion ubicacion = ubicacionRepository.findById(idUbicacion)
                .orElseThrow(() -> new RuntimeException("Ubicación no encontrada"));
        
        Asistencia asistencia = new Asistencia(fecha, horaEntrada, horaSalida, empleado, ubicacion);
        asistencia.setEstado(determinarEstadoCompleto(horaEntrada, horaSalida));
        
        return asistenciaRepository.save(asistencia);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Asistencia> findByEmpleado(Empleado empleado) {
        return asistenciaRepository.findByEmpleado(empleado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Asistencia> findByEmpleadoAndFecha(Empleado empleado, LocalDate fecha) {
        return asistenciaRepository.findByEmpleadoAndFechaAsistencia(empleado, fecha);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Asistencia> findByFecha(LocalDate fecha) {
        return asistenciaRepository.findByFechaAsistencia(fecha);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Asistencia> findByRangoFechas(LocalDate startDate, LocalDate endDate) {
        return asistenciaRepository.findByFechaAsistenciaBetween(startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Asistencia> findByEmpleadoAndRangoFechas(Empleado empleado, LocalDate startDate, LocalDate endDate) {
        return asistenciaRepository.findByEmpleadoAndFechaAsistenciaBetween(empleado, startDate, endDate);
    }

    @Override
    public Asistencia actualizarEstado(Integer idAsistencia, String estado, String observaciones) {
        Asistencia asistencia = asistenciaRepository.findById(idAsistencia)
                .orElseThrow(() -> new RuntimeException("Asistencia no encontrada"));
        
        asistencia.setEstado(estado);
        if (observaciones != null && !observaciones.trim().isEmpty()) {
            asistencia.agregarObservacion(observaciones);
        }
        
        return asistenciaRepository.save(asistencia);
    }

    @Override
    public Asistencia agregarObservacion(Integer idAsistencia, String observacion) {
        Asistencia asistencia = asistenciaRepository.findById(idAsistencia)
                .orElseThrow(() -> new RuntimeException("Asistencia no encontrada"));
        
        asistencia.agregarObservacion(observacion);
        return asistenciaRepository.save(asistencia);
    }

    @Override
    public Asistencia asignarSupervisor(Integer idAsistencia, Integer idAdministrador) {
        Asistencia asistencia = asistenciaRepository.findById(idAsistencia)
                .orElseThrow(() -> new RuntimeException("Asistencia no encontrada"));
        
        Administrador administrador = administradorRepository.findById(idAdministrador)
                .orElseThrow(() -> new RuntimeException("Administrador no encontrado"));
        
        asistencia.setAdministradorSupervisor(administrador);
        return asistenciaRepository.save(asistencia);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existeAsistenciaDelDia(Empleado empleado, LocalDate fecha) {
        return !asistenciaRepository.findByEmpleadoAndFechaAsistencia(empleado, fecha).isEmpty();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Asistencia> obtenerAsistenciaDelDia(Empleado empleado, LocalDate fecha) {
        List<Asistencia> asistencias = asistenciaRepository.findByEmpleadoAndFechaAsistencia(empleado, fecha);
        return asistencias.isEmpty() ? Optional.empty() : Optional.of(asistencias.get(0));
    }

    @Override
    @Transactional(readOnly = true)
    public Long contarAsistenciasPorEmpleadoYRango(Empleado empleado, LocalDate startDate, LocalDate endDate) {
        return asistenciaRepository.countByEmpleadoAndFechaAsistenciaBetween(empleado, startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Asistencia> encontrarTardanzas(LocalDate fecha, LocalTime horaLimite) {
        return asistenciaRepository.findTardanzasByFecha(horaLimite, fecha);
    }

    // ========== MÉTODOS PRIVADOS DE APOYO ==========
    
    private String determinarEstadoEntrada(LocalTime horaEntrada) {
        LocalTime horaLimite = LocalTime.of(9, 0); // Ejemplo: límite a las 9:00 AM
        return horaEntrada.isAfter(horaLimite) ? "TARDANZA" : "PUNTUAL";
    }
    
    private String determinarEstadoCompleto(LocalTime horaEntrada, LocalTime horaSalida) {
        String estadoEntrada = determinarEstadoEntrada(horaEntrada);
        
        // Puedes agregar más lógica aquí para determinar el estado completo
        // Por ejemplo, verificar horas mínimas trabajadas, etc.
        
        return estadoEntrada; // Por simplicidad, retornamos el estado de entrada
    }
}