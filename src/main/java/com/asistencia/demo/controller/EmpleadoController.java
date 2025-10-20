package com.asistencia.demo.controller;

import com.asistencia.demo.dto.EmpleadoCreateDTO;
import com.asistencia.demo.dto.EmpleadoResponseDTO;
import com.asistencia.demo.dto.EmpleadoUpdateDTO;
import com.asistencia.demo.service.EmpleadoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Hidden;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
@RestController
@RequestMapping("/api/empleados")
public class EmpleadoController {
    
    // ✅ INYECTAR EL SERVICE
    @Autowired
    private EmpleadoService empleadoService;

    // ✅ CREAR Empleado
    @PostMapping
    public ResponseEntity<?> crearEmpleado(
            @Valid @RequestBody EmpleadoCreateDTO empleadoDTO,
            @RequestHeader("X-Admin-Id") Integer adminId) { // 🔐 Header de autenticación
        try {
            EmpleadoResponseDTO response = empleadoService.crearEmpleado(empleadoDTO, adminId);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        }
    }
    
    // ✅ OBTENER Empleado por ID
    @GetMapping("/{id}")
    public ResponseEntity<EmpleadoResponseDTO> obtenerEmpleado(@PathVariable Integer id) {
        EmpleadoResponseDTO response = empleadoService.obtenerEmpleado(id);
        return ResponseEntity.ok(response);
    }
    
    // ✅ LISTAR todos los Empleados
    @GetMapping
    public ResponseEntity<List<EmpleadoResponseDTO>> listarEmpleados() {
        List<EmpleadoResponseDTO> response = empleadoService.listarEmpleados();
        return ResponseEntity.ok(response);
    }
    // Listar empleados activos
    @GetMapping("/activos")
    public ResponseEntity<List<EmpleadoResponseDTO>> listarEmpleadosActivos() {
        List<EmpleadoResponseDTO> response = empleadoService.listarEmpleadosActivos();
        return ResponseEntity.ok(response);
    }
    // ✅ ACTUALIZAR Empleado
    @Hidden
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarEmpleado(
            @PathVariable Integer id,
            @Valid @RequestBody EmpleadoUpdateDTO empleadoDTO,
            @RequestHeader("X-Admin-Id") Integer adminId) {
        
        try {
            EmpleadoResponseDTO response = empleadoService.actualizarEmpleado(id, empleadoDTO, adminId);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        }
    }
    
    // ✅ ELIMINAR Empleado (o desactivar)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarEmpleado(@PathVariable Integer id,
                                @RequestHeader("X-Admin-Id") Integer adminId) {
        try {
            empleadoService.eliminarEmpleado(id, adminId);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        }
    }
    
    // ✅ BUSCAR Empleados por cargo (opcional)
    @GetMapping("/cargo/{cargo}")
    public ResponseEntity<List<EmpleadoResponseDTO>> buscarPorCargo(@PathVariable String cargo) {
        List<EmpleadoResponseDTO> response = empleadoService.buscarPorCargo(cargo);
        return ResponseEntity.ok(response);
    }
}