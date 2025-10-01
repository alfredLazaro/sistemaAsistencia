package com.asistencia.demo.controller;

import com.asistencia.demo.dto.EstudianteDTO;
import com.asistencia.demo.service.EstudianteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/estudiantes")
@CrossOrigin(origins = "*")
public class EstudianteController {

    @Autowired
    private EstudianteService estudianteService;

    @PostMapping
    public ResponseEntity<?> crearEstudiante(@Valid @RequestBody EstudianteDTO estudianteDTO) {
        try {
            EstudianteDTO nuevoEstudiante = estudianteService.crearEstudiante(estudianteDTO);
            return new ResponseEntity<>(nuevoEstudiante, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<EstudianteDTO>> obtenerTodos() {
        List<EstudianteDTO> estudiantes = estudianteService.obtenerTodos();
        return ResponseEntity.ok(estudiantes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EstudianteDTO> obtenerPorId(@PathVariable Integer id) {
        Optional<EstudianteDTO> estudiante = estudianteService.obtenerPorId(id);
        return estudiante.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/cedula/{cedula}")
    public ResponseEntity<EstudianteDTO> obtenerPorCedula(@PathVariable String cedula) {
        Optional<EstudianteDTO> estudiante = estudianteService.obtenerPorCedula(cedula);
        return estudiante.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/correo/{correo}")
    public ResponseEntity<EstudianteDTO> obtenerPorCorreo(@PathVariable String correo) {
        Optional<EstudianteDTO> estudiante = estudianteService.obtenerPorCorreo(correo);
        return estudiante.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarEstudiante(@PathVariable Integer id, 
                                                 @Valid @RequestBody EstudianteDTO estudianteDTO) {
        try {
            EstudianteDTO estudianteActualizado = estudianteService.actualizarEstudiante(id, estudianteDTO);
            return ResponseEntity.ok(estudianteActualizado);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarEstudiante(@PathVariable Integer id) {
        try {
            estudianteService.eliminarEstudiante(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<EstudianteDTO>> buscarPorTermino(@RequestParam String termino) {
        List<EstudianteDTO> estudiantes = estudianteService.buscarPorTermino(termino);
        return ResponseEntity.ok(estudiantes);
    }

    @GetMapping("/existe/cedula/{cedula}")
    public ResponseEntity<Boolean> existePorCedula(@PathVariable String cedula) {
        boolean existe = estudianteService.existePorCedula(cedula);
        return ResponseEntity.ok(existe);
    }

    @GetMapping("/existe/correo/{correo}")
    public ResponseEntity<Boolean> existePorCorreo(@PathVariable String correo) {
        boolean existe = estudianteService.existePorCorreo(correo);
        return ResponseEntity.ok(existe);
    }
}