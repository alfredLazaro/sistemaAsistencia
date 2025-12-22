package com.asistencia.demo.dto.descriptor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;


/**
 * DTO para crear un descriptor individual
 */
public class CrearDescriptorRequest {
    
    @NotNull(message = "El ID de la imagen es obligatorio")
    private Integer idImagen;
    
    @NotNull(message = "El vector de características es obligatorio (el arreglo de descriptores)")
    private String vectorCaracteristicas;
    
    @NotNull(message = "La confianza de detección es obligatoria")
    @Min(value = 0, message = "La confianza debe ser mayor o igual a 0")
    @Max(value = 1, message = "La confianza debe ser menor o igual a 1")
    private Double confianzaDeteccion;
    
    private Integer numRostrosDetectados;
    private String puntosFaciales;
    
    // Constructores
    public CrearDescriptorRequest() {}
    
    public CrearDescriptorRequest(Integer idImagen, String vectorCaracteristicas, Double confianzaDeteccion) {
        this.idImagen = idImagen;
        this.vectorCaracteristicas = vectorCaracteristicas;
        this.confianzaDeteccion = confianzaDeteccion;
    }
    
    // Getters y Setters
    public Integer getIdImagen() { return idImagen; }
    public void setIdImagen(Integer idImagen) { this.idImagen = idImagen; }
    
    public String getVectorCaracteristicas() { return vectorCaracteristicas; }
    public void setVectorCaracteristicas(String vectorCaracteristicas) { 
        this.vectorCaracteristicas = vectorCaracteristicas; 
    }
    
    public Double getConfianzaDeteccion() { return confianzaDeteccion; }
    public void setConfianzaDeteccion(Double confianzaDeteccion) { 
        this.confianzaDeteccion = confianzaDeteccion; 
    }
    
    public Integer getNumRostrosDetectados() { return numRostrosDetectados; }
    public void setNumRostrosDetectados(Integer numRostrosDetectados) { 
        this.numRostrosDetectados = numRostrosDetectados; 
    }
    
    public String getPuntosFaciales() { return puntosFaciales; }
    public void setPuntosFaciales(String puntosFaciales) { 
        this.puntosFaciales = puntosFaciales; 
    }
}