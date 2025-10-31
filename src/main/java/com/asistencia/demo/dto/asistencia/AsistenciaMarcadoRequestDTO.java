package com.asistencia.demo.dto.asistencia;

import java.time.LocalDateTime;

/**
 * DTO para el marcado automático de asistencia
 * El sistema determinará si es entrada o salida
 */
public class AsistenciaMarcadoRequestDTO {
    
    private Integer idEmpleado;
    private Double latitud;
    private Double longitud;
    private Integer idUbicacion; // Opcional si se infiere por coordenadas
    private LocalDateTime fechaHoraMarcado; // Opcional, por defecto now()
    
    // ========== CONSTRUCTORES ==========
    
    public AsistenciaMarcadoRequestDTO() {
    }
    
    public AsistenciaMarcadoRequestDTO(Integer idEmpleado, Double latitud, Double longitud) {
        this.idEmpleado = idEmpleado;
        this.latitud = latitud;
        this.longitud = longitud;
        this.fechaHoraMarcado = LocalDateTime.now();
    }
    
    public AsistenciaMarcadoRequestDTO(Integer idEmpleado, Double latitud, Double longitud, Integer idUbicacion) {
        this.idEmpleado = idEmpleado;
        this.latitud = latitud;
        this.longitud = longitud;
        this.idUbicacion = idUbicacion;
        this.fechaHoraMarcado = LocalDateTime.now();
    }
    
    public AsistenciaMarcadoRequestDTO(Integer idEmpleado, Double latitud, Double longitud, 
                                       Integer idUbicacion, LocalDateTime fechaHoraMarcado) {
        this.idEmpleado = idEmpleado;
        this.latitud = latitud;
        this.longitud = longitud;
        this.idUbicacion = idUbicacion;
        this.fechaHoraMarcado = fechaHoraMarcado;
    }
    
    // ========== GETTERS Y SETTERS ==========
    
    public Integer getIdEmpleado() {
        return idEmpleado;
    }
    
    public void setIdEmpleado(Integer idEmpleado) {
        this.idEmpleado = idEmpleado;
    }
    
    public Double getLatitud() {
        return latitud;
    }
    
    public void setLatitud(Double latitud) {
        this.latitud = latitud;
    }
    
    public Double getLongitud() {
        return longitud;
    }
    
    public void setLongitud(Double longitud) {
        this.longitud = longitud;
    }
    
    public Integer getIdUbicacion() {
        return idUbicacion;
    }
    
    public void setIdUbicacion(Integer idUbicacion) {
        this.idUbicacion = idUbicacion;
    }
    
    public LocalDateTime getFechaHoraMarcado() {
        return fechaHoraMarcado;
    }
    
    public void setFechaHoraMarcado(LocalDateTime fechaHoraMarcado) {
        this.fechaHoraMarcado = fechaHoraMarcado;
    }
    
    // ========== MÉTODOS ÚTILES ==========
    
    /**
     * Verifica si se proporcionó una fecha/hora de marcado
     * Si no, se debe usar LocalDateTime.now()
     */
    public boolean tieneFechaHoraMarcado() {
        return this.fechaHoraMarcado != null;
    }
    
    /**
     * Verifica si se proporcionó un ID de ubicación específico
     */
    public boolean tieneUbicacionEspecificada() {
        return this.idUbicacion != null;
    }
    
    /**
     * Valida que los datos mínimos requeridos estén presentes
     */
    public boolean esValido() {
        return this.idEmpleado != null && 
               this.latitud != null && 
               this.longitud != null;
    }
    
    @Override
    public String toString() {
        return "AsistenciaMarcadoRequestDTO{" +
                "idEmpleado=" + idEmpleado +
                ", latitud=" + latitud +
                ", longitud=" + longitud +
                ", idUbicacion=" + idUbicacion +
                ", fechaHoraMarcado=" + fechaHoraMarcado +
                '}';
    }
}
