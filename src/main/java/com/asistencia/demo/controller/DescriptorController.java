package com.asistencia.demo.controller;

import com.asistencia.demo.dto.descriptor.CrearDescriptorRequest;
import com.asistencia.demo.dto.descriptor.CrearDescriptoresBatchRequest;
import com.asistencia.demo.dto.descriptor.CrearDescriptoresBatchResponse;
import com.asistencia.demo.dto.descriptor.DescriptorResponse;
import com.asistencia.demo.model.Descriptor;
import com.asistencia.demo.service.DescriptorService;

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/descriptores")
@CrossOrigin(origins = "*")
@Tag(name = "Gestion de Descriptores", description = "Operaciones para Descriptores")
public class DescriptorController {
    
    @Autowired
    private DescriptorService descriptorService;
    
    /**
     * Endpoint CRÍTICO para Face-API.js
     * Obtiene todos los descriptores para cargar en el FaceMatcher
     * 
     * GET /api/descriptores/todos-para-reconocimiento
     */
    @GetMapping("/todos-para-reconocimiento")
    public ResponseEntity<List<Map<String, Object>>> obtenerTodosParaReconocimiento() {
        //try {
            List<Descriptor> descriptores = descriptorService.obtenerTodosDescriptoresParaReconocimiento();
            System.out.println("Cantidad: " + (descriptores != null ? descriptores.size() : "null"));
            List<Map<String, Object>> response = descriptores.stream().map(descriptor -> {
                Map<String, Object> data = new HashMap<>();
                data.put("idDescriptor", descriptor.getIdDescriptor());
                data.put("vectorCaracteristicas", descriptor.getVectorCaracteristicas()); // JSON string
                data.put("confianzaDeteccion", descriptor.getConfianzaDeteccion());
                data.put("idImagen", descriptor.getImagen().getIdImagen());
                return data;
            }).collect(Collectors.toList());
            
            return ResponseEntity.ok(response);
        /* } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } */
    }
    
