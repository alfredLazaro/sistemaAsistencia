package com.asistencia.demo.controller;

import com.asistencia.demo.dto.horario.HorarioRequestDTO;
import com.asistencia.demo.dto.horario.HorarioResponseDTO;
import com.asistencia.demo.service.HorarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;

import java.util.List;
@RestController
@RequestMapping("/api/supervisor/horarios")
public class HorarioController {
    
    @Autowired
    private HorarioService horarioService;
    
    // Crear nuevo horario
    @Operation(summary = "Crear un nuevo horario", description = "Permite a un administrador crear un horario para un empleado")
    @PostMapping
    public ResponseEntity<HorarioResponseDTO> crearHorario( @Valid
            @RequestBody HorarioRequestDTO horarioDTO,
            @RequestHeader("id-administrador") Integer idAdministrador) {
        
        HorarioResponseDTO response = horarioService.crearHorario(horarioDTO, idAdministrador);
        return ResponseEntity.ok(response);
    }
    
    @Operation(summary = "Actualizar un horario existente", description = "Permite a un administrador modificar un horario")
    @PutMapping("/{idHorario}")
    public ResponseEntity<HorarioResponseDTO> actualizarHorario(
            @PathVariable Integer idHorario,
            @Valid @RequestBody HorarioRequestDTO horarioDTO,
            @RequestHeader("id-administrador") Integer idAdministrador) {
        
        HorarioResponseDTO response = horarioService.actualizarHorario(idHorario, horarioDTO, idAdministrador);
        return ResponseEntity.ok(response);
    }
    
    @Operation(summary = "Eliminar un horario", description = "Permite a un administrador eliminar un horario existente")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{idHorario}")
    public ResponseEntity<?> eliminarHorario(
            @PathVariable Integer idHorario,
            @RequestHeader("id-administrador") Integer idAdministrador) {
        
        horarioService.eliminarHorario(idHorario, idAdministrador);
        return ResponseEntity.ok().build();
    }
    
    @Operation(summary = "Obtener horarios de un empleado", description = "Devuelve todos los horarios asignados a un empleado específico")
    @GetMapping("/empleado/{idEmpleado}")
    public ResponseEntity<List<HorarioResponseDTO>> obtenerHorariosEmpleado(@PathVariable Integer idEmpleado) {
        List<HorarioResponseDTO> horarios = horarioService.obtenerHorariosPorEmpleado(idEmpleado);
        return ResponseEntity.ok(horarios);
    }
}