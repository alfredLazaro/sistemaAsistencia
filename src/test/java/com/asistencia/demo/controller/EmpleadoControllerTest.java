/* package com.asistencia.demo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.asistencia.demo.dto.empleado.EmpleadoCreateDTO;
import com.asistencia.demo.dto.empleado.EmpleadoResponseDTO;
import com.asistencia.demo.service.EmpleadoService;
import com.asistencia.demo.service.HorarioService;
import com.asistencia.demo.service.ImagenService;
import com.asistencia.demo.service.AsistenciaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;


@SpringBootTest
@AutoConfigureMockMvc
class EmpleadoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EmpleadoService empleadoService;

    @MockBean
    private HorarioService horarioService;

    @MockBean
    private ImagenService imagenService;

    @MockBean
    private AsistenciaService asistenciaService;

    private EmpleadoCreateDTO empleadoCreateDTO;
    private EmpleadoResponseDTO empleadoResponseDTO;
    private Integer adminId;

    @BeforeEach
    void setUp() {
        adminId = 1;

        // Preparar DTO de entrada
        empleadoCreateDTO = new EmpleadoCreateDTO();
        empleadoCreateDTO.setNombre("Juan");
        empleadoCreateDTO.setApellido("Pérez");
        empleadoCreateDTO.setCorreoInstitucional("juan.perez@empresa.com");
        empleadoCreateDTO.setTelefono("78945612");
        empleadoCreateDTO.setCargo("sadfa");

        // Preparar DTO de respuesta esperada
        empleadoResponseDTO = new EmpleadoResponseDTO();
        empleadoResponseDTO.setIdUsuario(10);
        empleadoResponseDTO.setNombre("Juan");
        empleadoResponseDTO.setApellido("Pérez");
        empleadoResponseDTO.setCorreoInstitucional("juan.perez@empresa.com");
        empleadoResponseDTO.setTelefono("78945612");
        empleadoResponseDTO.setActivo(true);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Crear empleado exitosamente - Admin autenticado")
    void testCrearEmpleadoExitoso() throws Exception {
        // Arrange
        when(empleadoService.crearEmpleado(any(EmpleadoCreateDTO.class), eq(adminId)))
            .thenReturn(empleadoResponseDTO);

        // Act & Assert
        mockMvc.perform(post("/api/empleados")
                .header("X-Admin-Id", adminId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(empleadoCreateDTO)))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.empleadoId", is(100)))
            .andExpect(jsonPath("$.nombre", is("Juan")))
            .andExpect(jsonPath("$.apellido", is("Pérez")))
            .andExpect(jsonPath("$.correoInstitucional", is("juan.perez@empresa.com")))
            .andExpect(jsonPath("$.telefono", is("78945612")))
            .andExpect(jsonPath("$.estado", is("ACTIVO")))
            .andExpect(jsonPath("$.mensaje", is("Empleado creado exitosamente")));

        // Verificar que se llamó al servicio
        verify(empleadoService, times(1))
            .crearEmpleado(any(EmpleadoCreateDTO.class), eq(adminId));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Crear empleado - Sin header X-Admin-Id")
    void testCrearEmpleadoSinAdminId() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/empleados")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(empleadoCreateDTO)))
            .andExpect(status().isBadRequest());

        // Verificar que NO se llamó al servicio
        verify(empleadoService, never()).crearEmpleado(any(), any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Crear empleado - Admin no autorizado (ID inválido)")
    void testCrearEmpleadoAdminNoAutorizado() throws Exception {
        // Arrange
        when(empleadoService.crearEmpleado(any(EmpleadoCreateDTO.class), eq(adminId)))
            .thenThrow(new RuntimeException("Administrador no autorizado"));

        // Act & Assert
        mockMvc.perform(post("/api/empleados")
                .header("X-Admin-Id", adminId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(empleadoCreateDTO)))
            .andExpect(status().isForbidden())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.error", is("Administrador no autorizado")));

        verify(empleadoService, times(1))
            .crearEmpleado(any(EmpleadoCreateDTO.class), eq(adminId));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Crear empleado - Datos inválidos (nombre vacío)")
    void testCrearEmpleadoNombreVacio() throws Exception {
        // Arrange
        empleadoCreateDTO.setNombre("");

        // Act & Assert
        mockMvc.perform(post("/api/empleados")
                .header("X-Admin-Id", adminId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(empleadoCreateDTO)))
            .andExpect(status().isBadRequest());

        verify(empleadoService, never()).crearEmpleado(any(), any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Crear empleado - Datos inválidos (apellido vacío)")
    void testCrearEmpleadoApellidoVacio() throws Exception {
        // Arrange
        empleadoCreateDTO.setApellido("");

        // Act & Assert
        mockMvc.perform(post("/api/empleados")
                .header("X-Admin-Id", adminId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(empleadoCreateDTO)))
            .andExpect(status().isBadRequest());

        verify(empleadoService, never()).crearEmpleado(any(), any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Crear empleado - Correo institucional inválido")
    void testCrearEmpleadoCorreoInvalido() throws Exception {
        // Arrange
        empleadoCreateDTO.setCorreoInstitucional("correo-invalido");

        // Act & Assert
        mockMvc.perform(post("/api/empleados")
                .header("X-Admin-Id", adminId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(empleadoCreateDTO)))
            .andExpect(status().isBadRequest());

        verify(empleadoService, never()).crearEmpleado(any(), any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Crear empleado - Correo duplicado")
    void testCrearEmpleadoCorreoDuplicado() throws Exception {
        // Arrange
        when(empleadoService.crearEmpleado(any(EmpleadoCreateDTO.class), eq(adminId)))
            .thenThrow(new RuntimeException("El correo institucional ya está registrado"));

        // Act & Assert
        mockMvc.perform(post("/api/empleados")
                .header("X-Admin-Id", adminId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(empleadoCreateDTO)))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.error", is("El correo institucional ya está registrado")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Crear empleado - Teléfono inválido")
    void testCrearEmpleadoTelefonoInvalido() throws Exception {
        // Arrange
        empleadoCreateDTO.setTelefono("123"); // Teléfono muy corto

        // Act & Assert
        mockMvc.perform(post("/api/empleados")
                .header("X-Admin-Id", adminId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(empleadoCreateDTO)))
            .andExpect(status().isBadRequest());

        verify(empleadoService, never()).crearEmpleado(any(), any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Crear empleado - Cargo no existe")
    void testCrearEmpleadoCargoInexistente() throws Exception {
        // Arrange
        when(empleadoService.crearEmpleado(any(EmpleadoCreateDTO.class), eq(adminId)))
            .thenThrow(new RuntimeException("El cargo especificado no existe"));

        // Act & Assert
        mockMvc.perform(post("/api/empleados")
                .header("X-Admin-Id", adminId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(empleadoCreateDTO)))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.error", is("El cargo especificado no existe")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Crear empleado - Departamento no existe")
    void testCrearEmpleadoDepartamentoInexistente() throws Exception {
        // Arrange
        when(empleadoService.crearEmpleado(any(EmpleadoCreateDTO.class), eq(adminId)))
            .thenThrow(new RuntimeException("El departamento especificado no existe"));

        // Act & Assert
        mockMvc.perform(post("/api/empleados")
                .header("X-Admin-Id", adminId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(empleadoCreateDTO)))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.error", is("El departamento especificado no existe")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Crear empleado - Request body vacío")
    void testCrearEmpleadoBodyVacio() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/empleados")
                .header("X-Admin-Id", adminId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isBadRequest());

        verify(empleadoService, never()).crearEmpleado(any(), any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Crear empleado - JSON inválido")
    void testCrearEmpleadoJsonInvalido() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/empleados")
                .header("X-Admin-Id", adminId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{invalid json"))
            .andExpect(status().isBadRequest());

        verify(empleadoService, never()).crearEmpleado(any(), any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Crear empleado - Fecha de contratación futura")
    void testCrearEmpleadoFechaFutura() throws Exception {
        // Arrange
        empleadoCreateDTO.setFechaContratacion(LocalDate.now().plusDays(10));

        // Si tienes validación para fecha futura
        when(empleadoService.crearEmpleado(any(EmpleadoCreateDTO.class), eq(adminId)))
            .thenThrow(new RuntimeException("La fecha de contratación no puede ser futura"));

        // Act & Assert
        mockMvc.perform(post("/api/empleados")
                .header("X-Admin-Id", adminId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(empleadoCreateDTO)))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.error", is("La fecha de contratación no puede ser futura")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Crear empleado - Verificar estructura completa de respuesta")
    void testCrearEmpleadoVerificarEstructuraRespuesta() throws Exception {
        // Arrange
        when(empleadoService.crearEmpleado(any(EmpleadoCreateDTO.class), eq(adminId)))
            .thenReturn(empleadoResponseDTO);

        // Act & Assert
        mockMvc.perform(post("/api/empleados")
                .header("X-Admin-Id", adminId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(empleadoCreateDTO)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.empleadoId", notNullValue()))
            .andExpect(jsonPath("$.nombre", notNullValue()))
            .andExpect(jsonPath("$.apellido", notNullValue()))
            .andExpect(jsonPath("$.correoInstitucional", notNullValue()))
            .andExpect(jsonPath("$.telefono", notNullValue()))
            .andExpect(jsonPath("$.estado", notNullValue()))
            .andExpect(jsonPath("$.mensaje", notNullValue()));
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("Crear empleado - Usuario sin rol ADMIN")
    void testCrearEmpleadoSinRolAdmin() throws Exception {
        // Este test verifica que solo usuarios con rol ADMIN pueden crear empleados
        // El comportamiento depende de tu configuración de seguridad
        
        // Act & Assert
        mockMvc.perform(post("/api/empleados")
                .header("X-Admin-Id", adminId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(empleadoCreateDTO)))
            .andExpect(status().isForbidden());

        verify(empleadoService, never()).crearEmpleado(any(), any());
    }

    @Test
    @DisplayName("Crear empleado - Sin autenticación")
    void testCrearEmpleadoSinAutenticacion() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/empleados")
                .header("X-Admin-Id", adminId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(empleadoCreateDTO)))
            .andExpect(status().isUnauthorized());

        verify(empleadoService, never()).crearEmpleado(any(), any());
    }
} */