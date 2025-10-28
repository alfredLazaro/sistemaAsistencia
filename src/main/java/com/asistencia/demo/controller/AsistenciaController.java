package com.asistencia.demo.controller;

import com.asistencia.demo.dto.asistencia.AsistenciaEntradaRequestDTO;
import com.asistencia.demo.dto.asistencia.AsistenciaRequestDTO;
import com.asistencia.demo.dto.asistencia.AsistenciaSalidaRequestDTO;
import com.asistencia.demo.model.Asistencia;
import com.asistencia.demo.model.Empleado;
import com.asistencia.demo.service.AsistenciaService;
import com.asistencia.demo.service.EmpleadoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/asistencias")
@CrossOrigin(origins = "*")
@Tag(
    name = "Asistencia",
    description = "Operaciones para el registro y consulta de asistencias de empleados"
)
public class AsistenciaController {

    @Autowired
    private AsistenciaService asistenciaService;
    
    @Autowired
    private EmpleadoService empleadoService;
    @Operation(
        summary = "Registrar entrada de empleado",
        description = "Registra la hora de entrada de un empleado en una ubicación específica\n\n**Autor:** Alfredo Lazaro"
    )
    @PostMapping("/entrada")
    public ResponseEntity<Asistencia> registrarEntrada(
        @RequestBody AsistenciaEntradaRequestDTO request) {
        Empleado empleado = empleadoService.findById(request.getIdEmpleado());
        
        Asistencia asistencia = asistenciaService.registrarEntrada(
            empleado, 
            request.getFechaAsistencia(), 
            request.getHoraEntrada(), 
            request.getIdUbicacion()
        );
        
        return ResponseEntity.ok(asistencia);
    }

    @Operation(
        summary = "Registrar salida de empleado",
        description = "Registra la hora de salida de un empleado en una ubicación específica\n\n**Autor:** Alfredo Lazaro"
    )
    @PostMapping("/salida")
    public ResponseEntity<Asistencia> registrarSalida(
        @RequestBody AsistenciaSalidaRequestDTO request) {
        Empleado empleado = empleadoService.findById(request.getIdEmpleado());
        
        Asistencia asistencia = asistenciaService.registrarSalida(
            empleado, 
            request.getFechaAsistencia(), 
            request.getHoraSalida(), 
            request.getIdUbicacion()
        );
        
        return ResponseEntity.ok(asistencia);
    }
    @Operation(
        summary = "Obtener asistencias por empleado",
        description = "Retorna todas las asistencias registradas para un empleado específico\n\n**Autor:** Alfredo Lazaro"  
    )
    @GetMapping("/empleado/{idEmpleado}")
    public ResponseEntity<List<Asistencia>> obtenerAsistenciasPorEmpleado(@PathVariable Integer idEmpleado) {
        Empleado empleado = empleadoService.findById(idEmpleado);
        
        List<Asistencia> asistencias = asistenciaService.findByEmpleado(empleado);
        return ResponseEntity.ok(asistencias);
    }
    @Operation(
        summary = "Obtener asistencias por fecha",
        description = "Retorna todas las asistencias registradas en una fecha específica\n\n**Autor:** Alfredo Lazaro"  
    )
    @GetMapping("/fecha/{fecha}")
    public ResponseEntity<List<Asistencia>> obtenerAsistenciasPorFecha(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        List<Asistencia> asistencias = asistenciaService.findByFecha(fecha);
        return ResponseEntity.ok(asistencias);
    }
}
