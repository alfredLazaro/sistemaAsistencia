package com.asistencia.demo.controller;

import com.asistencia.demo.dto.ubicacion.*;
import com.asistencia.demo.service.UbicacionService;

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * Controlador REST para gestión de ubicaciones
 * Maneja CRUD, validaciones geográficas y búsquedas de ubicaciones
 * @author Alfredo Lazaro
 */
@RestController
@RequestMapping("/api/ubicaciones")
@CrossOrigin(origins = "*") // Ajusta según tus necesidades de seguridad
@Tag(name = "Gestion de Ubicaciones", description = "Operaciones de para Ubicacion")
public class UbicacionController {

    @Autowired
    private UbicacionService ubicacionService;

    // ========== OPERACIONES CRUD ==========
    
    /**
     * Obtiene todas las ubicaciones
     * GET /api/ubicaciones
     */
    @GetMapping
    public ResponseEntity<List<UbicacionResponseDTO>> obtenerTodasUbicaciones() {
        List<UbicacionResponseDTO> ubicaciones = ubicacionService.findAll();
        return ResponseEntity.ok(ubicaciones);
    }

    /**
     * Obtiene una ubicación por ID
     * GET /api/ubicaciones/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<UbicacionResponseDTO> obtenerUbicacionPorId(@PathVariable Integer id) {
        Optional<UbicacionResponseDTO> ubicacion = ubicacionService.findById(id);
        return ubicacion
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Crea una nueva ubicación
     * POST /api/ubicaciones
     * 
     * Body ejemplo:
     * {
     *   "nombre": "Oficina Central",
     *   "direccion": "Av. Heroínas 123",
     *   "latitud": -17.3935,
     *   "longitud": -66.1570,
     *   "radioPermitidoMetros": 100
     * }
     */
    @Operation(
        summary = "Crear una Ubicacion",
        description = "Registrar una nueva ubicacion, requiere autenticacion de administrador."
    )
    @PostMapping
    public ResponseEntity<UbicacionResponseDTO> crearUbicacion(
            @RequestBody UbicacionRequestDTO request,
            @RequestHeader("X-Admin-Id") Integer adminId) {
            UbicacionResponseDTO nuevaUbicacion = ubicacionService.create(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevaUbicacion);
        
    }

