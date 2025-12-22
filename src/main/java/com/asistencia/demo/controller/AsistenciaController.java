package com.asistencia.demo.controller;

import com.asistencia.demo.dto.asistencia.*;
import com.asistencia.demo.service.AsistenciaService;

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Controlador REST para gestión de asistencias
 * Maneja el marcado automático, consultas y reportes de asistencia
 */
@RestController
@RequestMapping("/api/asistencias")
@CrossOrigin(origins = "*") // Ajusta según tus necesidades de seguridad
@Tag(name = "Gestion de Asistencia", description = "Operaciones de asistencias")
public class AsistenciaController {

    @Autowired
    private AsistenciaService asistenciaService;

    // ========== MARCADO AUTOMÁTICO DE ASISTENCIA ==========
    
    /**
     * Marca asistencia de forma automática (entrada o salida según contexto)
     * POST /api/asistencias/marcar
     * 
     * Body ejemplo:
     * {
     *   "idEmpleado": 1,
     *   "latitud": -17.3935,
     *   "longitud": -66.1570,
     *   "idUbicacion": 1
     * }
     */
    @Operation(
        summary = "Marcado de Asistencia",
        description = "Se marca la asistencia de forma automatica."
    )
    @PostMapping("/marcar")
    public ResponseEntity<AsistenciaRegistroResponseDTO> marcarAsistencia(
            @RequestBody AsistenciaMarcadoRequestDTO request) {
        try {
            AsistenciaRegistroResponseDTO response = asistenciaService.marcarAsistencia(request);
            
            if (response.isExitoso()) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest().body(response);
            }
        } catch (RuntimeException e) {
            AsistenciaRegistroResponseDTO errorResponse = 
                AsistenciaRegistroResponseDTO.error("Error al marcar asistencia: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    // ========== MARCADO MANUAL (Para administradores) ==========
    
    /**
     * Registra entrada de forma manual
     * POST /api/asistencias/entrada/manual
     */
    @Hidden
    @PostMapping("/entrada/manual")
    public ResponseEntity<AsistenciaRegistroResponseDTO> registrarEntradaManual(
            @RequestBody AsistenciaEntradaRequestDTO request) {
        try {
            AsistenciaRegistroResponseDTO response = asistenciaService.registrarEntradaManual(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            AsistenciaRegistroResponseDTO errorResponse = 
                AsistenciaRegistroResponseDTO.error("Error al registrar entrada: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    /**
     * Registra salida de forma manual
     * POST /api/asistencias/salida/manual
     */
    @Hidden
    @PostMapping("/salida/manual")
    public ResponseEntity<AsistenciaRegistroResponseDTO> registrarSalidaManual(
            @RequestBody AsistenciaSalidaRequestDTO request) {
        try {
            AsistenciaRegistroResponseDTO response = asistenciaService.registrarSalidaManual(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            AsistenciaRegistroResponseDTO errorResponse = 
                AsistenciaRegistroResponseDTO.error("Error al registrar salida: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    // ========== CONSULTAS BÁSICAS ==========
    
    /**
     * Obtiene todas las asistencias
     * GET /api/asistencias
     */
    @Operation(
        summary = "Obtener todas las asistencias",
        description = "Te devuelve todas las asistencia con id de usuarios que marcaron."
    )
    @GetMapping
    public ResponseEntity<List<AsistenciaResponseDTO>> obtenerTodasAsistencias() {
        List<AsistenciaResponseDTO> asistencias = asistenciaService.findAll();
        return ResponseEntity.ok(asistencias);
    }

    /**
     * Obtiene una asistencia por ID
     * GET /api/asistencias/{id}
     */
    @Operation(
        summary = "Obtiene una asistencia por su ID",
        description = "devuelve los datos de una asistencia por su id"
    )
    @GetMapping("/{id}")
    public ResponseEntity<AsistenciaResponseDTO> obtenerAsistenciaPorId(@PathVariable Integer id) {
        Optional<AsistenciaResponseDTO> asistencia = asistenciaService.findById(id);
        return asistencia
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Obtiene asistencias de un empleado
     * GET /api/asistencias/empleado/{idEmpleado}
     */
    @Operation(
        summary = "Listar las asistencias de un empleado con idEmpleado",
        description = "devuelve una lista de asistencias de un empleado."
    )
    @GetMapping("/empleado/{idEmpleado}")
    public ResponseEntity<List<AsistenciaResponseDTO>> obtenerAsistenciasPorEmpleado(
            @PathVariable Integer idEmpleado) {
        try {
            List<AsistenciaResponseDTO> asistencias = asistenciaService.findByEmpleado(idEmpleado);
            return ResponseEntity.ok(asistencias);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Obtiene asistencias de un empleado en una fecha específica
     * GET /api/asistencias/empleado/{idEmpleado}/fecha/{fecha}
     * Ejemplo: /api/asistencias/empleado/1/fecha/2025-10-30
     */
    @Operation(
        summary = "Listar las asistencias de un empleado con idEmpleado y fecha",
        description = "Devuelve una lista de asistencias del empleado y de la fecha."
    )
    @GetMapping("/empleado/{idEmpleado}/fecha/{fecha}")
    public ResponseEntity<List<AsistenciaResponseDTO>> obtenerAsistenciasPorEmpleadoYFecha(
            @PathVariable Integer idEmpleado,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        try {
            List<AsistenciaResponseDTO> asistencias = 
                asistenciaService.findByEmpleadoAndFecha(idEmpleado, fecha);
            return ResponseEntity.ok(asistencias);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Obtiene todas las asistencias de una fecha específica
     * GET /api/asistencias/fecha/{fecha}
     */
    @Operation(
        summary = "Obtiene todas las asistencias de una fecha específica",
        description = "Devuelve una lista de las asistencias de una fecha determinada"
    )
    @GetMapping("/fecha/{fecha}")
    public ResponseEntity<List<AsistenciaResponseDTO>> obtenerAsistenciasPorFecha(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        List<AsistenciaResponseDTO> asistencias = asistenciaService.findByFecha(fecha);
        return ResponseEntity.ok(asistencias);
    }

    /**
     * Obtiene asistencias en un rango de fechas
     * GET /api/asistencias/rango?inicio=2025-10-01&fin=2025-10-31
     */
    @Operation(
        summary = "Obtiene asistencias en un rango de fechas",
        description = "Devuelve todas las asistencias en un rango determinado FechaInicio y FechaFin."
    )
    @GetMapping("/rango")
    public ResponseEntity<List<AsistenciaResponseDTO>> obtenerAsistenciasPorRango(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        List<AsistenciaResponseDTO> asistencias = asistenciaService.findByRangoFechas(inicio, fin);
        return ResponseEntity.ok(asistencias);
    }

    /**
     * Obtiene resumen de asistencias de un empleado en un rango
     * GET /api/asistencias/empleado/{idEmpleado}/rango?inicio=2025-10-01&fin=2025-10-31
     */
    @Operation(
        summary = "Obtiene resumen de asistencias de un empleado en un rango",
        description = "Devuelve las asistencias de un empleado en un rango de fechas con idEmpleado, fechaInicion y fechaFin."
    )
    @GetMapping("/empleado/{idEmpleado}/rango")
    public ResponseEntity<List<AsistenciaResumenDTO>> obtenerResumenPorEmpleadoYRango(
            @PathVariable Integer idEmpleado,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        try {
            List<AsistenciaResumenDTO> resumen = 
                asistenciaService.findByEmpleadoAndRangoFechas(idEmpleado, inicio, fin);
            return ResponseEntity.ok(resumen);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ========== VALIDACIONES Y VERIFICACIONES ==========
    
    /**
     * Verifica si un empleado ya marcó asistencia hoy
     * GET /api/asistencias/empleado/{idEmpleado}/existe-hoy
     */
    @GetMapping("/empleado/{idEmpleado}/existe-hoy")
    public ResponseEntity<Boolean> existeAsistenciaHoy(@PathVariable Integer idEmpleado) {
        try {
            boolean existe = asistenciaService.existeAsistenciaDelDia(idEmpleado, LocalDate.now());
            return ResponseEntity.ok(existe);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(false);
        }
    }

    /**
     * Obtiene la asistencia del día de un empleado
     * GET /api/asistencias/empleado/{idEmpleado}/hoy
     */
    @GetMapping("/empleado/{idEmpleado}/hoy")
    public ResponseEntity<AsistenciaResponseDTO> obtenerAsistenciaHoy(@PathVariable Integer idEmpleado) {
        try {
            Optional<AsistenciaResponseDTO> asistencia = 
                asistenciaService.obtenerAsistenciaDelDia(idEmpleado, LocalDate.now());
            return asistencia
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Verifica si un empleado ya marcó entrada hoy
     * GET /api/asistencias/empleado/{idEmpleado}/marco-entrada-hoy
     */
    @GetMapping("/empleado/{idEmpleado}/marco-entrada-hoy")
    public ResponseEntity<Boolean> yaMarcoEntradaHoy(@PathVariable Integer idEmpleado) {
        try {
            boolean marcoEntrada = asistenciaService.yaMarcoEntradaHoy(idEmpleado, LocalDate.now());
            return ResponseEntity.ok(marcoEntrada);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(false);
        }
    }

    /**
     * Verifica si un empleado ya marcó salida hoy
     * GET /api/asistencias/empleado/{idEmpleado}/marco-salida-hoy
     */
    @GetMapping("/empleado/{idEmpleado}/marco-salida-hoy")
    public ResponseEntity<Boolean> yaMarcoSalidaHoy(@PathVariable Integer idEmpleado) {
        try {
            boolean marcoSalida = asistenciaService.yaMarcoSalidaHoy(idEmpleado, LocalDate.now());
            return ResponseEntity.ok(marcoSalida);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(false);
        }
    }

    // ========== OPERACIONES DE ACTUALIZACIÓN ==========
    
    /**
     * Actualiza el estado de una asistencia
     * PUT /api/asistencias/{id}/estado
     * Body: { "estado": "JUSTIFICADO", "observaciones": "Permiso médico" }
     */
    @PutMapping("/{id}/estado")
    public ResponseEntity<AsistenciaResponseDTO> actualizarEstado(
            @PathVariable Integer id,
            @RequestParam String estado,
            @RequestParam(required = false) String observaciones) {
        try {
            AsistenciaResponseDTO response = 
                asistenciaService.actualizarEstado(id, estado, observaciones);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Agrega una observación a una asistencia
     * PUT /api/asistencias/{id}/observacion
     * Body: { "observacion": "Llegó por emergencia familiar" }
     */
    @PutMapping("/{id}/observacion")
    public ResponseEntity<AsistenciaResponseDTO> agregarObservacion(
            @PathVariable Integer id,
            @RequestParam String observacion) {
        try {
            AsistenciaResponseDTO response = 
                asistenciaService.agregarObservacion(id, observacion);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Asigna un supervisor a una asistencia
     * PUT /api/asistencias/{id}/supervisor/{idAdministrador}
     */
    @Hidden
    @PutMapping("/{id}/supervisor/{idAdministrador}")
    public ResponseEntity<AsistenciaResponseDTO> asignarSupervisor(
            @PathVariable Integer id,
            @PathVariable Integer idAdministrador) {
        try {
            AsistenciaResponseDTO response = 
                asistenciaService.asignarSupervisor(id, idAdministrador);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ========== REPORTES Y ESTADÍSTICAS ==========
    
    /**
     * Cuenta las asistencias de un empleado en un rango
     * GET /api/asistencias/empleado/{idEmpleado}/contar?inicio=2025-10-01&fin=2025-10-31
     */
    @GetMapping("/empleado/{idEmpleado}/contar")
    public ResponseEntity<Long> contarAsistencias(
            @PathVariable Integer idEmpleado,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        try {
            Long count = asistenciaService.contarAsistenciasPorEmpleadoYRango(idEmpleado, inicio, fin);
            return ResponseEntity.ok(count);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(0L);
        }
    }

    /**
     * Encuentra todas las tardanzas de una fecha
     * GET /api/asistencias/tardanzas?fecha=2025-10-30&horaLimite=09:00:00
     */
    @GetMapping("/tardanzas")
    public ResponseEntity<List<AsistenciaResumenDTO>> encontrarTardanzas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaLimite) {
        List<AsistenciaResumenDTO> tardanzas = asistenciaService.encontrarTardanzas(fecha, horaLimite);
        return ResponseEntity.ok(tardanzas);
    }

    /**
     * Encuentra asistencias incompletas en un rango
     * GET /api/asistencias/incompletas?inicio=2025-10-01&fin=2025-10-31
     */
    @GetMapping("/incompletas")
    public ResponseEntity<List<AsistenciaResumenDTO>> encontrarAsistenciasIncompletas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        List<AsistenciaResumenDTO> incompletas = 
            asistenciaService.encontrarAsistenciasIncompletas(inicio, fin);
        return ResponseEntity.ok(incompletas);
    }

    // ========== OPERACIÓN DE ELIMINACIÓN ==========
    
    /**
     * Elimina una asistencia por ID
     * DELETE /api/asistencias/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarAsistencia(@PathVariable Integer id) {
        try {
            asistenciaService.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    /**
     * Procesa ausencias de una fecha específica (Endpoint manual para administradores)
     * POST /api/asistencias/procesar-ausencias?fecha=2025-11-12
     */
    @Operation(
        summary = "Procesar ausencias manualmente",
        description = "Crea registros de AUSENTE para empleados que no marcaron asistencia en una fecha específica. Útil para corregir días pasados."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Ausencias procesadas exitosamente"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Error al procesar ausencias"
        )
    })
    @PostMapping("/procesar-ausencias")
    public ResponseEntity<?> procesarAusenciasManual(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        //try {
            asistenciaService.crearAsistenciasAusentesDelDia(fecha);
            
            Map<String, String> response = new HashMap<>();
            response.put("mensaje", "Ausencias procesadas exitosamente para la fecha: " + fecha);
            response.put("fecha", fecha.toString());
            
            return ResponseEntity.ok(response);
       /* // } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al procesar ausencias: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        //} */
    }

    /**
     * Procesa ausencias del día de hoy (útil para testing o forzar proceso)
     * POST /api/asistencias/procesar-ausencias/hoy
     */
    /* @Operation(
        summary = "Procesar ausencias de hoy",
        description = "Crea registros de AUSENTE para el día actual"
    )
    @PostMapping("/procesar-ausencias/hoy")
    public ResponseEntity<?> procesarAusenciasHoy() {
        try {
            asistenciaService.crearAsistenciasAusentesDelDia(LocalDate.now());
            
            Map<String, String> response = new HashMap<>();
            response.put("mensaje", "Ausencias del día actual procesadas exitosamente");
            response.put("fecha", LocalDate.now().toString());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al procesar ausencias: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    } */

    /**
     * Procesa ausencias del día anterior
     * POST /api/asistencias/procesar-ausencias/ayer
     */
    /* @Operation(
        summary = "Procesar ausencias de ayer",
        description = "Crea registros de AUSENTE para el día anterior"
    )
    @PostMapping("/procesar-ausencias/ayer")
    public ResponseEntity<?> procesarAusenciasAyer() {
        try {
            asistenciaService.procesarAsistenciasAusentesDelDiaAnterior();
            
            Map<String, String> response = new HashMap<>();
            response.put("mensaje", "Ausencias del día anterior procesadas exitosamente");
            response.put("fecha", LocalDate.now().minusDays(1).toString());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al procesar ausencias: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    } */
}