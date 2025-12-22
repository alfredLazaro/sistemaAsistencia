package com.asistencia.demo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.asistencia.demo.dto.asistencia.AsistenciaMarcadoRequestDTO;
import com.asistencia.demo.dto.asistencia.AsistenciaRegistroResponseDTO;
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

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

/**
 * Tests para el AsistenciaController - Endpoint de marcado
 */
@SpringBootTest
@AutoConfigureMockMvc
class AsistenciaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AsistenciaService asistenciaService;

    private AsistenciaMarcadoRequestDTO marcadoRequest;
    private AsistenciaRegistroResponseDTO responseExitoso;
    private AsistenciaRegistroResponseDTO responseError;

    @BeforeEach
    void setUp() {
        // Preparar request de marcado (coordenadas de Cochabamba, Bolivia)
        marcadoRequest = new AsistenciaMarcadoRequestDTO();
        marcadoRequest.setIdImagen(1);
        marcadoRequest.setLatitud(-17.3935);
        marcadoRequest.setLongitud(-66.1570);
        marcadoRequest.setIdUbicacion(1);

        // Preparar respuesta exitosa (entrada)
        responseExitoso = new AsistenciaRegistroResponseDTO();
        responseExitoso.setExitoso(true);
        responseExitoso.setMensaje("Entrada registrada exitosamente");
        responseExitoso.setTipoMarcado("ENTRADA");
        //responseExitoso.setHoraMarcado(LocalDateTime.now());
        responseExitoso.setIdAsistencia(100);

        // Preparar respuesta de error
        responseError = AsistenciaRegistroResponseDTO.error("Error al marcar asistencia");
    }

