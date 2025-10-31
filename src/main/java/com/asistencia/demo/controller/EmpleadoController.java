package com.asistencia.demo.controller;

import com.asistencia.demo.dto.empleado.EmpleadoCompletoDTO;
import com.asistencia.demo.dto.empleado.EmpleadoCreateDTO;
import com.asistencia.demo.dto.empleado.EmpleadoResponseDTO;
import com.asistencia.demo.dto.empleado.EmpleadoUpdateDTO;
import com.asistencia.demo.dto.horario.HorarioResponseDTO;
import com.asistencia.demo.service.EmpleadoService;
import com.asistencia.demo.service.HorarioService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.List;
import java.util.Map;
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/empleados")
public class EmpleadoController {
    
    //INYECTAR EL SERVICE
    @Autowired
    private EmpleadoService empleadoService;
    @Autowired
    private HorarioService horarioService;
    //CREAR Empleado
    @Operation(summary = "Crear un nuevo empleado")
    @PostMapping
    public ResponseEntity<?> crearEmpleado(
            @Valid @RequestBody EmpleadoCreateDTO empleadoDTO,
            @RequestHeader("X-Admin-Id") Integer adminId) { //Header de autenticación
        try {
            EmpleadoResponseDTO response = empleadoService.crearEmpleado(empleadoDTO, adminId);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        }
    }
    
    //OBTENER Empleado por ID
    @Operation(summary = "OBTENER Empleado por ID")
    @GetMapping("/{id}")
    public ResponseEntity<EmpleadoResponseDTO> obtenerEmpleado(@PathVariable Integer id) {
        EmpleadoResponseDTO response = empleadoService.obtenerEmpleado(id);
        return ResponseEntity.ok(response);
    }
    
    //LISTAR todos los Empleados
    @Operation(summary = "LISTAR todos los Empleados")
    @GetMapping
    public ResponseEntity<List<EmpleadoResponseDTO>> listarEmpleados() {
        List<EmpleadoResponseDTO> response = empleadoService.listarEmpleados();
        return ResponseEntity.ok(response);
    }
    @GetMapping("/all")
    public ResponseEntity<List<EmpleadoCompletoDTO>> listarEmpleadosTodo() {
        List<EmpleadoCompletoDTO> response = empleadoService.listarEmpleadosCompletos();
        for(EmpleadoCompletoDTO em:response){
            List<HorarioResponseDTO> resHo=horarioService.obtenerHorariosPorEmpleado(em.getIdUsuario());
            //agregar horario a EmpleadoCompleto
            em.setHorarios(resHo);
        }
        return ResponseEntity.ok(response);
    }
    // Listar empleados activos
    @GetMapping("/activos")
    public ResponseEntity<List<EmpleadoResponseDTO>> listarEmpleadosActivos() {
        List<EmpleadoResponseDTO> response = empleadoService.listarEmpleadosActivos();
        return ResponseEntity.ok(response);
    }
    //ACTUALIZAR Empleado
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
    @Operation(summary = "Actualizar datos de Empleado", description="te permite cambiar el estado de los campos telefono,cargo y si esta activo")
    @PutMapping("telef/{id}")
    public ResponseEntity<?> actualizarTelefEmpleado(
            @PathVariable Integer id,
            @Valid @RequestBody EmpleadoUpdateDTO empleadoDTO,
            @RequestHeader("X-Admin-Id") Integer adminId) {
        
        try {
            EmpleadoResponseDTO response = empleadoService.actualizarEmpleadoTelf(id, empleadoDTO, adminId);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        }
    }
    //ELIMINAR Empleado (o desactivar)
    @Operation(summary = "Elimina empleado")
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
    //BUSCAR Empleados por cargo (opcional)
    @Operation(summary = "Empleados por cargo")
    @GetMapping("/cargo/{cargo}")
    public ResponseEntity<List<EmpleadoResponseDTO>> buscarPorCargo(@PathVariable String cargo) {
        List<EmpleadoResponseDTO> response = empleadoService.buscarPorCargo(cargo);
        return ResponseEntity.ok(response);
    }
}