    /**
     * Crea un descriptor para una imagen
     * 
     * POST /api/descriptores/crear
     * Body: {
     *   "idImagen": 1,
     *   "vectorCaracteristicas": "[0.123, -0.456, ...]",
     *   "confianzaDeteccion": 0.95
     * }
     */
    @PostMapping("/crear")
    public ResponseEntity<Map<String, Object>> crearDescriptor(@RequestBody Map<String, Object> request) {
        try {
            Integer idImagen = Integer.valueOf(request.get("idImagen").toString());
            String vectorJson = request.get("vectorCaracteristicas").toString();
            Double confianza = Double.valueOf(request.get("confianzaDeteccion").toString());
            
            // Validar calidad
            if (!descriptorService.esDescriptorCalidadAceptable(confianza)) {
                Map<String, Object> error = new HashMap<>();
                error.put("error", "Confianza de detección muy baja");
                error.put("mensaje", "La calidad de la imagen es insuficiente para generar un descriptor confiable");
                error.put("confianzaMinima", 0.7);
                error.put("confianzaRecibida", confianza);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            Descriptor descriptor = descriptorService.crearDescriptorDesdeJson(idImagen, vectorJson, confianza);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("mensaje", "Descriptor creado exitosamente");
            response.put("idDescriptor", descriptor.getIdDescriptor());
            response.put("confianza", descriptor.getConfianzaDeteccion());
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }
    
    /**
     * Obtiene descriptores de un empleado
     * 
     * GET /api/descriptores/empleado/{idEmpleado}
     */
    @GetMapping("/empleado/{idEmpleado}")
    public ResponseEntity<List<Map<String, Object>>> obtenerPorEmpleado(@PathVariable Integer idEmpleado) {
        try {
            List<Descriptor> descriptores = descriptorService.obtenerDescriptoresPorEmpleado(idEmpleado);
            
            List<Map<String, Object>> response = descriptores.stream().map(descriptor -> {
                Map<String, Object> data = new HashMap<>();
                data.put("idDescriptor", descriptor.getIdDescriptor());
                data.put("idImagen", descriptor.getImagen().getIdImagen());
                data.put("rutaImagen", descriptor.getImagen().getRutaCompleta());
                data.put("confianzaDeteccion", descriptor.getConfianzaDeteccion());
                data.put("fechaGeneracion", descriptor.getFechaGeneracion().toString());
                data.put("valido", descriptor.getValido());
                data.put("calidadExcelente", descriptor.esCalidadExcelente());
                return data;
            }).collect(Collectors.toList());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Obtiene descriptor de una imagen específica
     * 
     * GET /api/descriptores/imagen/{idImagen}
     */
    @GetMapping("/imagen/{idImagen}")
    public ResponseEntity<Map<String, Object>> obtenerPorImagen(@PathVariable Integer idImagen) {
        Optional<Descriptor> descriptorOpt = descriptorService.obtenerDescriptorPorImagen(idImagen);
        
        if (!descriptorOpt.isPresent()) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "No se encontró descriptor para la imagen");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
        
        Descriptor descriptor = descriptorOpt.get();
        Map<String, Object> response = new HashMap<>();
        response.put("idDescriptor", descriptor.getIdDescriptor());
        response.put("vectorCaracteristicas", descriptor.getVectorCaracteristicas());
        response.put("confianzaDeteccion", descriptor.getConfianzaDeteccion());
        response.put("valido", descriptor.getValido());
        response.put("fechaGeneracion", descriptor.getFechaGeneracion().toString());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Actualiza un descriptor existente
     * 
     * PUT /api/descriptores/{idDescriptor}
     */
    @PutMapping("/{idDescriptor}")
    public ResponseEntity<Map<String, Object>> actualizarDescriptor(
            @PathVariable Integer idDescriptor,
            @RequestBody Map<String, Object> request) {
        try {
            String vectorJson = request.get("vectorCaracteristicas").toString();
            Double confianza = Double.valueOf(request.get("confianzaDeteccion").toString());
            
            // Parsear JSON a array
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            double[] vector = mapper.readValue(vectorJson, double[].class);
            
            Descriptor descriptor = descriptorService.actualizarDescriptor(idDescriptor, vector, confianza);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("mensaje", "Descriptor actualizado exitosamente");
            response.put("confianza", descriptor.getConfianzaDeteccion());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }
    
    /**
     * Invalida un descriptor
     * 
     * PATCH /api/descriptores/{idDescriptor}/invalidar
     */
    @PatchMapping("/{idDescriptor}/invalidar")
    public ResponseEntity<Map<String, Object>> invalidarDescriptor(@PathVariable Integer idDescriptor) {
        try {
            descriptorService.invalidarDescriptor(idDescriptor);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("mensaje", "Descriptor invalidado");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }
    
    /**
     * Elimina un descriptor
     * 
     * DELETE /api/descriptores/{idDescriptor}
     */
    @DeleteMapping("/{idDescriptor}")
    public ResponseEntity<Map<String, Object>> eliminarDescriptor(@PathVariable Integer idDescriptor) {
        try {
            descriptorService.eliminarDescriptor(idDescriptor);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("mensaje", "Descriptor eliminado");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }
    
    /**
     * Verifica si una imagen tiene descriptor
     * 
     * GET /api/descriptores/existe/imagen/{idImagen}
     */
    @GetMapping("/existe/imagen/{idImagen}")
    public ResponseEntity<Map<String, Object>> verificarExistencia(@PathVariable Integer idImagen) {
        boolean existe = descriptorService.imagenTieneDescriptor(idImagen);
        
        Map<String, Object> response = new HashMap<>();
        response.put("existe", existe);
        response.put("idImagen", idImagen);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene estadísticas generales
     * 
     * GET /api/descriptores/estadisticas
     */
    @Hidden
    @GetMapping("/estadisticas")
    public ResponseEntity<Map<String, Object>> obtenerEstadisticas() {
        DescriptorService.DescriptorStats stats = descriptorService.obtenerEstadisticas();
        
        Map<String, Object> response = new HashMap<>();
        response.put("total", stats.total);
        response.put("validos", stats.validos);
        response.put("invalidos", stats.invalidos);
        response.put("bajaCalidad", stats.bajaCalidad);
        response.put("porcentajeValidos", stats.total > 0 ? (stats.validos * 100.0 / stats.total) : 0);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Obtiene descriptores de baja calidad
     * 
     * GET /api/descriptores/baja-calidad
     */
    @Hidden
    @GetMapping("/baja-calidad")
    public ResponseEntity<List<Map<String, Object>>> obtenerBajaCalidad() {
        List<Descriptor> descriptores = descriptorService.obtenerDescriptoresBajaCalidad();
        
        List<Map<String, Object>> response = descriptores.stream().map(descriptor -> {
            Map<String, Object> data = new HashMap<>();
            data.put("idDescriptor", descriptor.getIdDescriptor());
            data.put("empleadoNombre", descriptor.getEmpleado().getNombreCompleto());
            data.put("confianzaDeteccion", descriptor.getConfianzaDeteccion());
            data.put("rutaImagen", descriptor.getImagen().getRutaCompleta());
            return data;
        }).collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Verifica si un empleado tiene descriptores suficientes
     * 
     * GET /api/descriptores/empleado/{idEmpleado}/suficientes
     */
    @GetMapping("/empleado/{idEmpleado}/suficientes")
    public ResponseEntity<Map<String, Object>> verificarDescriptoresSuficientes(@PathVariable Long idEmpleado) {
        Long cantidad = descriptorService.contarDescriptoresEmpleado(idEmpleado);
        boolean suficientes = descriptorService.empleadoTieneSuficientesDescriptores(idEmpleado);
        
        Map<String, Object> response = new HashMap<>();
        response.put("cantidad", cantidad);
        response.put("suficientes", suficientes);
        response.put("minimoRecomendado", 3);
        response.put("mensaje", suficientes ? 
            "El empleado tiene descriptores suficientes" : 
            "Se recomienda agregar más imágenes del empleado");
        
        return ResponseEntity.ok(response);
    }
    /**
     * Crea múltiples descriptores en una sola petición (BATCH)
     * 
     * POST /api/descriptores/crear-batch
     * Body: {
     *   "descriptores": [
     *     {
     *       "idImagen": 1,
     *       "vectorCaracteristicas": "[0.123, -0.456, ...]",
     *       "confianzaDeteccion": 0.95
     *     },
     *     {
     *       "idImagen": 2,
     *       "vectorCaracteristicas": "[0.456, -0.789, ...]",
     *       "confianzaDeteccion": 0.92
     *     }
     *   ],
     *   "continuarEnErrores": true
     * }
     */
    @PostMapping("/crear-batch")
    public ResponseEntity<CrearDescriptoresBatchResponse> crearDescriptoresBatch(
            @RequestBody CrearDescriptoresBatchRequest request) {
        
        if (request.getDescriptores() == null || request.getDescriptores().isEmpty()) {
            CrearDescriptoresBatchResponse errorResponse = new CrearDescriptoresBatchResponse(
                0, 0, 0, new ArrayList<>()
            );
            errorResponse.setMensajeGeneral("No se recibieron descriptores para crear");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
        
        try {
            List<DescriptorResponse> resultados = descriptorService.crearDescriptoresBatch(
                request.getDescriptores(),
                request.getContinuarEnErrores() != null ? request.getContinuarEnErrores() : true
            );
            
            // Contar éxitos y fallos
            long exitosos = resultados.stream().filter(DescriptorResponse::isSuccess).count();
            long fallidos = resultados.size() - exitosos;
            
            CrearDescriptoresBatchResponse response = new CrearDescriptoresBatchResponse(
                request.getDescriptores().size(),
                (int) exitosos,
                (int) fallidos,
                resultados
            );
            
            // Determinar código HTTP según resultado
            HttpStatus status;
            if (fallidos == 0) {
                status = HttpStatus.CREATED; // 201 - Todos exitosos
            } else if (exitosos == 0) {
                status = HttpStatus.BAD_REQUEST; // 400 - Todos fallaron
            } else {
                status = HttpStatus.MULTI_STATUS; // 207 - Algunos exitosos, algunos fallaron
            }
            
            return ResponseEntity.status(status).body(response);
            
        } catch (Exception e) {
            // Error general en el proceso
            CrearDescriptoresBatchResponse errorResponse = new CrearDescriptoresBatchResponse(
                request.getDescriptores().size(),
                0,
                request.getDescriptores().size(),
                new ArrayList<>()
            );
            errorResponse.setMensajeGeneral("Error al procesar batch: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Crea descriptores para todas las imágenes de un empleado
     * Útil cuando agregas un empleado nuevo con múltiples fotos
     * 
     * POST /api/descriptores/crear-por-empleado/{idEmpleado}
     * Body: [
     *   {
     *     "idImagen": 1,
     *     "vectorCaracteristicas": "[...]",
     *     "confianzaDeteccion": 0.95
     *   },
     *   ...
     * ]
     */
    @Hidden
    @PostMapping("/crear-por-empleado/{idEmpleado}")
    public ResponseEntity<CrearDescriptoresBatchResponse> crearDescriptoresPorEmpleado(
            @PathVariable Long idEmpleado,
            @RequestBody List<CrearDescriptorRequest> descriptoresRequest) {
        
        try {
            // Verificar que el empleado existe
            // (Asumiendo que tienes un EmpleadoRepository)
            // Empleado empleado = empleadoRepository.findById(idEmpleado)
            //     .orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
            
            CrearDescriptoresBatchRequest batchRequest = new CrearDescriptoresBatchRequest();
            batchRequest.setDescriptores(descriptoresRequest);
            batchRequest.setContinuarEnErrores(true); // Continuar aunque algunos fallen
            
            return crearDescriptoresBatch(batchRequest);
            
        } catch (Exception e) {
            CrearDescriptoresBatchResponse errorResponse = new CrearDescriptoresBatchResponse(
                descriptoresRequest.size(), 0, descriptoresRequest.size(), new ArrayList<>()
            );
            errorResponse.setMensajeGeneral("Error: " + e.getMessage());
            
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    /**
     * Validación previa de descriptores (sin guardar)
     * Útil para verificar calidad antes de enviar al servidor
     * 
     * POST /api/descriptores/validar-batch
     * Body: igual que crear-batch
     */
    @Hidden
    @PostMapping("/validar-batch")
    public ResponseEntity<Map<String, Object>> validarDescriptoresBatch(
            @RequestBody CrearDescriptoresBatchRequest request) {
        
        List<Map<String, Object>> validaciones = new ArrayList<>();
        int aprobados = 0;
        int rechazados = 0;
        
        for (CrearDescriptorRequest desc : request.getDescriptores()) {
            Map<String, Object> validacion = new HashMap<>();
            validacion.put("idImagen", desc.getIdImagen());
            
            boolean valido = descriptorService.esDescriptorCalidadAceptable(
                desc.getConfianzaDeteccion()
            );
            
            validacion.put("valido", valido);
            validacion.put("confianza", desc.getConfianzaDeteccion());
            
            if (valido) {
                aprobados++;
                validacion.put("mensaje", "Calidad aceptable");
            } else {
                rechazados++;
                validacion.put("mensaje", "Confianza muy baja (mínimo: 0.70)");
            }
            
            validaciones.add(validacion);
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("total", request.getDescriptores().size());
        response.put("aprobados", aprobados);
        response.put("rechazados", rechazados);
        response.put("detalles", validaciones);
        response.put("puedeGuardar", rechazados == 0);
        
        return ResponseEntity.ok(response);
    }
}