package com.asistencia.demo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.asistencia.demo.dto.login.LoginRequestDTO;
import com.asistencia.demo.dto.JwtResponseDTO;
import com.asistencia.demo.util.JwtUtils;
import com.asistencia.demo.util.UserDetailsImpl;
import com.asistencia.demo.service.AdministradorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

/**
 * Tests para el AuthController
 * Usa @SpringBootTest para evitar problemas de configuración de seguridad
 */
@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthenticationManager authenticationManager;

    @MockBean
    private AdministradorService administradorService;

    @MockBean
    private JwtUtils jwtUtils;

    private LoginRequestDTO loginRequest;
    private UserDetailsImpl userDetails;
    private Authentication authentication;

    @BeforeEach
    void setUp() {
        // Configurar datos de prueba
        loginRequest = new LoginRequestDTO();
        loginRequest.setNombreUsuario("admin");
        loginRequest.setPassword("password123");

        // Crear UserDetails mock
        userDetails = new UserDetailsImpl(
            1,
            "admin",
            "admin@test.com",
            "Juan",
            "Pérez",
            "password123",
            Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );

        // Crear Authentication mock
        authentication = new UsernamePasswordAuthenticationToken(
            userDetails,
            null,
            userDetails.getAuthorities()
        );
    }

    @Test
    @DisplayName("Login exitoso - Debe retornar JWT y datos del usuario")
    void testLoginExitoso() throws Exception {
        // Arrange
        String tokenJwt = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...";
        
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(authentication);
        when(jwtUtils.generateJwtToken(any(Authentication.class)))
            .thenReturn(tokenJwt);

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.token", is(tokenJwt)))
            .andExpect(jsonPath("$.idUsuario", is(1)))
            .andExpect(jsonPath("$.nombreUsuario", is("admin")))
            .andExpect(jsonPath("$.correoInstitucional ", is("admin@test.com")))
            .andExpect(jsonPath("$.rol", is("ADMIN")))
            .andExpect(jsonPath("$.nombreCompleto", is("Juan Pérez")));

        // Verificar que se llamaron los métodos esperados
        verify(authenticationManager, times(1))
            .authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtUtils, times(1))
            .generateJwtToken(any(Authentication.class));
    }

    @Test
    @DisplayName("Login fallido - Credenciales incorrectas")
    void testLoginCredencialesIncorrectas() throws Exception {
        // Arrange
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenThrow(new BadCredentialsException("Credenciales inválidas"));

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
            .andExpect(status().isBadRequest())
            .andExpect(content().string(containsString("Error en el login")));

        verify(authenticationManager, times(1))
            .authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtUtils, never()).generateJwtToken(any());
    }

    @Test
    @DisplayName("Login fallido - Usuario no existe")
    void testLoginUsuarioNoExiste() throws Exception {
        // Arrange
        loginRequest.setNombreUsuario("usuarioInexistente");
        
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenThrow(new BadCredentialsException("Usuario no encontrado"));

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
            .andExpect(status().isBadRequest());

        verify(authenticationManager, times(1))
            .authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

/*     @Test
    @DisplayName("Login fallido - Datos de entrada inválidos (validación)")
    void testLoginDatosInvalidos() throws Exception {
        // Arrange - Request sin datos
        LoginRequestDTO requestInvalido = new LoginRequestDTO();

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestInvalido)))
            .andExpect(status().isBadRequest());

        verify(authenticationManager, never()).authenticate(any());
    } */

    @Test
    @DisplayName("Login con username vacío")
    void testLoginUsernameVacio() throws Exception {
        // Arrange
        loginRequest.setNombreUsuario("");

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
            .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Login con password vacío")
    void testLoginPasswordVacio() throws Exception {
        // Arrange
        loginRequest.setPassword("");

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
            .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Login con formato JSON inválido")
    void testLoginJsonInvalido() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{invalid json"))
            .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Verificar generación correcta del JWT")
    void testGeneracionJWT() throws Exception {
        // Arrange
        String tokenEsperado = "token.jwt.generado";
        
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(authentication);
        when(jwtUtils.generateJwtToken(authentication))
            .thenReturn(tokenEsperado);

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token", is(tokenEsperado)));
    }

    @Test
    @DisplayName("Verificar extracción correcta del rol")
    void testExtraccionRol() throws Exception {
        // Arrange
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(authentication);
        when(jwtUtils.generateJwtToken(any(Authentication.class)))
            .thenReturn("token.test");

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.rol", is("ADMIN")))
            .andExpect(jsonPath("$.nombreCompleto", is("Juan Pérez")));
    }

    @Test
    @DisplayName("Login con usuario con múltiples roles (toma el primero)")
    void testLoginMultiplesRoles() throws Exception {
        // Arrange - Usuario con múltiples roles
        UserDetailsImpl userMultiRol = new UserDetailsImpl(
            2,
            "superadmin",
            "super@test.com",
            "password",
            "María",
            "García",
            java.util.Arrays.asList(
                new SimpleGrantedAuthority("ROLE_SUPERADMIN"),
                new SimpleGrantedAuthority("ROLE_ADMIN")
            )
        );

        Authentication authMultiRol = new UsernamePasswordAuthenticationToken(
            userMultiRol,
            null,
            userMultiRol.getAuthorities()
        );

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(authMultiRol);
        when(jwtUtils.generateJwtToken(any(Authentication.class)))
            .thenReturn("token.test");

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.rol", is("SUPERADMIN")));
    }
}