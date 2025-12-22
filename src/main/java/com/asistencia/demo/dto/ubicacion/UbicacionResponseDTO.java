package com.asistencia.demo.dto.ubicacion;

public class UbicacionResponseDTO {
    private Integer idUbicacion;
    private String nombre;
    private String direccion;
    private Double latitud;
    private Double longitud;
    private Integer radioPermitidoMetros;
    private Integer totalAsistencias;
    private String urlImagen;
    // Constructores
    public UbicacionResponseDTO() {}
    
    public UbicacionResponseDTO(Integer idUbicacion, String nombre, String direccion, 
                               Double latitud, Double longitud, Integer radioPermitidoMetros) {
        this.idUbicacion = idUbicacion;
        this.nombre = nombre;
        this.direccion = direccion;
        this.latitud = latitud;
        this.longitud = longitud;
        this.radioPermitidoMetros = radioPermitidoMetros;
    }
    
    // Getters y Setters
    public Integer getIdUbicacion() { return idUbicacion; }
    public void setIdUbicacion(Integer idUbicacion) { this.idUbicacion = idUbicacion; }
    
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
    
    public Integer getTotalAsistencias() { return totalAsistencias; }
    public void setTotalAsistencias(Integer totalAsistencias) { this.totalAsistencias = totalAsistencias; }
    public String getUrlImagen(){return urlImagen;}
    public void setUrlImagen(String urlImagen){this.urlImagen=urlImagen;}
}