package com.asistencia.demo.controller;

import com.asistencia.demo.dto.horario.HorarioRequestDTO;
import com.asistencia.demo.dto.horario.HorarioResponseDTO;
import com.asistencia.demo.model.DiaSemana;
import com.asistencia.demo.service.HorarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@RestController
@RequestMapping("/api/supervisor/horarios")
@Tag(name = "Gestión de Horarios", description = "Permite crear, actualizar, eliminar y consultar horarios de trabajo.")
public class HorarioController {
    
    @Autowired
    private HorarioService horarioService;
    
    @Operation(
        summary = "Crear un nuevo horario",
        description = "Permite a un administrador crear un horario de trabajo para un empleado específico. " +
                      "Se debe especificar el día de la semana, hora de entrada, hora de salida y tolerancia en minutos."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Horario creado exitosamente",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = HorarioResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Datos inválidos en la solicitud (validación fallida)",
            content = @Content(mediaType = "application/json")
        )/*,
        @ApiResponse(
            responseCode = "404",
            description = "Empleado o administrador no encontrado",
            content = @Content(mediaType = "application/json")
        ) ,
        @ApiResponse(
            responseCode = "409",
            description = "Ya existe un horario para ese empleado en el día especificado",
            content = @Content(mediaType = "application/json")
        ) */
    })
    @PostMapping
    public ResponseEntity<HorarioResponseDTO> crearHorario( @Valid
            @RequestBody HorarioRequestDTO horarioDTO,
            @RequestHeader("X-Admin-Id") Integer idAdministrador) {
        
        HorarioResponseDTO response = horarioService.crearHorario(horarioDTO, idAdministrador);
        return ResponseEntity.ok(response);
    }
    
    @Operation(summary = "Actualizar un horario existente", 
        description = "Permite a un administrador modificar un horario")
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Horario actualizado exitosamente",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = HorarioResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Datos inválidos en la solicitud",
            content = @Content(mediaType = "application/json")
        )/* ,
        @ApiResponse(
            responseCode = "404",
            description = "Horario no encontrado",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Sin permisos para modificar este horario",
            content = @Content(mediaType = "application/json")
        ) */
    })
    @PutMapping("/{idHorario}")
    public ResponseEntity<HorarioResponseDTO> actualizarHorario(
            @PathVariable Integer idHorario,
            @Valid @RequestBody HorarioRequestDTO horarioDTO,
            @RequestHeader("X-Admin-Id") Integer idAdministrador) {
        
        HorarioResponseDTO response = horarioService.actualizarHorario(idHorario, horarioDTO, idAdministrador);
        return ResponseEntity.ok(response);
    }
    
    @Operation(summary = "Eliminar un horario", description = "Permite a un administrador eliminar un horario existente")
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Horario eliminado exitosamente"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Horario no encontrado",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Sin permisos para eliminar este horario",
            content = @Content(mediaType = "application/json")
        )
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{idHorario}")
    public ResponseEntity<?> eliminarHorario(
            @PathVariable Integer idHorario,
            @RequestHeader("X-Admin-Id") Integer idAdministrador) {
        
        horarioService.eliminarHorario(idHorario, idAdministrador);
        return ResponseEntity.ok().build();
    }
    
    @Operation(
        summary = "Obtener horarios de un empleado",
        description = "Devuelve todos los horarios asignados a un empleado específico, ordenados por día de la semana. " +
                      "Útil para consultar la agenda completa de un trabajador."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Lista de horarios obtenida exitosamente",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = HorarioResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Empleado no encontrado",
            content = @Content(mediaType = "application/json")
        )
    })
    @GetMapping("/empleado/{idEmpleado}")
    public ResponseEntity<List<HorarioResponseDTO>> obtenerHorariosEmpleado(@PathVariable Integer idEmpleado) {
        List<HorarioResponseDTO> horarios = horarioService.obtenerHorariosPorEmpleado(idEmpleado);
        return ResponseEntity.ok(horarios);
    }
    /**
     * Crea múltiples horarios para un empleado
     * POST /api/horarios/masivos
     * 
     * Body ejemplo:
     * {
     *   "idAdministrador": 1,
     *   "horarios": [
           {
            "diaSemana": "LUNES",
            "horaEntrada": "05:00",
            "horaSalida": "12:00",
            "toleranciaMinutos": 15,
            "idEmpleado": 9
            },
            {
            "diaSemana": "MARTES",
            "horaEntrada": "09:00",
            "horaSalida": "15:00",
            "toleranciaMinutos": 15,
            "idEmpleado": 9
            },
            {
            "diaSemana": "MIERCOLES",
            "horaEntrada": "09:00",
            "horaSalida": "19:00",
            "toleranciaMinutos": 15,
            "idEmpleado": 9
            }
            ]
        * }
        */
    @Operation(
        summary = "Crear múltiples horarios de forma masiva",
        description = "Permite crear varios horarios para un empleado en una sola operación. " +
                      "Ideal para configurar toda la semana laboral de un empleado de una vez. "
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "Horarios creados exitosamente",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    name = "Respuesta exitosa",
                    value = "{\n" +
                            "  \"mensaje\": \"Se crearon 3 horarios exitosamente\",\n" +
                            "  \"horarios\": [...],\n" +
                            "  \"total\": 3\n" +
                            "}"
                )
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Error en los datos proporcionados",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    name = "Error de validación",
                    value = "{\n" +
                            "  \"error\": \"Error al crear horarios: Formato de hora inválido\"\n" +
                            "}"
                )
            )
        )
    })
    @PostMapping("/masivos")
    public ResponseEntity<?> crearHorariosMasivos(
        @RequestParam Integer idAdministrador,
        @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Lista de horarios a crear",
                required = true,
                content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(
                        name = "Ejemplo creación masiva",
                        value = "{\n" +
                                "  \"horarios\": [\n" +
                                "    {\n" +
                                "      \"diaSemana\": \"LUNES\",\n" +
                                "      \"horaEntrada\": \"08:00\",\n" +
                                "      \"horaSalida\": \"17:00\",\n" +
                                "      \"toleranciaMinutos\": 15,\n" +
                                "      \"idEmpleado\": 9\n" +
                                "    },\n" +
                                "    {\n" +
                                "      \"diaSemana\": \"MARTES\",\n" +
                                "      \"horaEntrada\": \"08:00\",\n" +
                                "      \"horaSalida\": \"17:00\",\n" +
                                "      \"toleranciaMinutos\": 15,\n" +
                                "      \"idEmpleado\": 9\n" +
                                "    },\n" +
                                "    {\n" +
                                "      \"diaSemana\": \"MIERCOLES\",\n" +
                                "      \"horaEntrada\": \"08:00\",\n" +
                                "      \"horaSalida\": \"17:00\",\n" +
                                "      \"toleranciaMinutos\": 15,\n" +
                                "      \"idEmpleado\": 9\n" +
                                "    }\n" +
                                "  ]\n" +
                                "}"
                    )
                )
            )
        @RequestBody Map<String, Object> request) {
            try {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> horariosData = (List<Map<String, Object>>) request.get("horarios");
                
                List<HorarioRequestDTO> horariosDTO = horariosData.stream()
                .map(this::convertMapToHorarioDTO)
                .collect(Collectors.toList());
                
                List<HorarioResponseDTO> horariosCreados = 
                horarioService.crearHorariosMasivos(horariosDTO, idAdministrador);
                
                Map<String, Object> response = new HashMap<>();
                response.put("mensaje", "Se crearon " + horariosCreados.size() + " horarios exitosamente");
                response.put("horarios", horariosCreados);
                response.put("total", horariosCreados.size());
                
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al crear horarios: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    /**
     * Reemplaza todos los horarios de un empleado
     * PUT /api/horarios/empleado/{idEmpleado}/reemplazar
     */
    @Operation(summary = "Reemplazar horarios", description = "Te permite reemplazar todos los horarios de un empleado en una sola llamada")
    @PutMapping("/empleado/{idEmpleado}/reemplazar")
    public ResponseEntity<?> reemplazarHorariosEmpleado(
            @PathVariable Integer idEmpleado,
            @RequestHeader("X-Admin-Id") Integer idAdministrador,
            @RequestBody List<HorarioRequestDTO> horarios) {
        try {
            List<HorarioResponseDTO> horariosCreados = 
                horarioService.reemplazarHorariosEmpleado(idEmpleado, horarios, idAdministrador);
            
            Map<String, Object> response = new HashMap<>();
            response.put("mensaje", "Horarios reemplazados exitosamente");
            response.put("horarios", horariosCreados);
            response.put("total", horariosCreados.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al reemplazar horarios: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Método auxiliar para convertir Map a DTO
    private HorarioRequestDTO convertMapToHorarioDTO(Map<String, Object> map) {
        HorarioRequestDTO dto = new HorarioRequestDTO();
        dto.setDiaSemana(DiaSemana.valueOf((String) map.get("diaSemana")));
        dto.setHoraEntrada(LocalTime.parse((String) map.get("horaEntrada")));
        dto.setHoraSalida(LocalTime.parse((String) map.get("horaSalida")));
        dto.setToleranciaMinutos((Integer) map.get("toleranciaMinutos"));
        dto.setIdEmpleado((Integer) map.get("idEmpleado"));
        return dto;
    }
}