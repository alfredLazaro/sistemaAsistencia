package com.asistencia.demo.controller;

import com.asistencia.demo.dto.login.LoginRequestDTO;
import com.asistencia.demo.dto.JwtResponseDTO;
import com.asistencia.demo.dto.administrador.AdministradorCreateDTO;
import com.asistencia.demo.dto.administrador.AdministradorResponseDTO;
import com.asistencia.demo.service.AdministradorService;
import com.asistencia.demo.util.JwtUtils;
import com.asistencia.demo.util.UserDetailsImpl;

import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private AuthenticationManager authenticationManager;

    private AdministradorService administradorService;

    private JwtUtils jwtUtils;
    @Autowired
    public AuthController(AuthenticationManager authenticationManager,
                         AdministradorService administradorService,
                         JwtUtils jwtUtils) {
        this.authenticationManager = authenticationManager;
        this.administradorService = administradorService;
        this.jwtUtils = jwtUtils;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO loginRequest) {
        try {
            // Autenticar al usuario usando Spring Security
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.getNombreUsuario(),
                    loginRequest.getPassword()
                )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            // Generar JWT
            String jwt = jwtUtils.generateJwtToken(authentication);
            
            // Obtener detalles del usuario
            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
            String rol = userDetails.getAuthorities().stream()
                    .findFirst()
                    .map(item -> item.getAuthority().replace("ROLE_", ""))
                    .orElse("");
            
            String nombreCompleto = userDetails.getNombre() + " " + userDetails.getApellido();

            return ResponseEntity.ok(new JwtResponseDTO(
                jwt,
                userDetails.getIdUsuario(),
                userDetails.getUsername(),
                userDetails.getEmail(),
                rol,
                nombreCompleto
            ));

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body("Error en el login: " + e.getMessage());
        }
    }

    @PostMapping("/registro-admin")
    public ResponseEntity<?> registrarAdministrador(@Valid @RequestBody AdministradorCreateDTO adminDTO) {
        try {
            //Usar tu servicio existente que ya tiene todas las validaciones
            AdministradorResponseDTO adminCreado = administradorService.registrarAdministrador(adminDTO);
            
            return ResponseEntity.ok()
                .body("Administrador registrado exitosamente. ID: " + adminCreado.getIdUsuario());

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body("Error en el registro: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body("Error interno del servidor: " + e.getMessage());
        }
    }
    @Hidden
    @GetMapping("/verificar-usuario/{nombreUsuario}")
    public ResponseEntity<?> verificarNombreUsuario(@PathVariable String nombreUsuario) {
        try {
            // Intentar obtener el administrador por nombre de usuario
            administradorService.obtenerPorNombreUsuario(nombreUsuario);
            return ResponseEntity.ok().body("EXISTE");
        } catch (RuntimeException e) {
            // Si lanza excepción, significa que no existe
            return ResponseEntity.ok().body("DISPONIBLE");
        }
    }
    
    // Endpoint adicional para verificar disponibilidad de correo
    @Hidden
    @GetMapping("/verificar-correo/{correo}")
    public ResponseEntity<?> verificarCorreo(@PathVariable String correo) {
        try {
            // Esta validación deberías agregarla en tu servicio si no existe
            // Por ahora usamos un enfoque simple
            return ResponseEntity.ok().body("VERIFICAR_CORREO_NO_IMPLEMENTADO");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al verificar correo");
        }
    }
}