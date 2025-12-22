package com.asistencia.demo.dto.descriptor;

import java.util.List;

/**
 * DTO para respuesta batch
 */
public class CrearDescriptoresBatchResponse {
    
    private int totalRecibidos;
    private int exitosos;
    private int fallidos;
    private List<DescriptorResponse> resultados;
    private String mensajeGeneral;
    
    public CrearDescriptoresBatchResponse() {}
    
    public CrearDescriptoresBatchResponse(
            int totalRecibidos, 
            int exitosos, 
            int fallidos, 
            List<DescriptorResponse> resultados) {
        this.totalRecibidos = totalRecibidos;
        this.exitosos = exitosos;
        this.fallidos = fallidos;
        this.resultados = resultados;
        
        if (fallidos == 0) {
            this.mensajeGeneral = "Todos los descriptores se crearon exitosamente";
        } else if (exitosos == 0) {
            this.mensajeGeneral = "No se pudo crear ningún descriptor";
        } else {
            this.mensajeGeneral = String.format(
                "Se crearon %d de %d descriptores", exitosos, totalRecibidos
            );
        }
    }
    
    // Getters y Setters
    public int getTotalRecibidos() { return totalRecibidos; }
    public void setTotalRecibidos(int totalRecibidos) { this.totalRecibidos = totalRecibidos; }
    
    public int getExitosos() { return exitosos; }
    public void setExitosos(int exitosos) { this.exitosos = exitosos; }
    
    public int getFallidos() { return fallidos; }
    public void setFallidos(int fallidos) { this.fallidos = fallidos; }
    
    public List<DescriptorResponse> getResultados() { return resultados; }
    public void setResultados(List<DescriptorResponse> resultados) { 
        this.resultados = resultados; 
    }
    
    public String getMensajeGeneral() { return mensajeGeneral; }
    public void setMensajeGeneral(String mensajeGeneral) { 
        this.mensajeGeneral = mensajeGeneral; 
    }
}