package com.asistencia.demo.controller;

import com.asistencia.demo.dto.asistencia.AsistenciaRequestDTO;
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

@RestController
@RequestMapping("/api/asistencias")
@CrossOrigin(origins = "*")
public class AsistenciaController {

    /* @Autowired
    private AsistenciaService asistenciaService;
    
    @Autowired
    private EmpleadoService empleadoService;

    @PostMapping("/entrada")
    public ResponseEntity<Asistencia> registrarEntrada(@RequestBody AsistenciaRequestDTO request) {
        Empleado empleado = empleadoService.findById(request.getIdEmpleado())
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
        
        Asistencia asistencia = asistenciaService.registrarEntrada(
            empleado, 
            request.getFechaAsistencia(), 
            request.getHoraEntrada(), 
            request.getIdUbicacion()
        );
        
        return ResponseEntity.ok(asistencia);
    }

    @PostMapping("/salida")
    public ResponseEntity<Asistencia> registrarSalida(@RequestBody AsistenciaRequestDTO request) {
        Empleado empleado = empleadoService.findById(request.getIdEmpleado())
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
        
        Asistencia asistencia = asistenciaService.registrarSalida(
            empleado, 
            request.getFechaAsistencia(), 
            request.getHoraSalida(), 
            request.getIdUbicacion()
        );
        
        return ResponseEntity.ok(asistencia);
    }

    @GetMapping("/empleado/{idEmpleado}")
    public ResponseEntity<List<Asistencia>> obtenerAsistenciasPorEmpleado(@PathVariable Integer idEmpleado) {
        Empleado empleado = empleadoService.findById(idEmpleado)
                .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
        
        List<Asistencia> asistencias = asistenciaService.findByEmpleado(empleado);
        return ResponseEntity.ok(asistencias);
    }

    @GetMapping("/fecha/{fecha}")
    public ResponseEntity<List<Asistencia>> obtenerAsistenciasPorFecha(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        List<Asistencia> asistencias = asistenciaService.findByFecha(fecha);
        return ResponseEntity.ok(asistencias);
    } */
}
