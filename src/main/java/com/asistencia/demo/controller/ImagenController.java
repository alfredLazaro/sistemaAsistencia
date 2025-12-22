package com.asistencia.demo.controller;

import com.asistencia.demo.dto.imagen.ImagenResponseDTO;
import com.asistencia.demo.model.Imagen;
import com.asistencia.demo.service.FileStorageService;
import com.asistencia.demo.service.ImagenService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Controlador REST para gestión de imágenes
 * Maneja subida, descarga y eliminación de imágenes de empleados
 */
@RestController
@RequestMapping("/api/imagenes")
@CrossOrigin(origins = "*")
@Tag(name = "Gestión de Imágenes", description = "Operaciones para manejar imágenes de empleados (subir, descargar, eliminar)")
public class ImagenController {

    @Autowired
    private ImagenService imagenService;
    
    @Autowired
    private FileStorageService fileStorageService;

    // ========== SUBIR IMAGEN ==========
    
    /**
     * Sube una imagen para un empleado
     * POST /api/imagenes/subir
     * 
     * Form-data:
     * - file: archivo de imagen (required)
     * - idEmpleado: ID del empleado (required)
     * 
     * Ejemplo con cURL:
     * curl -X POST http://localhost:8080/api/imagenes/subir \
     *   -F "file=@/ruta/imagen.jpg" \
     *   -F "idEmpleado=1"
     */
    @Operation(
        summary = "Subir imagen de empleado",
        description = "Sube una imagen y la asocia a un empleado específico. Formatos soportados: JPEG, PNG, GIF. Tamaño máximo: 5MB.",
        tags = {"Gestión de Imágenes"}
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Imagen subida exitosamente",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = Map.class),
                examples = @ExampleObject(
                    value = "{\"mensaje\": \"Imagen subida exitosamente\", \"imagen\": {\"id\": 1, \"nombreArchivo\": \"abc123.jpg\", \"nombreOriginal\": \"foto_perfil.jpg\"}}"
                )
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Error en la solicitud - Archivo inválido, formato no soportado o tamaño excedido",
            content = @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = Map.class),
                examples = @ExampleObject(
                    value = "{\"error\": \"El archivo debe ser una imagen (JPEG, PNG, GIF) y no puede exceder 5MB\"}"
                )
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Empleado no encontrado"
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Error interno del servidor al procesar la imagen"
        )
    })
    @Parameters({
        @Parameter(
            name = "idEmpleado",
            description = "ID del empleado al que se asociará la imagen",
            required = true,
            example = "1"
        )
    })
    @PostMapping(value = "/subir", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> subirImagen(
            @RequestPart("file") MultipartFile file,
            @RequestParam("idEmpleado") Integer idEmpleado) {
        try {
            ImagenResponseDTO response = imagenService.subirImagen(file, idEmpleado);
            
            Map<String, Object> resultado = new HashMap<>();
            resultado.put("mensaje", "Imagen subida exitosamente");
            resultado.put("imagen", response);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(resultado);
            
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // ========== DESCARGAR/VER IMAGEN ==========
    
    /**
     * Descarga una imagen por nombre de archivo
     * GET /api/imagenes/descargar/{nombreArchivo}
     * 
     * Ejemplo: GET /api/imagenes/descargar/abc123-def456.jpg
     * 
     * Esta URL se usa en el frontend para mostrar imágenes:
     * <img src="http://localhost:8080/api/imagenes/descargar/abc123-def456.jpg" />
     */
    @Operation(
        summary = "Descargar imagen por nombre de archivo",
        description = "Recupera una imagen por su nombre de archivo. Este endpoint se puede usar directamente en etiquetas <img> del frontend."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Imagen recuperada exitosamente",
            content = {
                @Content(mediaType = "image/jpeg"),
                @Content(mediaType = "image/png"),
                @Content(mediaType = "image/gif")
            }
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Imagen no encontrada"
        )
    })
    @GetMapping("/descargar/{nombreArchivo:.+}")
    public ResponseEntity<Resource> descargarImagen(
            @PathVariable String nombreArchivo,
            HttpServletRequest request) {
        try {
            // Cargar el archivo como Resource
            Resource resource = fileStorageService.loadFileAsResource(nombreArchivo);
            
            // Obtener información de la imagen de la BD
            Imagen imagen = imagenService.findEntityByNombreArchivo(nombreArchivo);
            
            // Determinar el tipo de contenido
            String contentType = imagen.getMimeType();
            if (contentType == null) {
                contentType = request.getServletContext().getMimeType(resource.getFile().getAbsolutePath());
            }
            if (contentType == null) {
                contentType = "application/octet-stream";
            }
            
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                            "inline; filename=\"" + imagen.getNombreOriginal() + "\"")
                    .body(resource);
                    
        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Descarga una imagen por ID (alternativo)
     * GET /api/imagenes/{id}/descargar
     */
    @Operation(
        summary = "Descargar imagen por ID",
        description = "Recupera una imagen utilizando su ID único en la base de datos."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Imagen recuperada exitosamente",
            content = {
                @Content(mediaType = "image/jpeg"),
                @Content(mediaType = "image/png"),
                @Content(mediaType = "image/gif")
            }
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Imagen no encontrada"
        )
    })
    @GetMapping("/{id}/descargar")
    public ResponseEntity<Resource> descargarImagenPorId(
            @PathVariable Integer id,
            HttpServletRequest request) {
        try {
            Imagen imagen = imagenService.findEntityById(id);
            return descargarImagen(imagen.getNombreArchivo(), request);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ========== CONSULTAS ==========
    
    /**
     * Obtiene información de una imagen por ID
     * GET /api/imagenes/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ImagenResponseDTO> obtenerImagenPorId(@PathVariable Integer id) {
        Optional<ImagenResponseDTO> imagen = imagenService.findById(id);
        return imagen
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Obtiene todas las imágenes de un empleado
     * GET /api/imagenes/empleado/{idEmpleado}
     */
    @GetMapping("/empleado/{idEmpleado}")
    public ResponseEntity<List<ImagenResponseDTO>> obtenerImagenesPorEmpleado(
            @PathVariable Integer idEmpleado) {
        try {
            List<ImagenResponseDTO> imagenes = imagenService.findByEmpleado(idEmpleado);
            return ResponseEntity.ok(imagenes);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    @Operation(
        summary = "obtener urls imagen de empleado",
        description = "devuelve una lista de las url para mostrar las imagenes"
    )
    @GetMapping("/empleado/{idEmpleado}/urls")
    public ResponseEntity<List<String>> obtenerUrlsDescargaPorEmpleado(@PathVariable Integer idEmpleado) {
        try {
            List<ImagenResponseDTO> imagenes = imagenService.findByEmpleado(idEmpleado);
            List<String> urls = imagenes.stream()
                    .map(ImagenResponseDTO::getUrlDescarga)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(urls);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    /**
     * Cuenta las imágenes de un empleado
     * GET /api/imagenes/empleado/{idEmpleado}/contar
     */
    @GetMapping("/empleado/{idEmpleado}/contar")
    public ResponseEntity<Map<String, Long>> contarImagenesEmpleado(
            @PathVariable Integer idEmpleado) {
        try {
            long cantidad = imagenService.contarImagenesPorEmpleado(idEmpleado);
            Map<String, Long> resultado = new HashMap<>();
            resultado.put("cantidad", cantidad);
            return ResponseEntity.ok(resultado);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ========== ELIMINACIÓN ==========
    
    /**
     * Elimina una imagen por ID
     * DELETE /api/imagenes/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarImagen(@PathVariable Integer id) {
        try {
            imagenService.deleteById(id);
            Map<String, String> resultado = new HashMap<>();
            resultado.put("mensaje", "Imagen eliminada exitosamente");
            return ResponseEntity.ok(resultado);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Elimina todas las imágenes de un empleado
     * DELETE /api/imagenes/empleado/{idEmpleado}/todas
     */
    @DeleteMapping("/empleado/{idEmpleado}/todas")
    public ResponseEntity<?> eliminarTodasImagenesEmpleado(@PathVariable Integer idEmpleado) {
        try {
            imagenService.eliminarTodasImagenesEmpleado(idEmpleado);
            Map<String, String> resultado = new HashMap<>();
            resultado.put("mensaje", "Todas las imágenes del empleado fueron eliminadas");
            return ResponseEntity.ok(resultado);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // ========== ENDPOINTS ÚTILES ADICIONALES ==========
    
    /**
     * Obtiene la imagen de perfil más reciente de un empleado
     * GET /api/imagenes/empleado/{idEmpleado}/reciente
     */
    @GetMapping("/empleado/{idEmpleado}/reciente")
    public ResponseEntity<ImagenResponseDTO> obtenerImagenMasReciente(
            @PathVariable Integer idEmpleado) {
        try {
            List<ImagenResponseDTO> imagenes = imagenService.findByEmpleado(idEmpleado);
            if (imagenes.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            // Retornar la más reciente (última en la lista)
            return ResponseEntity.ok(imagenes.get(imagenes.size() - 1));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Reemplaza la imagen de un empleado (elimina la anterior y sube nueva)
     * POST /api/imagenes/empleado/{idEmpleado}/reemplazar
     */
    @PostMapping(value="/empleado/{idEmpleado}/reemplazar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> reemplazarImagen(
            @PathVariable Integer idEmpleado,
            @RequestHeader("X-Admin-Id") Integer idAdministrador,
            @RequestPart("files") MultipartFile[] files) {
        try {
            // Eliminar imágenes anteriores
            imagenService.eliminarTodasImagenesEmpleado(idEmpleado);
            
            if (files == null || files.length == 0) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "No se enviaron archivos");
                return ResponseEntity.badRequest().body(error);
            }
            
            List<ImagenResponseDTO> imagenesSubidas = 
                imagenService.subirImagenesMasivas(files, idEmpleado);
            
            Map<String, Object> response = new HashMap<>();
            response.put("mensaje", "Se subieron " + imagenesSubidas.size() + " imágenes exitosamente");
            response.put("imagenes", imagenesSubidas);
            response.put("total", imagenesSubidas.size());
            response.put("intentadas", files.length);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    /**
     * Sube múltiples imágenes para un empleado
     * POST /api/imagenes/subir-multiples
     * 
     * Form-data:
     * - files: archivos de imagen (multiple)
     * - idEmpleado: ID del empleado
     */
    @PostMapping(value="/subir-multiples", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> subirImagenesMultiples(
            @RequestPart("files") MultipartFile[] files,
            @RequestParam("idEmpleado") Integer idEmpleado) {
        try {
            if (files == null || files.length == 0) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "No se enviaron archivos");
                return ResponseEntity.badRequest().body(error);
            }
            
            List<ImagenResponseDTO> imagenesSubidas = 
                imagenService.subirImagenesMasivas(files, idEmpleado);
            
            Map<String, Object> response = new HashMap<>();
            response.put("mensaje", "Se subieron " + imagenesSubidas.size() + " imágenes exitosamente");
            response.put("imagenes", imagenesSubidas);
            response.put("total", imagenesSubidas.size());
            response.put("intentadas", files.length);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
/* ```

---

## 9. Estructura de directorios creada

Cuando ejecutes la aplicación, se creará automáticamente:
```
tu-proyecto/
└── uploads/
    └── imagenes/
        ├── abc123-def456-ghi789.jpg
        ├── xyz987-uvw654-rst321.png
        └── ...
```

---

## 10. Ejemplos de uso

### Subir imagen con Postman:
```
POST http://localhost:8080/api/imagenes/subir
Body: form-data
- Key: file, Type: File, Value: [seleccionar archivo]
- Key: idEmpleado, Type: Text, Value: 1
```

### Ver imagen en el navegador:
```
http://localhost:8080/api/imagenes/descargar/abc123-def456.jpg */