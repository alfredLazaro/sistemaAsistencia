package com.asistencia.demo.dto.ubicacion;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class UbicacionRequestDTO {
    
    @NotBlank(message = "El nombre de la ubicación es obligatorio")
    @Size(max = 100, message = "El nombre no puede exceder los 100 caracteres")
    private String nombre;
    
    @Size(max = 255, message = "La dirección no puede exceder los 255 caracteres")
    private String direccion;
    
    @NotNull(message = "La latitud es obligatoria")
    private Double latitud;
    
    @NotNull(message = "La longitud es obligatoria")
    private Double longitud;
    
    @Positive(message = "El radio permitido debe ser un número positivo")
    private Integer radioPermitidoMetros = 100;
    
    // Constructores
    public UbicacionRequestDTO() {}
    
    public UbicacionRequestDTO(String nombre, String direccion, Double latitud, Double longitud, Integer radioPermitidoMetros) {
        this.nombre = nombre;
        this.direccion = direccion;
        this.latitud = latitud;
        this.longitud = longitud;
        this.radioPermitidoMetros = radioPermitidoMetros;
    }
    
    // Getters y Setters
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    
    public Double getLatitud() { return latitud; }
    public void setLatitud(Double latitud) { this.latitud = latitud; }
    
    public Double getLongitud() { return longitud; }
    public void setLongitud(Double longitud) { this.longitud = longitud; }
    
    public Integer getRadioPermitidoMetros() { return radioPermitidoMetros; }
    public void setRadioPermitidoMetros(Integer radioPermitidoMetros) { this.radioPermitidoMetros = radioPermitidoMetros; }
}
