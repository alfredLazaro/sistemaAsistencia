package com.asistencia.demo.dto.ubicacion;

public class UbicacionResumenDTO {
    private Integer idUbicacion;
    private String nombre;
    private String direccion;
    private Boolean estaActiva; // Si radioPermitidoMetros > 0
    
    // Constructores
    public UbicacionResumenDTO() {}
    
    public UbicacionResumenDTO(Integer idUbicacion, String nombre, String direccion, Boolean estaActiva) {
        this.idUbicacion = idUbicacion;
        this.nombre = nombre;
        this.direccion = direccion;
        this.estaActiva = estaActiva;
    }
    
    // Getters y Setters
    public Integer getIdUbicacion() { return idUbicacion; }
    public void setIdUbicacion(Integer idUbicacion) { this.idUbicacion = idUbicacion; }
    
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    
    public Boolean getEstaActiva() { return estaActiva; }
    public void setEstaActiva(Boolean estaActiva) { this.estaActiva = estaActiva; }
}