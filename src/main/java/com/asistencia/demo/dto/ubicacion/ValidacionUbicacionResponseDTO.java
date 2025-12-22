package com.asistencia.demo.dto.ubicacion;

public class ValidacionUbicacionResponseDTO {
    private Boolean esValida;
    private String mensaje;
    private Double distanciaMetros;
    private Integer radioPermitido;
    private UbicacionResumenDTO ubicacion;
    
    // Constructores
    public ValidacionUbicacionResponseDTO() {}
    
    public ValidacionUbicacionResponseDTO(Boolean esValida, String mensaje, Double distanciaMetros, 
                                         Integer radioPermitido, UbicacionResumenDTO ubicacion) {
        this.esValida = esValida;
        this.mensaje = mensaje;
        this.distanciaMetros = distanciaMetros;
        this.radioPermitido = radioPermitido;
        this.ubicacion = ubicacion;
    }
    
    // Factory methods
    public static ValidacionUbicacionResponseDTO valida(Double distanciaMetros, Integer radioPermitido, UbicacionResumenDTO ubicacion) {
        return new ValidacionUbicacionResponseDTO(
            true, 
            "Ubicación válida. Distancia: " + String.format("%.2f", distanciaMetros) + " metros", 
            distanciaMetros, 
            radioPermitido, 
            ubicacion
        );
    }
    
    public static ValidacionUbicacionResponseDTO invalida(String mensaje, Double distanciaMetros, Integer radioPermitido, UbicacionResumenDTO ubicacion) {
        return new ValidacionUbicacionResponseDTO(
            false, 
            mensaje, 
            distanciaMetros, 
            radioPermitido, 
            ubicacion
        );
    }
    
    // Getters y Setters
    public Boolean getEsValida() { return esValida; }
    public void setEsValida(Boolean esValida) { this.esValida = esValida; }
    
    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
    
    public Double getDistanciaMetros() { return distanciaMetros; }
    public void setDistanciaMetros(Double distanciaMetros) { this.distanciaMetros = distanciaMetros; }
    
    public Integer getRadioPermitido() { return radioPermitido; }
    public void setRadioPermitido(Integer radioPermitido) { this.radioPermitido = radioPermitido; }
    
    public UbicacionResumenDTO getUbicacion() { return ubicacion; }
    public void setUbicacion(UbicacionResumenDTO ubicacion) { this.ubicacion = ubicacion; }
}