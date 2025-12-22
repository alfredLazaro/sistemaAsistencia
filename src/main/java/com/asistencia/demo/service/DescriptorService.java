package com.asistencia.demo.service;

import com.asistencia.demo.dto.descriptor.CrearDescriptorRequest;
import com.asistencia.demo.dto.descriptor.DescriptorResponse;
import com.asistencia.demo.model.Descriptor;
import com.asistencia.demo.model.Imagen;
import com.asistencia.demo.repository.DescriptorRepository;
import com.asistencia.demo.repository.ImagenRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class DescriptorService {
    
    @Autowired
    private DescriptorRepository descriptorRepository;
    
    @Autowired
    private ImagenRepository imagenRepository;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * Crea y guarda un descriptor para una imagen
     * @param idImagen ID de la imagen
     * @param vectorCaracteristicas Array de 128 valores (desde Face-API.js)
     * @param confianzaDeteccion Score de confianza (0-1)
     * @return Descriptor guardado
     */
    @Transactional
    public Descriptor crearDescriptor(Integer idImagen, double[] vectorCaracteristicas, Double confianzaDeteccion) {
        // Verificar que la imagen existe
        Imagen imagen = imagenRepository.findById(idImagen)
                .orElseThrow(() -> new RuntimeException("Imagen no encontrada con ID: " + idImagen));
        
        // Verificar que no tenga descriptor previo
        if (descriptorRepository.existsByImagen_IdImagen(idImagen)) {
            throw new RuntimeException("La imagen ya tiene un descriptor asociado");
        }
        
        // Convertir array a JSON
        String vectorJson;
        try {
            vectorJson = objectMapper.writeValueAsString(vectorCaracteristicas);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error al convertir vector a JSON", e);
        }
        
        // Crear descriptor
        Descriptor descriptor = new Descriptor();
        descriptor.setImagen(imagen);
        descriptor.setVectorCaracteristicas(vectorJson);
        descriptor.setConfianzaDeteccion(confianzaDeteccion);
        descriptor.setFechaGeneracion(LocalDateTime.now());
        descriptor.setValido(true);
        descriptor.setModeloUtilizado("faceRecognitionNet");
        descriptor.setVersionModelo("1.0");
        
        return descriptorRepository.save(descriptor);
    }
    
    /**
     * Crea descriptor desde JSON string (más directo desde frontend)
     */
    @Transactional
    public Descriptor crearDescriptorDesdeJson(Integer idImagen, String vectorJson, Double confianzaDeteccion) {
        Imagen imagen = imagenRepository.findById(idImagen)
                .orElseThrow(() -> new RuntimeException("Imagen no encontrada con ID: " + idImagen));
        
        if (descriptorRepository.existsByImagen_IdImagen(idImagen)) {
            throw new RuntimeException("La imagen ya tiene un descriptor asociado");
        }
        
        Descriptor descriptor = new Descriptor();
        descriptor.setImagen(imagen);
        descriptor.setVectorCaracteristicas(vectorJson);
        descriptor.setConfianzaDeteccion(confianzaDeteccion);
        
        return descriptorRepository.save(descriptor);
    }
    
    /**
     * Actualiza un descriptor existente
     */
    @Transactional
    public Descriptor actualizarDescriptor(Integer idDescriptor, double[] nuevoVector, Double nuevaConfianza) {
        Descriptor descriptor = descriptorRepository.findById(idDescriptor)
                .orElseThrow(() -> new RuntimeException("Descriptor no encontrado"));
        
        try {
            String vectorJson = objectMapper.writeValueAsString(nuevoVector);
            descriptor.setVectorCaracteristicas(vectorJson);
            descriptor.setConfianzaDeteccion(nuevaConfianza);
            descriptor.setFechaGeneracion(LocalDateTime.now());
            
            return descriptorRepository.save(descriptor);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error al actualizar descriptor", e);
        }
    }
    
    /**
     * Obtiene el descriptor de una imagen
     */
    @Transactional(readOnly = true)
    public Optional<Descriptor> obtenerDescriptorPorImagen(Integer idImagen) {
        return descriptorRepository.findByImagen_IdImagen(idImagen);
    }
    
    /**
     * Obtiene todos los descriptores válidos de un empleado
     */
    @Transactional(readOnly = true)
    public List<Descriptor> obtenerDescriptoresPorEmpleado(Integer idEmpleado) {
        return descriptorRepository.findDescriptoresValidosByEmpleado(idEmpleado);
    }
    
    /**
     * MÉTODO CRÍTICO: Obtiene todos los descriptores para Face-API
     * Retorna todos los descriptores válidos de empleados activos
     */
    @Transactional(readOnly = true)
    public List<Descriptor> obtenerTodosDescriptoresParaReconocimiento() {
        List<Descriptor> descriptores= descriptorRepository.findAllDescriptoresValidos1();
        // Forzar carga de LOBs antes de cerrar la transacción
        descriptores.forEach(descriptor -> {
            // Acceder al campo LOB para forzar su carga
            String vector = descriptor.getVectorCaracteristicas();
            // También puedes usar initialize si es necesario
            // Hibernate.initialize(descriptor.getVectorCaracteristicas());
        });
        return descriptores;
    }
    @Transactional(readOnly = true)
    public List<Descriptor> obtenerTodosDescriptoresParaReconocimiento1() {
        // Carga todas las relaciones necesarias en una sola consulta
        return descriptorRepository.findAllParaReconocimiento();
    }
    /**
     * Crea múltiples descriptores en una sola transacción
     * @param requests Lista de solicitudes de descriptores
     * @param continuarEnErrores Si es true, continúa aunque algunos fallen
     * @return Lista de respuestas con éxitos y errores
     */
    @Transactional
    public List<DescriptorResponse> crearDescriptoresBatch(
            List<CrearDescriptorRequest> requests, 
            Boolean continuarEnErrores) {
        
        List<DescriptorResponse> respuestas = new ArrayList<>();
        
        for (CrearDescriptorRequest request : requests) {
            try {
                // Validar que la imagen existe
                Imagen imagen = imagenRepository.findById(request.getIdImagen())
                        .orElseThrow(() -> new RuntimeException(
                            "Imagen no encontrada con ID: " + request.getIdImagen()
                        ));
                
                // Verificar que no tenga descriptor previo
                if (descriptorRepository.existsByImagen_IdImagen(request.getIdImagen())) {
                    throw new RuntimeException("La imagen ya tiene un descriptor asociado");
                }
                
                //imagen.setDescriptor(null);
                // Crear descriptor
                Descriptor descriptor = new Descriptor();
                descriptor.setImagen(imagen);
                descriptor.setVectorCaracteristicas(request.getVectorCaracteristicas());
                descriptor.setConfianzaDeteccion(request.getConfianzaDeteccion());
                descriptor.setFechaGeneracion(LocalDateTime.now());
                descriptor.setValido(true);
                descriptor.setModeloUtilizado("faceRecognitionNet");
                descriptor.setVersionModelo("1.0");
                
                if (request.getNumRostrosDetectados() != null) {
                    descriptor.setNumRostrosDetectados(request.getNumRostrosDetectados());
                }
                
                if (request.getPuntosFaciales() != null) {
                    descriptor.setPuntosFaciales(request.getPuntosFaciales());
                }
                
                descriptor = descriptorRepository.save(descriptor);
                // ========== ACTUALIZAR RELACIÓN BIDIRECCIONAL ==========
                // Establecer el descriptor en la imagen
                imagen.setDescriptor(descriptor);
                imagenRepository.save(imagen); 
                // Respuesta exitosa
                respuestas.add(new DescriptorResponse(
                    descriptor.getIdDescriptor(),
                    request.getIdImagen(),
                    descriptor.getConfianzaDeteccion()
                ));
                
            } catch (Exception e) {
                // Respuesta con error
                respuestas.add(new DescriptorResponse(
                    request.getIdImagen(),
                    e.getMessage()
                ));
                
                // Si no debe continuar en errores, lanzar excepción para rollback
                if (!continuarEnErrores) {
                    throw new RuntimeException("Error en batch: " + e.getMessage(), e);
                }
            }
        }
        
        return respuestas;
    }
    /**
     * Invalida un descriptor (marca como no válido)
     */
    @Transactional
    public void invalidarDescriptor(Integer idDescriptor) {
        Descriptor descriptor = descriptorRepository.findById(idDescriptor)
                .orElseThrow(() -> new RuntimeException("Descriptor no encontrado"));
        
        descriptor.setValido(false);
        descriptorRepository.save(descriptor);
    }
    
    /**
     * Elimina un descriptor
     */
    @Transactional
    public void eliminarDescriptor(Integer idDescriptor) {
        descriptorRepository.deleteById(idDescriptor);
    }
    
    /**
     * Verifica si una imagen tiene descriptor
     */
    public boolean imagenTieneDescriptor(Integer idImagen) {
        return descriptorRepository.existsByImagen_IdImagen(idImagen);
    }
    
    /**
     * Cuenta descriptores de un empleado
     */
    public Long contarDescriptoresEmpleado(Long idEmpleado) {
        return descriptorRepository.contarDescriptoresByEmpleado(idEmpleado);
    }
    
    /**
     * Verifica si un empleado tiene descriptores suficientes
     * Recomendación: al menos 3 descriptores por empleado
     */
    public boolean empleadoTieneSuficientesDescriptores(Long idEmpleado) {
        Long cantidad = contarDescriptoresEmpleado(idEmpleado);
        return cantidad >= 3;
    }
    
    /**
     * Obtiene descriptores de baja calidad que requieren revisión
     */
    public List<Descriptor> obtenerDescriptoresBajaCalidad() {
        return descriptorRepository.findDescriptoresBajaCalidad();
    }
    
    /**
     * Obtiene el mejor descriptor de un empleado
     */
    public Optional<Descriptor> obtenerMejorDescriptor(Long idEmpleado) {
        List<Descriptor> descriptores = descriptorRepository.findMejorDescriptorByEmpleado(idEmpleado);
        return descriptores.isEmpty() ? Optional.empty() : Optional.of(descriptores.get(0));
    }
    
    /**
     * Regenera descriptor desde una imagen
     * Útil si cambias el modelo de IA
     */
    @Transactional
    public Descriptor regenerarDescriptor(Integer idDescriptor, double[] nuevoVector, Double nuevaConfianza) {
        return actualizarDescriptor(idDescriptor, nuevoVector, nuevaConfianza);
    }
    
    /**
     * Valida calidad del descriptor antes de guardar
     */
    public boolean esDescriptorCalidadAceptable(Double confianzaDeteccion) {
        return confianzaDeteccion != null && confianzaDeteccion >= 0.7;
    }
    
    /**
     * Obtiene estadísticas de descriptores
     */
    public DescriptorStats obtenerEstadisticas() {
        List<Descriptor> todos = descriptorRepository.findAll();
        long validos = todos.stream().filter(Descriptor::getValido).count();
        long bajaCalidad = descriptorRepository.findDescriptoresBajaCalidad().size();
        
        return new DescriptorStats(
            todos.size(),
            validos,
            todos.size() - validos,
            bajaCalidad
        );
    }
    
    // Clase interna para estadísticas
    public static class DescriptorStats {
        public final long total;
        public final long validos;
        public final long invalidos;
        public final long bajaCalidad;
        
        public DescriptorStats(long total, long validos, long invalidos, long bajaCalidad) {
            this.total = total;
            this.validos = validos;
            this.invalidos = invalidos;
            this.bajaCalidad = bajaCalidad;
        }
    }
}