/*     @Test
    @WithMockUser
    @DisplayName("Marcar asistencia - Entrada exitosa")
    void testMarcarAsistenciaEntradaExitosa() throws Exception {
        // Arrange
        when(asistenciaService.marcarAsistencia(any(AsistenciaMarcadoRequestDTO.class)))
            .thenReturn(responseExitoso);

        // Act & Assert
        mockMvc.perform(post("/api/asistencias/marcar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(marcadoRequest)))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.exitoso", is(true)))
            .andExpect(jsonPath("$.mensaje", is("Entrada registrada exitosamente")))
            .andExpect(jsonPath("$.tipoMarcado", is("ENTRADA")))
            .andExpect(jsonPath("$.horaMarcado", notNullValue()))
            .andExpect(jsonPath("$.idAsistencia", is(100)));

        verify(asistenciaService, times(1))
            .marcarAsistencia(any(AsistenciaMarcadoRequestDTO.class));
    } */

    @Test
    @WithMockUser
    @DisplayName("Marcar asistencia - Salida exitosa")
    void testMarcarAsistenciaSalidaExitosa() throws Exception {
        // Arrange - Simular marcado de salida
        AsistenciaRegistroResponseDTO responseSalida = new AsistenciaRegistroResponseDTO();
        responseSalida.setExitoso(true);
        responseSalida.setMensaje("Salida registrada exitosamente");
        responseSalida.setTipoMarcado("SALIDA");
        //responseSalida.setHoraMarcado(LocalDateTime.now());
        responseSalida.setIdAsistencia(100);

        when(asistenciaService.marcarAsistencia(any(AsistenciaMarcadoRequestDTO.class)))
            .thenReturn(responseSalida);

        // Act & Assert
        mockMvc.perform(post("/api/asistencias/marcar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(marcadoRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.exitoso", is(true)))
            .andExpect(jsonPath("$.mensaje", is("Salida registrada exitosamente")))
            .andExpect(jsonPath("$.tipoMarcado", is("SALIDA")))
            .andExpect(jsonPath("$.idAsistencia", is(100)));
    }

    @Test
    @WithMockUser
    @DisplayName("Marcar asistencia - Empleado no existe")
    void testMarcarAsistenciaEmpleadoNoExiste() throws Exception {
        // Arrange
        AsistenciaRegistroResponseDTO responseFallo = new AsistenciaRegistroResponseDTO();
        responseFallo.setExitoso(false);
        responseFallo.setMensaje("Empleado no encontrado");

        when(asistenciaService.marcarAsistencia(any(AsistenciaMarcadoRequestDTO.class)))
            .thenReturn(responseFallo);

        // Act & Assert
        mockMvc.perform(post("/api/asistencias/marcar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(marcadoRequest)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.exitoso", is(false)))
            .andExpect(jsonPath("$.mensaje", is("Empleado no encontrado")));
    }

    @Test
    @WithMockUser
    @DisplayName("Marcar asistencia - Fuera del rango de ubicación")
    void testMarcarAsistenciaFueraDeRango() throws Exception {
        // Arrange
        marcadoRequest.setLatitud(-17.5000); // Coordenadas lejanas
        marcadoRequest.setLongitud(-66.3000);

        AsistenciaRegistroResponseDTO responseFallo = new AsistenciaRegistroResponseDTO();
        responseFallo.setExitoso(false);
        responseFallo.setMensaje("Fuera del rango de ubicación permitido");

        when(asistenciaService.marcarAsistencia(any(AsistenciaMarcadoRequestDTO.class)))
            .thenReturn(responseFallo);

        // Act & Assert
        mockMvc.perform(post("/api/asistencias/marcar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(marcadoRequest)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.exitoso", is(false)))
            .andExpect(jsonPath("$.mensaje", containsString("rango")));
    }

    @Test
    @WithMockUser
    @DisplayName("Marcar asistencia - Ubicación no existe")
    void testMarcarAsistenciaUbicacionNoExiste() throws Exception {
        // Arrange
        marcadoRequest.setIdUbicacion(999);

        AsistenciaRegistroResponseDTO responseFallo = new AsistenciaRegistroResponseDTO();
        responseFallo.setExitoso(false);
        responseFallo.setMensaje("Ubicación no encontrada");

        when(asistenciaService.marcarAsistencia(any(AsistenciaMarcadoRequestDTO.class)))
            .thenReturn(responseFallo);

        // Act & Assert
        mockMvc.perform(post("/api/asistencias/marcar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(marcadoRequest)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.exitoso", is(false)))
            .andExpect(jsonPath("$.mensaje", is("Ubicación no encontrada")));
    }

    @Test
    @WithMockUser
    @DisplayName("Marcar asistencia - Intento de marcado duplicado")
    void testMarcarAsistenciaMarcadoDuplicado() throws Exception {
        // Arrange
        AsistenciaRegistroResponseDTO responseFallo = new AsistenciaRegistroResponseDTO();
        responseFallo.setExitoso(false);
        responseFallo.setMensaje("Ya existe un marcado de entrada para hoy");

        when(asistenciaService.marcarAsistencia(any(AsistenciaMarcadoRequestDTO.class)))
            .thenReturn(responseFallo);

        // Act & Assert
        mockMvc.perform(post("/api/asistencias/marcar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(marcadoRequest)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.exitoso", is(false)))
            .andExpect(jsonPath("$.mensaje", containsString("Ya existe")));
    }

    @Test
    @WithMockUser
    @DisplayName("Marcar asistencia - Fuera de horario")
    void testMarcarAsistenciaFueraDeHorario() throws Exception {
        // Arrange
        AsistenciaRegistroResponseDTO responseFallo = new AsistenciaRegistroResponseDTO();
        responseFallo.setExitoso(false);
        responseFallo.setMensaje("Marcado fuera del horario permitido");

        when(asistenciaService.marcarAsistencia(any(AsistenciaMarcadoRequestDTO.class)))
            .thenReturn(responseFallo);

        // Act & Assert
        mockMvc.perform(post("/api/asistencias/marcar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(marcadoRequest)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.exitoso", is(false)))
            .andExpect(jsonPath("$.mensaje", containsString("horario")));
    }

    @Test
    @WithMockUser
    @DisplayName("Marcar asistencia - RuntimeException en servicio")
    void testMarcarAsistenciaRuntimeException() throws Exception {
        // Arrange
        when(asistenciaService.marcarAsistencia(any(AsistenciaMarcadoRequestDTO.class)))
            .thenThrow(new RuntimeException("Error interno del servidor"));

        // Act & Assert
        mockMvc.perform(post("/api/asistencias/marcar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(marcadoRequest)))
            .andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.exitoso", is(false)))
            .andExpect(jsonPath("$.mensaje", containsString("Error al marcar asistencia")));
    }

/*     @Test
    @WithMockUser
    @DisplayName("Marcar asistencia - Request sin idEmpleado")
    void testMarcarAsistenciaSinIdEmpleado() throws Exception {
        // Arrange
        marcadoRequest.setIdEmpleado(null);

        // Act & Assert
        mockMvc.perform(post("/api/asistencias/marcar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(marcadoRequest)))
            .andExpect(status().isBadRequest());

        verify(asistenciaService, never()).marcarAsistencia(any());
    } */

/*     @Test
    @WithMockUser
    @DisplayName("Marcar asistencia - Request sin coordenadas")
    void testMarcarAsistenciaSinCoordenadas() throws Exception {
        // Arrange
        marcadoRequest.setLatitud(null);
        marcadoRequest.setLongitud(null);

        // Act & Assert
        mockMvc.perform(post("/api/asistencias/marcar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(marcadoRequest)))
            .andExpect(status().isBadRequest());

        verify(asistenciaService, never()).marcarAsistencia(any());
    } */

/*     @Test
    @WithMockUser
    @DisplayName("Marcar asistencia - Coordenadas inválidas (fuera de rango)")
    void testMarcarAsistenciaCoordenadasInvalidas() throws Exception {
        // Arrange - Latitud fuera de rango (-90 a 90)
        marcadoRequest.setLatitud(100.0);
        marcadoRequest.setLongitud(200.0);

        // Act & Assert
        mockMvc.perform(post("/api/asistencias/marcar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(marcadoRequest)))
            .andExpect(status().isBadRequest());
    } */

    /* @Test
    @WithMockUser
    @DisplayName("Marcar asistencia - Request body vacío")
    void testMarcarAsistenciaBodyVacio() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/asistencias/marcar")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isBadRequest());

        verify(asistenciaService, never()).marcarAsistencia(any());
    } */

    @Test
    @WithMockUser
    @DisplayName("Marcar asistencia - JSON inválido")
    void testMarcarAsistenciaJsonInvalido() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/asistencias/marcar")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{invalid json"))
            .andExpect(status().isBadRequest());

        verify(asistenciaService, never()).marcarAsistencia(any());
    }

