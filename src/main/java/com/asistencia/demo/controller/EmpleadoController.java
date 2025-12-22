package com.asistencia.demo.controller;

import com.asistencia.demo.dto.asistencia.AsistenciaResponseDTO;
import com.asistencia.demo.dto.empleado.EmpleadoCompletoDDTO;
import com.asistencia.demo.dto.empleado.EmpleadoCompletoDTO;
import com.asistencia.demo.dto.empleado.EmpleadoCreateDTO;
import com.asistencia.demo.dto.empleado.EmpleadoReporteDTO;
import com.asistencia.demo.dto.empleado.EmpleadoResponseDTO;
import com.asistencia.demo.dto.empleado.EmpleadoUbicacionUpdateDTO;
import com.asistencia.demo.dto.empleado.EmpleadoUpdateDTO;
import com.asistencia.demo.dto.horario.HorarioResponseDTO;
import com.asistencia.demo.dto.imagen.ImagenResponseDTO;
import com.asistencia.demo.model.Empleado;
import com.asistencia.demo.model.Horario;
import com.asistencia.demo.repository.EmpleadoRepository;
import com.asistencia.demo.service.AsistenciaService;
import com.asistencia.demo.service.EmpleadoService;
import com.asistencia.demo.service.HorarioService;
import com.asistencia.demo.service.ImagenService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
/**
 * Controlador REST para la gestión de empleados en el sistema de asistencia.
 * Proporciona endpoints para crear, obtener, actualizar, eliminar y listar empleados.
 * 
 * @author Alfredo Lazaro
 * @version 1.0
 * @since 2025
 */
@RestController
@RequestMapping("/api/empleados")
@Tag(name = "Gestión de Empleados", description = "Operaciones CRUD para la gestión de empleados en el sistema")
public class EmpleadoController {
    
