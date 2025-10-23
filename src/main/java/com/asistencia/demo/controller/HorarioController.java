package com.asistencia.demo.controller;

import com.asistencia.demo.dto.horario.HorarioRequestDTO;
import com.asistencia.demo.dto.horario.HorarioResponseDTO;
import com.asistencia.demo.service.HorarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/supervisor/horarios")
public class HorarioController {
    
    @Autowired
    private HorarioService horarioService;
    
    // Crear nuevo horario
    @PostMapping
    public ResponseEntity<HorarioResponseDTO> crearHorario( @Valid
            @RequestBody HorarioRequestDTO horarioDTO,
            @RequestHeader("id-administrador") Integer idAdministrador) {
        
        HorarioResponseDTO response = horarioService.crearHorario(horarioDTO, idAdministrador);
        return ResponseEntity.ok(response);
    }
    
    // Actualizar horario existente
    @PutMapping("/{idHorario}")
    public ResponseEntity<HorarioResponseDTO> actualizarHorario(
            @PathVariable Integer idHorario,
            @RequestBody HorarioRequestDTO horarioDTO,
            @RequestHeader("id-administrador") Integer idAdministrador) {
        
        HorarioResponseDTO response = horarioService.actualizarHorario(idHorario, horarioDTO, idAdministrador);
        return ResponseEntity.ok(response);
    }
    
    // Eliminar horario
    @DeleteMapping("/{idHorario}")
    public ResponseEntity<?> eliminarHorario(
            @PathVariable Integer idHorario,
            @RequestHeader("id-administrador") Integer idAdministrador) {
        
        horarioService.eliminarHorario(idHorario, idAdministrador);
        return ResponseEntity.ok().build();
    }
    
    // Obtener horarios de un empleado
    @GetMapping("/empleado/{idEmpleado}")
    public ResponseEntity<List<HorarioResponseDTO>> obtenerHorariosEmpleado(@PathVariable Integer idEmpleado) {
        List<HorarioResponseDTO> horarios = horarioService.obtenerHorariosPorEmpleado(idEmpleado);
        return ResponseEntity.ok(horarios);
    }
}