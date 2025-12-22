package com.asistencia.demo.controller;

import com.asistencia.demo.dto.empleado.EmpleadoCompletoResponseDTO;
import com.asistencia.demo.dto.horario.HorarioRequestDTO;
import com.asistencia.demo.dto.horario.HorarioResponseDTO;
import com.asistencia.demo.dto.imagen.ImagenResponseDTO;
import com.asistencia.demo.model.Empleado;
import com.asistencia.demo.repository.EmpleadoRepository;
import com.asistencia.demo.service.HorarioService;
import com.asistencia.demo.service.ImagenService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Controlador para operaciones masivas de empleados
 * tengo que decir que este endpoint me hace sentir incomodo pero en el frontend les parece util asi que aqui esta
 */
@RestController
@RequestMapping("/api/empleados")
@CrossOrigin(origins = "*")
@Tag(
    name = "Configuración Masiva de Empleados",
    description = "Endpoint para configurar empleados en una sola operación. " +
                  "Permite asignar horarios y subir múltiples imágenes simultáneamente"
)
public class EmpleadoMasivoController {

    @Autowired
    private HorarioService horarioService;
    
    @Autowired
    private ImagenService imagenService;
    
    @Autowired
    private EmpleadoRepository empleadoRepository;
    
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Configura un empleado completo con horarios e imágenes
     * POST /api/empleados/{idEmpleado}/configurar-completo
     * 
     * Form-data:
     * - idAdministrador: ID del administrador (text)
     * - horarios: JSON array de horarios (text)
     * - imagenes: archivos de imagen (multiple files)
     * 
     * Ejemplo de horarios JSON:
      [
        {
          "diaSemana": "LUNES",
          "horaEntrada": "08:00",
          "horaSalida": "12:00",
          "toleranciaMinutos": 15,
          "idEmpleado": 2
        }
      ]
     */
    @Operation(
        summary = "Configurar empleado completo con horarios e imágenes",
        description = "Realiza una configuración completa de un empleado en una sola operación. " +
                      "Permite:\n" +
                      "- Crear múltiples horarios para el empleado\n" +
                      "- Subir múltiples imágenes de referencia\n" +
                      "- Procesar ambas operaciones de forma atómica\n\n" +
                      "**Nota importante**: Los horarios se envían como JSON string en el campo 'horarios', " +
                      "y las imágenes como archivos en el campo 'imagenes'. " +
                      "Si alguna operación falla parcialmente, se devuelve un código 206 (Partial Content) "
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Empleado configurado exitosamente con todos los horarios e imágenes",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = EmpleadoCompletoResponseDTO.class),
                examples = @ExampleObject(
                    name = "Configuración exitosa",
                    value = "{\n" +
                            "  \"exitoso\": true,\n" +
                            "  \"mensaje\": \"Empleado configurado exitosamente: 5 horarios y 3 imágenes\",\n" +
                            "  \"idEmpleado\": 2,\n" +
                            "  \"nombreEmpleado\": \"Juan Pérez\",\n" +
                            "  \"horariosCreados\": [\n" +
                            "    {\n" +
                            "      \"idHorario\": 1,\n" +
                            "      \"diaSemana\": \"LUNES\",\n" +
                            "      \"horaEntrada\": \"08:00\",\n" +
                            "      \"horaSalida\": \"17:00\",\n" +
                            "      \"toleranciaMinutos\": 15\n" +
                            "    }\n" +
                            "  ],\n" +
                            "  \"imagenesSubidas\": [\n" +
                            "    {\n" +
                            "      \"idImagen\": 1,\n" +
                            "      \"nombreArchivo\": \"foto1.jpg\",\n" +
                            "      \"url\": \"/uploads/empleado_2_foto1.jpg\"\n" +
                            "    }\n" +
                            "  ],\n" +
                            "  \"errores\": []\n" +
                            "}"
                )
            )
        ),
        @ApiResponse(
            responseCode = "206",
            description = "Configuración parcialmente exitosa - Algunos elementos se procesaron correctamente pero otros fallaron",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = EmpleadoCompletoResponseDTO.class),
                examples = @ExampleObject(
                    name = "Éxito parcial",
                    value = "{\n" +
                            "  \"exitoso\": false,\n" +
                            "  \"mensaje\": \"Configuración completada con algunos errores\",\n" +
                            "  \"idEmpleado\": 2,\n" +
                            "  \"nombreEmpleado\": \"Juan Pérez\",\n" +
                            "  \"horariosCreados\": [...],\n" +
                            "  \"imagenesSubidas\": [],\n" +
                            "  \"errores\": [\n" +
                            "    \"Error al procesar imágenes: Formato no soportado\"\n" +
                            "  ]\n" +
                            "}"
                )
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Error en la solicitud - Datos inválidos o empleado no encontrado",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = EmpleadoCompletoResponseDTO.class),
                examples = @ExampleObject(
                    name = "Error de validación",
                    value = "{\n" +
                            "  \"exitoso\": false,\n" +
                            "  \"mensaje\": \"Error al configurar empleado: Empleado no encontrado\",\n" +
                            "  \"errores\": [\"Empleado no encontrado\"]\n" +
                            "}"
                )
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Empleado no encontrado con el ID proporcionado",
            content = @Content(mediaType = "application/json")
        )
    })
    @PostMapping(value="/{idEmpleado}/configurar-completo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<EmpleadoCompletoResponseDTO> configurarEmpleadoCompleto(
            @PathVariable Integer idEmpleado,
            @RequestParam Integer idAdministrador,
            @Parameter(
                description = "Lista de horarios en formato JSON string. (quitar palabras list,orderedmap)",
                required = false,
                content = @Content(
                    mediaType = "application/json", // Indica que el contenido interno es JSON
                    schema = @Schema(type = "string"), // Indica que el tipo de valor es String
                    examples = @ExampleObject( // Usamos ExampleObject para el ejemplo
                        value = "[\n" + // Aquí va tu ejemplo JSON
                                " {\n" + 
                                " \"diaSemana\": \"LUNES\",\n" +
                                " \"horaEntrada\": \"08:00\",\n" +
                                " \"horaSalida\": \"17:00\",\n" +
                                " \"toleranciaMinutos\": 15\n" +
                                " },\n" +
                                " {\n" +
                                " \"diaSemana\": \"MARTES\",\n" +
                                " \"horaEntrada\": \"08:00\",\n" +
                                " \"horaSalida\": \"17:00\",\n" +
                                " \"toleranciaMinutos\": 15\n" +
                                " }\n" +
                                "]"
                    )
                )
            )
            @RequestParam(required = false) String horarios,
            @RequestPart(value = "imagenes", required = false) MultipartFile[] imagenes) {
        
        EmpleadoCompletoResponseDTO response = new EmpleadoCompletoResponseDTO();
        
        try {
            // Validar empleado
            Empleado empleado = empleadoRepository.findById(idEmpleado)
                    .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
            
            response.setIdEmpleado(idEmpleado);
            response.setNombreEmpleado(empleado.getNombre() + " " + empleado.getApellido());
            
            // Procesar horarios si se enviaron
            if (horarios != null && !horarios.trim().isEmpty()) {
                try {
                    List<HorarioRequestDTO> horariosDTO = objectMapper.readValue(
                        horarios, 
                        new TypeReference<List<HorarioRequestDTO>>() {}
                    );
                    
                    // Establecer el idEmpleado en cada horario
                    horariosDTO.forEach(h -> h.setIdEmpleado(idEmpleado));
                    
                    List<HorarioResponseDTO> horariosCreados = 
                        horarioService.crearHorariosMasivos(horariosDTO, idAdministrador);
                    
                    response.setHorariosCreados(horariosCreados);
                    
                } catch (Exception e) {
                    response.agregarError("Error al procesar horarios: " + e.getMessage());
                }
            }
            
            // Procesar imágenes si se enviaron
            if (imagenes != null && imagenes.length > 0) {
                try {
                    List<ImagenResponseDTO> imagenesSubidas = 
                        imagenService.subirImagenesMasivas(imagenes, idEmpleado);
                    
                    response.setImagenesSubidas(imagenesSubidas);
                    
                } catch (Exception e) {
                    response.agregarError("Error al procesar imágenes: " + e.getMessage());
                }
            }
            
            // Construir mensaje final
            if (!response.tieneErrores()) {
                response.setMensaje(String.format(
                    "Empleado configurado exitosamente: %d horarios y %d imágenes",
                    response.getHorariosCreados().size(),
                    response.getImagenesSubidas().size()
                ));
                response.setExitoso(true);
                return ResponseEntity.ok(response);
            } else {
                response.setMensaje("Configuración completada con algunos errores");
                response.setExitoso(false);
                return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT).body(response);
            }
            
        } catch (Exception e) {
            response.setExitoso(false);
            response.setMensaje("Error al configurar empleado: " + e.getMessage());
            response.agregarError(e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}