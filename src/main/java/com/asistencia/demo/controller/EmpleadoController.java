package com.asistencia.demo.controller;

import com.asistencia.demo.dto.EmpleadoCreateDTO;
import com.asistencia.demo.dto.EmpleadoResponseDTO;
import com.asistencia.demo.dto.EmpleadoUpdateDTO;
import com.asistencia.demo.service.EmpleadoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/empleados")
public class EmpleadoController {
    
    // ✅ INYECTAR EL SERVICE
    @Autowired
    private EmpleadoService empleadoService;

    // ✅ CREAR Empleado
    @PostMapping
    public ResponseEntity<EmpleadoResponseDTO> crearEmpleado(
            @Valid @RequestBody EmpleadoCreateDTO empleadoDTO) {
        EmpleadoResponseDTO response = empleadoService.crearEmpleado(empleadoDTO);
        return ResponseEntity.ok(response);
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
    @PutMapping("/{id}")
    public ResponseEntity<EmpleadoResponseDTO> actualizarEmpleado(
            @PathVariable Integer id,
            @Valid @RequestBody EmpleadoUpdateDTO empleadoDTO) {
        EmpleadoResponseDTO response = empleadoService.actualizarEmpleado(id, empleadoDTO);
        return ResponseEntity.ok(response);
    }
    
    // ✅ ELIMINAR Empleado (o desactivar)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarEmpleado(@PathVariable Integer id) {
        empleadoService.eliminarEmpleado(id);
        return ResponseEntity.noContent().build();
    }
    
    // ✅ BUSCAR Empleados por cargo (opcional)
    @GetMapping("/cargo/{cargo}")
    public ResponseEntity<List<EmpleadoResponseDTO>> buscarPorCargo(@PathVariable String cargo) {
        List<EmpleadoResponseDTO> response = empleadoService.buscarPorCargo(cargo);
        return ResponseEntity.ok(response);
    }
}