    /**
     * Actualiza una ubicación existente
     * PUT /api/ubicaciones/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<UbicacionResponseDTO> actualizarUbicacion(
            @PathVariable Integer id,
            @RequestBody UbicacionRequestDTO request) {
        try {
            UbicacionResponseDTO ubicacionActualizada = ubicacionService.update(id, request);
            return ResponseEntity.ok(ubicacionActualizada);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Elimina una ubicación por ID
     * DELETE /api/ubicaciones/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarUbicacion(@PathVariable Integer id,
        @RequestHeader("X-Admin-Id") Integer adminId) {
        //try {
            ubicacionService.deleteById(id);
            return ResponseEntity.noContent().build();
        /* } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        } */
    }

    // ========== BÚSQUEDAS Y CONSULTAS ==========
    
    /**
     * Busca ubicaciones por nombre (búsqueda parcial, case-insensitive)
     * GET /api/ubicaciones/buscar/nombre?nombre=oficina
     */
    @GetMapping("/buscar/nombre")
    public ResponseEntity<List<UbicacionResumenDTO>> buscarPorNombre(
            @RequestParam String nombre) {
        List<UbicacionResumenDTO> ubicaciones = ubicacionService.findByNombreContaining(nombre);
        return ResponseEntity.ok(ubicaciones);
    }

    /**
     * Busca ubicaciones por dirección (búsqueda parcial, case-insensitive)
     * GET /api/ubicaciones/buscar/direccion?direccion=heroinas
     */
    @GetMapping("/buscar/direccion")
    public ResponseEntity<List<UbicacionResumenDTO>> buscarPorDireccion(
            @RequestParam String direccion) {
        List<UbicacionResumenDTO> ubicaciones = ubicacionService.findByDireccionContaining(direccion);
        return ResponseEntity.ok(ubicaciones);
    }

    /**
     * Obtiene todas las ubicaciones activas (con radio > 0)
     * GET /api/ubicaciones/activas
     */
    @GetMapping("/activas")
    public ResponseEntity<List<UbicacionResumenDTO>> obtenerUbicacionesActivas() {
        List<UbicacionResumenDTO> ubicaciones = ubicacionService.findUbicacionesActivas();
        return ResponseEntity.ok(ubicaciones);
    }

    /**
     * Encuentra ubicaciones cercanas a unas coordenadas
     * GET /api/ubicaciones/cercanas?latitud=-17.3935&longitud=-66.1570&radioKm=5.0
     */
    @GetMapping("/cercanas")
    public ResponseEntity<List<UbicacionResumenDTO>> encontrarUbicacionesCercanas(
            @RequestParam Double latitud,
            @RequestParam Double longitud,
            @RequestParam Double radioKm) {
        List<UbicacionResumenDTO> ubicaciones = 
            ubicacionService.findUbicacionesCercanas(latitud, longitud, radioKm);
        return ResponseEntity.ok(ubicaciones);
    }

    // ========== VALIDACIONES ==========
    
    /**
     * Valida si una ubicación es válida para marcar asistencia
     * POST /api/ubicaciones/validar
     * 
     * Body ejemplo:
     * {
     *   "latitudUsuario": -17.3935,
     *   "longitudUsuario": -66.1570,
     *   "idUbicacion": 1
     * }
     * 
     * Response:
     * {
     *   "esValida": true,
     *   "mensaje": "Ubicación válida para marcar asistencia",
     *   "distancia": 25.5,
     *   "radioPermitido": 100,
     *   "ubicacion": {...}
     * }
     */
    @Hidden
    @PostMapping("/validar")
    public ResponseEntity<ValidacionUbicacionResponseDTO> validarUbicacionParaAsistencia(
            @RequestBody ValidacionUbicacionRequestDTO request) {
        try {
            ValidacionUbicacionResponseDTO validacion = 
                ubicacionService.validarUbicacionParaAsistencia(request);
            
            if (validacion.getEsValida()) {
                return ResponseEntity.ok(validacion);
            } else {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(validacion);
            }
        } catch (RuntimeException e) {
            ValidacionUbicacionResponseDTO errorResponse = new ValidacionUbicacionResponseDTO();
            errorResponse.setEsValida(false);
            errorResponse.setMensaje("Error al validar ubicación: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * Verifica si existe una ubicación con un nombre específico
     * GET /api/ubicaciones/existe?nombre=Oficina Central
     */
    @GetMapping("/existe")
    public ResponseEntity<Boolean> existePorNombre(@RequestParam String nombre) {
        boolean existe = ubicacionService.existsByNombre(nombre);
        return ResponseEntity.ok(existe);
    }

    /**
     * Verifica si existe otra ubicación con el mismo nombre (excluyendo un ID)
     * GET /api/ubicaciones/existe-otro?nombre=Oficina Central&id=1
     */
    @GetMapping("/existe-otro")
    public ResponseEntity<Boolean> existeOtroPorNombre(
            @RequestParam String nombre,
            @RequestParam Integer id) {
        boolean existe = ubicacionService.existsByNombreAndIdNot(nombre, id);
        return ResponseEntity.ok(existe);
    }

    // ========== ENDPOINTS ADICIONALES ÚTILES ==========
    
    /**
     * Obtiene estadísticas de una ubicación
     * GET /api/ubicaciones/{id}/estadisticas
     */
    @GetMapping("/{id}/estadisticas")
    public ResponseEntity<UbicacionResponseDTO> obtenerEstadisticas(@PathVariable Integer id) {
        Optional<UbicacionResponseDTO> ubicacion = ubicacionService.findById(id);
        return ubicacion
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Valida múltiples ubicaciones a la vez
     * POST /api/ubicaciones/validar-multiple
     * 
     * Body ejemplo:
     * [
     *   {
     *     "latitudUsuario": -17.3935,
     *     "longitudUsuario": -66.1570,
     *     "idUbicacion": 1
     *   },
     *   {
     *     "latitudUsuario": -17.3935,
     *     "longitudUsuario": -66.1570,
     *     "idUbicacion": 2
     *   }
     * ]
     */
    @Hidden
    @PostMapping("/validar-multiple")
    public ResponseEntity<List<ValidacionUbicacionResponseDTO>> validarMultiplesUbicaciones(
            @RequestBody List<ValidacionUbicacionRequestDTO> requests) {
        try {
            List<ValidacionUbicacionResponseDTO> validaciones = requests.stream()
                    .map(request -> {
                        try {
                            return ubicacionService.validarUbicacionParaAsistencia(request);
                        } catch (RuntimeException e) {
                            ValidacionUbicacionResponseDTO error = new ValidacionUbicacionResponseDTO();
                            error.setEsValida(false);
                            error.setMensaje("Error: " + e.getMessage());
                            return error;
                        }
                    })
                    .toList();
            
            return ResponseEntity.ok(validaciones);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Encuentra la ubicación más cercana a unas coordenadas
     * GET /api/ubicaciones/mas-cercana?latitud=-17.3935&longitud=-66.1570
     */
    @GetMapping("/mas-cercana")
    public ResponseEntity<UbicacionResumenDTO> encontrarUbicacionMasCercana(
            @RequestParam Double latitud,
            @RequestParam Double longitud) {
        List<UbicacionResumenDTO> ubicaciones = 
            ubicacionService.findUbicacionesCercanas(latitud, longitud, 10.0); // 10 km de radio
        
        if (ubicaciones.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        // Retornar la primera (más cercana según la query del repositorio)
        return ResponseEntity.ok(ubicaciones.get(0));
    }

    /**
     * Actualiza solo el radio permitido de una ubicación
     * PATCH /api/ubicaciones/{id}/radio?metros=150
     */
    @PatchMapping("/{id}/radio")
    public ResponseEntity<UbicacionResponseDTO> actualizarRadioPermitido(
            @PathVariable Integer id,
            @RequestParam Integer metros) {
        try {
            Optional<UbicacionResponseDTO> ubicacionOpt = ubicacionService.findById(id);
            
            if (ubicacionOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            UbicacionResponseDTO ubicacion = ubicacionOpt.get();
            
            // Crear request con los datos actuales pero nuevo radio
            UbicacionRequestDTO updateRequest = new UbicacionRequestDTO();
            updateRequest.setNombre(ubicacion.getNombre());
            updateRequest.setDireccion(ubicacion.getDireccion());
            updateRequest.setLatitud(ubicacion.getLatitud());
            updateRequest.setLongitud(ubicacion.getLongitud());
            updateRequest.setRadioPermitidoMetros(metros);
            
            UbicacionResponseDTO actualizada = ubicacionService.update(id, updateRequest);
            return ResponseEntity.ok(actualizada);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Activa o desactiva una ubicación (radio = 0 para desactivar)
     * PATCH /api/ubicaciones/{id}/estado?activo=true
     */
    @PatchMapping("/{id}/estado")
    public ResponseEntity<UbicacionResponseDTO> cambiarEstadoUbicacion(
            @PathVariable Integer id,
            @RequestParam Boolean activo) {
        try {
            Optional<UbicacionResponseDTO> ubicacionOpt = ubicacionService.findById(id);
            
            if (ubicacionOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            UbicacionResponseDTO ubicacion = ubicacionOpt.get();
            
            // Crear request con datos actuales
            UbicacionRequestDTO updateRequest = new UbicacionRequestDTO();
            updateRequest.setNombre(ubicacion.getNombre());
            updateRequest.setDireccion(ubicacion.getDireccion());
            updateRequest.setLatitud(ubicacion.getLatitud());
            updateRequest.setLongitud(ubicacion.getLongitud());
            updateRequest.setRadioPermitidoMetros(activo ? 100 : 0); // 100m por defecto si activo
            
            UbicacionResponseDTO actualizada = ubicacionService.update(id, updateRequest);
            return ResponseEntity.ok(actualizada);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
/* 
    public UbicacionController(UbicacionService ubicacionService) {
        this.ubicacionService = ubicacionService;
    }

    // Endpoint para asociar imagen a ubicación
    @PutMapping("/{idUbicacion}/imagen")
    public ResponseEntity<?> asociarImagenAUbicacion(
            @PathVariable Integer idUbicacion,
            @RequestBody AsociarImagenRequest request) {
        
        try {
            Ubicacion ubicacionActualizada = ubicacionService
                    .asociarImagenAUbicacion(idUbicacion, request.getIdImagen());
            
            return ResponseEntity.ok(ubicacionActualizada);
            
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Endpoint opcional para remover imagen de ubicación
    @DeleteMapping("/{idUbicacion}/imagen")
    public ResponseEntity<?> removerImagenDeUbicacion(@PathVariable Integer idUbicacion) {
        try {
            Ubicacion ubicacionActualizada = ubicacionService.removerImagenDeUbicacion(idUbicacion);
            return ResponseEntity.ok(ubicacionActualizada);
            
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    } */
}