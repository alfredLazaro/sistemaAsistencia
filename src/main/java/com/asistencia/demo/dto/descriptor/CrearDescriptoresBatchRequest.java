package com.asistencia.demo.dto.descriptor;

import java.util.List;

import jakarta.validation.constraints.NotNull;

/**
 * DTO para crear múltiples descriptores en batch
 */
public class CrearDescriptoresBatchRequest {
    
    @NotNull(message = "La lista de descriptores no puede ser nula")
    private List<CrearDescriptorRequest> descriptores;
    
    private Boolean continuarEnErrores = true; // Si true, continúa aunque algunos fallen
    
    // Constructores
    public CrearDescriptoresBatchRequest() {}
    
    public CrearDescriptoresBatchRequest(List<CrearDescriptorRequest> descriptores) {
        this.descriptores = descriptores;
    }
    
    // Getters y Setters
    public List<CrearDescriptorRequest> getDescriptores() { return descriptores; }
    public void setDescriptores(List<CrearDescriptorRequest> descriptores) { 
        this.descriptores = descriptores; 
    }
    
    public Boolean getContinuarEnErrores() { return continuarEnErrores; }
    public void setContinuarEnErrores(Boolean continuarEnErrores) { 
        this.continuarEnErrores = continuarEnErrores; 
    }
}