    //INYECTAR EL SERVICE
    @Autowired
    private EmpleadoService empleadoService;
    @Autowired
    private HorarioService horarioService;
    @Autowired
    private ImagenService imagenService;
    @Autowired
    private AsistenciaService asistenciaService;
    @Autowired
    private EmpleadoRepository empleadoRepository;
    //CREAR Empleado
    @Operation(
        summary = "Crear un nuevo empleado",
        description = "Registra un nuevo empleado en el sistema. Requiere autenticación de administrador.",
        tags = {"Gestión de Empleados"}
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Empleado creado exitosamente",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = EmpleadoResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Datos de entrada inválidos",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = Map.class)
            )
        ),
        @ApiResponse(
            responseCode = "403",
            description = "No autorizado - Se requieren permisos de administrador",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = Map.class)
            )
        )
    })
    @Parameters({
        @Parameter(
            name = "X-Admin-Id",
            description = "ID del administrador que realiza la operación",
            required = true,
            example = "1"
        )
    })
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
    
    @Operation(
        summary = "Obtener empleado por ID",
        description = "Recupera la información de un empleado específico utilizando su ID único."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Empleado encontrado exitosamente",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = EmpleadoResponseDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Empleado no encontrado",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = Map.class)
            )
        )
    })
    @GetMapping("/{id}")
    public ResponseEntity<EmpleadoResponseDTO> obtenerEmpleado(@PathVariable Integer id) {
        EmpleadoResponseDTO response = empleadoService.obtenerEmpleado(id);
        return ResponseEntity.ok(response);
    }
    
    @Operation(
        summary = "Listar todos los empleados",
        description = "Recupera una lista paginada de todos los empleados registrados en el sistema."
    )
    @ApiResponse(
        responseCode = "200",
        description = "Lista de empleados recuperada exitosamente",
        content = @Content(
            mediaType = MediaType.APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = EmpleadoResponseDTO[].class)
        )
    )
    @GetMapping
    public ResponseEntity<List<EmpleadoResponseDTO>> listarEmpleados() {
        List<EmpleadoResponseDTO> response = empleadoService.listarEmpleados();
        return ResponseEntity.ok(response);
    }
    @Operation(
        summary = "Listar empleados Completo",
        description = "Recupera una lista de todos los empleados incluyendo su información completa, horarios asignados y datos relacionados."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Lista completa de empleados recuperada exitosamente",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = EmpleadoCompletoDTO[].class)
            )
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Error interno del servidor al procesar la solicitud"
        )
    })
    @GetMapping("/all")
    public ResponseEntity<List<EmpleadoCompletoDTO>> listarEmpleadosTodo() {
        List<EmpleadoCompletoDTO> response = empleadoService.listarEmpleadosCompletos();
        for(EmpleadoCompletoDTO em:response){
            List<HorarioResponseDTO> resHo=horarioService.obtenerHorariosPorEmpleado(em.getIdUsuario());
            //agregar horario a EmpleadoCompleto
            em.setHorarios(resHo);
            List<ImagenResponseDTO> imagenes = imagenService.findByEmpleado(em.getIdUsuario());
            List<String> urls = imagenes.stream()
                    .map(ImagenResponseDTO::getUrlDescarga)
                    .collect(Collectors.toList());

            em.setUrlImagenes(urls);
            /* List<AsistenciaResponseDTO> asist=asistenciaService.findByEmpleado(em.getIdUsuario());
            em.setAsistencias(asist); */
            //em.setIdUbicacion();
        }
        return ResponseEntity.ok(response);
    }
    @GetMapping("/alldescrip")
    public ResponseEntity<List<EmpleadoCompletoDDTO>> listarEmpleadosTodoDescriptores() {
        List<EmpleadoCompletoDTO> response = empleadoService.listarEmpleadosCompletos();
        List<EmpleadoCompletoDDTO> res=new ArrayList<>();
        for(EmpleadoCompletoDTO em:response){
            EmpleadoCompletoDDTO act=new EmpleadoCompletoDDTO();
            act.setIdUsuario(em.getIdUsuario());
            act.setNombre(em.getNombre());
            act.setApellido(em.getApellido());
            act.setEmail(em.getEmail());
            act.setcedulaIdentidad(em.getcedulaIdentidad());
            act.setCargo(em.getCargo());
            act.setActivo(em.getActivo());
            act.setTelefono(em.getTelefono());
            List<HorarioResponseDTO> resHo=horarioService.obtenerHorariosPorEmpleado(em.getIdUsuario());
            //agregar horario a EmpleadoCompleto
            act.setHorarios(resHo);
            List<ImagenResponseDTO> imagenes = imagenService.findByEmpleado(em.getIdUsuario());
            //List<Pair<String, Integer>> urls=new ArrayList<>();
            /* for(ImagenResponseDTO im:imagenes){
                Pair<String,Integer> ac=Pair.of(
                    im.getUrlDescarga(),
                    im.getIdDescriptor() == null ? -1:im.getIdDescriptor()
                );
                urls.add(ac);
            } */

            act.setUrlImagenesDescr(imagenes);
            /* List<AsistenciaResponseDTO> asist=asistenciaService.findByEmpleado(em.getIdUsuario());
            em.setAsistencias(asist); */
            act.setIdUbicacion(em.getIdUbicacion());
            res.add(act);
        }
        return ResponseEntity.ok(res);
    }
    @Parameter(
            name = "fecha",
            required = true,
            example = "2025-11-12"
        )
    @GetMapping("/allreporte")
    public ResponseEntity<List<EmpleadoReporteDTO>> listarEmpleadoReporte(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        List<EmpleadoCompletoDTO> response = empleadoService.listarEmpleadosCompletos();
        List<EmpleadoReporteDTO> res=new ArrayList<>();

        for(EmpleadoCompletoDTO em:response){
            EmpleadoReporteDTO act=new EmpleadoReporteDTO();
            act.setIdUsuario(em.getIdUsuario());
            act.setNombre(em.getNombre());
            act.setApellido(em.getApellido());
            act.setEmail(em.getEmail());
            act.setcedulaIdentidad(em.getcedulaIdentidad());
            act.setCargo(em.getCargo());
            act.setActivo(em.getActivo());
            act.setTelefono(em.getTelefono());
            List<HorarioResponseDTO> resHo=horarioService.obtenerHorariosPorEmpleado(em.getIdUsuario());
            //agregar horario a EmpleadoCompleto
            act.setHorarios(resHo);
            Empleado emp=empleadoService.findById(em.getIdUsuario());
            List<Horario> horariosDelDia = horarioService.obtenerHorariosDelDia(emp, fecha);
            // Si no tiene horarios para este día, saltar
            if (horariosDelDia.isEmpty()) {
                continue;
            }
            List<AsistenciaResponseDTO> asist=asistenciaService.findByEmpleadoAndFecha(em.getIdUsuario(), fecha);
            act.setAsistencias(asist);
            res.add(act);
        }
        return ResponseEntity.ok(res);
    }
    @Operation(
        summary = "Listar empleados activos",
        description = "Recupera una lista de todos los empleados que tienen estado activo en el sistema."
    )
    @ApiResponse(
        responseCode = "200",
        description = "Lista de empleados activos recuperada exitosamente",
        content = @Content(
            mediaType = MediaType.APPLICATION_JSON_VALUE,
            schema = @Schema(implementation = EmpleadoResponseDTO[].class)
        )
    )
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
    @Operation(
        summary = "Actualizar información de contacto del empleado",
        description = "Permite actualizar los campos de teléfono, cargo y estado activo/inactivo de un empleado. Requiere permisos de administrador."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Empleado actualizado exitosamente",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = EmpleadoResponseDTO.class)
            )
        ),
        
        @ApiResponse(
            responseCode = "403",
            description = "No autorizado - Se requieren permisos de administrador",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = Map.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Empleado no encontrado"
        )
    })
    @Parameters({
        @Parameter(
            name = "X-Admin-Id",
            description = "ID del administrador que realiza la operación",
            required = true,
            example = "1"
        ),
        @Parameter(
            name = "id",
            description = "ID único del empleado a actualizar",
            required = true,
            example = "2"
        )
    })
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
     @Operation(
        summary = "Eliminar empleado",
        description = "Elimina (desactiva) un empleado del sistema. Esta operación es reversible marcando el empleado como inactivo. Requiere permisos de administrador.",
        tags = {"Gestión de Empleados"}
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "204",
            description = "Empleado eliminado exitosamente - No content"
        ),
        @ApiResponse(
            responseCode = "403",
            description = "No autorizado - Se requieren permisos de administrador",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = Map.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Empleado no encontrado",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = Map.class)
            )
        )
    })
    @Parameters({
        @Parameter(
            name = "X-Admin-Id",
            description = "ID del administrador que realiza la operación",
            required = true,
            example = "1"
        ),
        @Parameter(
            name = "id",
            description = "ID único del empleado a eliminar",
            required = true,
            example = "2"
        )
    })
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
     @Operation(
        summary = "Buscar empleados por cargo",
        description = "Recupera una lista de empleados que tienen el cargo especificado. La búsqueda es case-insensitive y parcial."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Búsqueda completada exitosamente",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = EmpleadoResponseDTO[].class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Parámetro de búsqueda inválido"
        )
    })
    @GetMapping("/cargo/{cargo}")
    public ResponseEntity<List<EmpleadoResponseDTO>> buscarPorCargo(@PathVariable String cargo) {
        List<EmpleadoResponseDTO> response = empleadoService.buscarPorCargo(cargo);
        return ResponseEntity.ok(response);
    }
    /**
     * Actualiza la ubicación asignada de un empleado
     * PATCH /api/empleados/{idEmpleado}/ubicacion
     * 
     * Body ejemplo:
     * {
     *   "idUbicacion": 5
     * }
     */
    @Operation(
        summary = "Actualizar ubicación del empleado",
        description = "Asigna o actualiza la ubicación asociada a un empleado"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Ubicación actualizada exitosamente"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Empleado o ubicación no encontrado"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Datos inválidos"
        )
    })
    @PatchMapping("/{idEmpleado}/ubicacion")
    public ResponseEntity<?> actualizarUbicacionEmpleado(
            @PathVariable Integer idEmpleado,
            @RequestBody @Valid EmpleadoUbicacionUpdateDTO request) {
        try {
            empleadoService.actualizarUbicacion(idEmpleado, request.getIdUbicacion());
            
            Map<String, String> response = new HashMap<>();
            response.put("mensaje", "Ubicación del empleado actualizada exitosamente");
            response.put("idEmpleado", idEmpleado.toString());
            response.put("idUbicacion", request.getIdUbicacion().toString());
            
            return ResponseEntity.ok(response);
            
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Elimina la ubicación asignada de un empleado
     * DELETE /api/empleados/{idEmpleado}/ubicacion
     */
    @Operation(
        summary = "Eliminar ubicación del empleado",
        description = "Remueve la ubicación asociada a un empleado (la deja en null)"
    )
    @DeleteMapping("/{idEmpleado}/ubicacion")
    public ResponseEntity<?> eliminarUbicacionEmpleado(@PathVariable Integer idEmpleado) {
        try {
            Empleado empleado = empleadoRepository.findById(idEmpleado)
                    .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
            
            empleado.setUbicacion(null);
            empleadoRepository.save(empleado);
            
            Map<String, String> response = new HashMap<>();
            response.put("mensaje", "Ubicación del empleado eliminada exitosamente");
            
            return ResponseEntity.ok(response);
            
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}