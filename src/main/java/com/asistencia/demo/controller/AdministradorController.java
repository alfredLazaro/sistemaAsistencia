package com.asistencia.demo.controller;

import com.asistencia.demo.dto.administrador.AdministradorCreateDTO;
import com.asistencia.demo.dto.administrador.AdministradorResponseDTO;
import com.asistencia.demo.dto.administrador.AdministradorUpdateDTO;
import com.asistencia.demo.service.AdministradorService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/administradores")
public class AdministradorController {

    @Autowired
    private AdministradorService administradorService;

    @PostMapping
    public ResponseEntity<AdministradorResponseDTO> crearAdministrador(
            @Valid @RequestBody AdministradorCreateDTO administradorDTO) {
        AdministradorResponseDTO response = administradorService.registrarAdministrador(administradorDTO);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdministradorResponseDTO> obtenerAdministrador(@PathVariable Integer id) {
        AdministradorResponseDTO response = administradorService.obtenerAdministrador(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<AdministradorResponseDTO>> listarAdministradores() {
        List<AdministradorResponseDTO> response = administradorService.listarAdministradores();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AdministradorResponseDTO> actualizarAdministrador(
            @PathVariable Integer id,
            @Valid @RequestBody AdministradorUpdateDTO administradorDTO) {
        AdministradorResponseDTO response = administradorService.actualizarAdministrador(id, administradorDTO);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desactivarAdministrador(@PathVariable Integer id) {
        administradorService.desactivarAdministrador(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/usuario/{nombreUsuario}")
    public ResponseEntity<AdministradorResponseDTO> obtenerPorNombreUsuario(
            @PathVariable String nombreUsuario) {
        AdministradorResponseDTO response = administradorService.obtenerPorNombreUsuario(nombreUsuario);
        return ResponseEntity.ok(response);
    }
}