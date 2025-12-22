package com.asistencia.demo.dto.descriptor;
/**
 * DTO para respuesta de creación de descriptor individual
 */
public class DescriptorResponse {
    
    private boolean success;
    private String mensaje;
    private Integer idDescriptor;
    private Integer idImagen;
    private Double confianza;
    private String error;
    
    // Constructor exitoso
    public DescriptorResponse(Integer idDescriptor, Integer idImagen, Double confianza) {
        this.success = true;
        this.mensaje = "Descriptor creado exitosamente";
        this.idDescriptor = idDescriptor;
        this.idImagen = idImagen;
        this.confianza = confianza;
    }
    
    // Constructor con error
    public DescriptorResponse(Integer idImagen, String error) {
        this.success = false;
        this.mensaje = "Error al crear descriptor";
        this.idImagen = idImagen;
        this.error = error;
    }
    
    // Getters y Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    
    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
    
    public Integer getIdDescriptor() { return idDescriptor; }
    public void setIdDescriptor(Integer idDescriptor) { this.idDescriptor = idDescriptor; }
    
    public Integer getIdImagen() { return idImagen; }
    public void setIdImagen(Integer idImagen) { this.idImagen = idImagen; }
    
    public Double getConfianza() { return confianza; }
    public void setConfianza(Double confianza) { this.confianza = confianza; }
    
    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
}
