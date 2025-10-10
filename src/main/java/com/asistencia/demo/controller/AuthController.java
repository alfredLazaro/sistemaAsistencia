package com.asistencia.demo.controller;

import com.asistencia.demo.dto.login.LoginRequestDTO;
import com.asistencia.demo.dto.login.LoginResponseDTO;
import com.asistencia.demo.service.AuthService;
import com.asistencia.demo.model.Administrador;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.Map;
import java.util.HashMap;
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO loginRequest) {
        Optional<Administrador> adminOpt = authService.autenticar(
            loginRequest.getNombreUsuario(), 
            loginRequest.getContrasena()
        );
        
        if (adminOpt.isPresent()) {
            Administrador admin = adminOpt.get();
            LoginResponseDTO response = new LoginResponseDTO(
                admin.getIdUsuario(),
                admin.getNombreUsuario(),
                admin.getNombre(),
                "Login exitoso"
            );
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(401)
                .body(Map.of("error", "Credenciales inválidas"));
        }
    }
}

