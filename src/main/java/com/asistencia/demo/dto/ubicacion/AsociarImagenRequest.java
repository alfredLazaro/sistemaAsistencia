package com.asistencia.demo.dto.ubicacion;
public class AsociarImagenRequest {
    private Integer idImagen;

    // Constructor vacío
    public AsociarImagenRequest() {}

    // Constructor con parámetros
    public AsociarImagenRequest(Integer idImagen) {
        this.idImagen = idImagen;
    }

    // Getters y Setters
    public Integer getIdImagen() {
        return idImagen;
    }

    public void setIdImagen(Integer idImagen) {
        this.idImagen = idImagen;
    }
}