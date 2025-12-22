package com.asistencia.demo.model;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entidad que almacena los descriptores faciales generados por Face-API.js
 * Cada imagen de empleado tiene un único descriptor (relación 1:1)
 */
@Entity
@Table(name = "descriptor")
public class Descriptor {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_descriptor")
    private Integer idDescriptor;
    
    /**
     * Relación uno a uno con Imagen
     * Cada imagen tiene un único descriptor
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_imagen", nullable = false, unique = true)
    private Imagen imagen;
    
    /**
     * Vector de 128 valores flotantes que representa las características únicas del rostro
     * Almacenado como JSON: "[0.123, -0.456, 0.789, ...]"
     * Este es el dato principal que Face-API.js utiliza para reconocimiento facial
     */
    @Lob
    @Column(name = "vector_caracteristicas", nullable = false, columnDefinition = "TEXT")
    private String vectorCaracteristicas;
    
    /**
     * Confianza de la detección facial (0.0 - 1.0)
     * - > 0.9: Excelente detección
     * - 0.7-0.9: Buena detección
     * - < 0.7: Calidad dudosa, considerar nueva foto
     */
    @Column(name = "confianza_deteccion", nullable = true)
    private Double confianzaDeteccion;
    
    /**
     * Fecha y hora en que se generó el descriptor
     */
    @Column(name = "fecha_generacion", nullable = true)
    private LocalDateTime fechaGeneracion;
    
    /**
     * Indica si el descriptor es válido para uso en reconocimiento
     * Se puede marcar como inválido si la calidad es baja
     */
    @Column(name = "valido", nullable = true)
    private Boolean valido = true;
    
    /**
     * Modelo de IA utilizado para generar el descriptor
     * Ejemplo: "faceRecognitionNet", "facenet", etc.
     */
    @Column(name = "modelo_utilizado", length = 50)
    private String modeloUtilizado = "faceRecognitionNet";
    
    /**
     * Versión del modelo (útil para migraciones futuras)
     */
    @Column(name = "version_modelo", length = 20)
    private String versionModelo = "1.0";
    
    /**
     * Puntos faciales detectados (68 landmarks)
     * Opcional: almacena los puntos clave del rostro como JSON
     * Formato: {"positions": [{x: 100, y: 150}, ...]}
     */
    @Lob
    @Column(name = "puntos_faciales", columnDefinition = "TEXT")
    private String puntosFaciales;
    
    /**
     * Número de rostros detectados en la imagen
     * Debería ser 1 para imágenes válidas
     */
    @Column(name = "num_rostros_detectados")
    private Integer numRostrosDetectados = 1;
    
    /**
     * Información adicional sobre la calidad de la imagen
     * Ejemplo: iluminación, nitidez, ángulo, etc.
     */
    @Column(name = "metadata_calidad", columnDefinition = "TEXT")
    private String metadataCalidad;
    
    // ========== CONSTRUCTORES ==========
    
    public Descriptor() {
        this.fechaGeneracion = LocalDateTime.now();
    }
    
    public Descriptor(Imagen imagen, String vectorCaracteristicas, Double confianzaDeteccion) {
        this();
        this.imagen = imagen;
        this.vectorCaracteristicas = vectorCaracteristicas;
        this.confianzaDeteccion = confianzaDeteccion;
    }
    
    // ========== MÉTODOS DE UTILIDAD ==========
    