/*     @Test
    @WithMockUser
    @DisplayName("Marcar asistencia - idEmpleado negativo")
    void testMarcarAsistenciaIdEmpleadoNegativo() throws Exception {
        // Arrange
        marcadoRequest.setIdEmpleado(-1);

        // Act & Assert
        mockMvc.perform(post("/api/asistencias/marcar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(marcadoRequest)))
            .andExpect(status().isBadRequest());
    } */

   /*  @Test
    @WithMockUser
    @DisplayName("Marcar asistencia - Verificar estructura completa de respuesta exitosa")
    void testMarcarAsistenciaEstructuraRespuesta() throws Exception {
        // Arrange
        when(asistenciaService.marcarAsistencia(any(AsistenciaMarcadoRequestDTO.class)))
            .thenReturn(responseExitoso);

        // Act & Assert
        mockMvc.perform(post("/api/asistencias/marcar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(marcadoRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.exitoso", notNullValue()))
            .andExpect(jsonPath("$.mensaje", notNullValue()))
            .andExpect(jsonPath("$.tipoMarcado", notNullValue()))
            .andExpect(jsonPath("$.horaMarcado", notNullValue()))
            .andExpect(jsonPath("$.idAsistencia", notNullValue()));
    }
 */
    @Test
    @WithMockUser
    @DisplayName("Marcar asistencia - Múltiples marcados en diferentes ubicaciones")
    void testMarcarAsistenciaMultiplesUbicaciones() throws Exception {
        // Arrange - Primera ubicación
        when(asistenciaService.marcarAsistencia(any(AsistenciaMarcadoRequestDTO.class)))
            .thenReturn(responseExitoso);

        // Act & Assert - Ubicación 1
        mockMvc.perform(post("/api/asistencias/marcar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(marcadoRequest)))
            .andExpect(status().isOk());

        // Arrange - Segunda ubicación
        marcadoRequest.setIdUbicacion(2);
        marcadoRequest.setLatitud(-17.4000);
        marcadoRequest.setLongitud(-66.1600);

        // Act & Assert - Ubicación 2
        mockMvc.perform(post("/api/asistencias/marcar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(marcadoRequest)))
            .andExpect(status().isOk());

        verify(asistenciaService, times(2))
            .marcarAsistencia(any(AsistenciaMarcadoRequestDTO.class));
    }

/*     @Test
    @DisplayName("Marcar asistencia - Sin autenticación")
    void testMarcarAsistenciaSinAutenticacion() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/asistencias/marcar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(marcadoRequest)))
            .andExpect(status().isUnauthorized());

        verify(asistenciaService, never()).marcarAsistencia(any());
    } */

    @Test
    @WithMockUser
    @DisplayName("Marcar asistencia - Empleado inactivo")
    void testMarcarAsistenciaEmpleadoInactivo() throws Exception {
        // Arrange
        AsistenciaRegistroResponseDTO responseFallo = new AsistenciaRegistroResponseDTO();
        responseFallo.setExitoso(false);
        responseFallo.setMensaje("El empleado está inactivo");

        when(asistenciaService.marcarAsistencia(any(AsistenciaMarcadoRequestDTO.class)))
            .thenReturn(responseFallo);

        // Act & Assert
        mockMvc.perform(post("/api/asistencias/marcar")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(marcadoRequest)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.exitoso", is(false)))
            .andExpect(jsonPath("$.mensaje", containsString("inactivo")));
    }
}