    /**
     * Convierte el vector JSON a array de float para usar con Face-API
     * @return Array de 128 valores flotantes
     */
    public float[] getVectorComoArray() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            Double[] doubles = mapper.readValue(vectorCaracteristicas, Double[].class);
            float[] floats = new float[doubles.length];
            for (int i = 0; i < doubles.length; i++) {
                floats[i] = doubles[i].floatValue();
            }
            return floats;
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error al parsear vector de características", e);
        }
    }
    
    /**
     * Convierte un array de float a JSON string para almacenar
     * @param vector Array de 128 valores
     * @return JSON string
     */
    public static String arrayToJson(float[] vector) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.writeValueAsString(vector);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error al convertir vector a JSON", e);
        }
    }
    
    /**
     * Convierte un array de double a JSON string (formato de Face-API.js)
     * @param vector Array de 128 valores
     * @return JSON string
     */
    public static String arrayToJson(double[] vector) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.writeValueAsString(vector);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error al convertir vector a JSON", e);
        }
    }
    
    /**
     * Verifica si el descriptor tiene calidad suficiente para reconocimiento
     * @return true si la confianza es >= 0.7
     */
    public boolean esCalidadAceptable() {
        return confianzaDeteccion != null && confianzaDeteccion >= 0.7;
    }
    
    /**
     * Verifica si el descriptor es de excelente calidad
     * @return true si la confianza es >= 0.9
     */
    public boolean esCalidadExcelente() {
        return confianzaDeteccion != null && confianzaDeteccion >= 0.9;
    }
    
    /**
     * Obtiene el empleado asociado a través de la imagen
     * @return Empleado dueño de la imagen
     */
    public Empleado getEmpleado() {
        return imagen != null ? imagen.getEmpleado() : null;
    }
    
    /**
     * Marca el descriptor como inválido
     */
    public void invalidar() {
        this.valido = false;
    }
    
    /**
     * Verifica si la imagen tiene un solo rostro detectado
     * @return true si solo hay 1 rostro
     */
    public boolean tieneUnSoloRostro() {
        return numRostrosDetectados != null && numRostrosDetectados == 1;
    }
    
    @PrePersist
    protected void onCreate() {
        if (fechaGeneracion == null) {
            fechaGeneracion = LocalDateTime.now();
        }
        if (valido == null) {
            valido = true;
        }
    }
    
    @Override
    public String toString() {
        return "Descriptor{" +
                "idDescriptor=" + idDescriptor +
                ", imagenId=" + (imagen != null ? imagen.getIdImagen() : null) +
                ", confianzaDeteccion=" + confianzaDeteccion +
                ", valido=" + valido +
                ", fechaGeneracion=" + fechaGeneracion +
                '}';
    }
    
    // ========== GETTERS Y SETTERS ==========
    
    public Integer getIdDescriptor() {
        return idDescriptor;
    }
    
    public void setIdDescriptor(Integer idDescriptor) {
        this.idDescriptor = idDescriptor;
    }
    
    public Imagen getImagen() {
        return imagen;
    }
    
    public void setImagen(Imagen imagen) {
        this.imagen = imagen;
    }
    
    public String getVectorCaracteristicas() {
        return vectorCaracteristicas;
    }
    
    public void setVectorCaracteristicas(String vectorCaracteristicas) {
        this.vectorCaracteristicas = vectorCaracteristicas;
    }
    
    public Double getConfianzaDeteccion() {
        return confianzaDeteccion;
    }
    
    public void setConfianzaDeteccion(Double confianzaDeteccion) {
        this.confianzaDeteccion = confianzaDeteccion;
    }
    
    public LocalDateTime getFechaGeneracion() {
        return fechaGeneracion;
    }
    
    public void setFechaGeneracion(LocalDateTime fechaGeneracion) {
        this.fechaGeneracion = fechaGeneracion;
    }
    
    public Boolean getValido() {
        return valido;
    }
    
    public void setValido(Boolean valido) {
        this.valido = valido;
    }
    
    public String getModeloUtilizado() {
        return modeloUtilizado;
    }
    
    public void setModeloUtilizado(String modeloUtilizado) {
        this.modeloUtilizado = modeloUtilizado;
    }
    
    public String getVersionModelo() {
        return versionModelo;
    }
    
    public void setVersionModelo(String versionModelo) {
        this.versionModelo = versionModelo;
    }
    
    public String getPuntosFaciales() {
        return puntosFaciales;
    }
    
    public void setPuntosFaciales(String puntosFaciales) {
        this.puntosFaciales = puntosFaciales;
    }
    
    public Integer getNumRostrosDetectados() {
        return numRostrosDetectados;
    }
    
    public void setNumRostrosDetectados(Integer numRostrosDetectados) {
        this.numRostrosDetectados = numRostrosDetectados;
    }
    
    public String getMetadataCalidad() {
        return metadataCalidad;
    }
    
    public void setMetadataCalidad(String metadataCalidad) {
        this.metadataCalidad = metadataCalidad;
    }
}