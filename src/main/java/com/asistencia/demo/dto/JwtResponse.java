package com.asistencia.demo.dto;

public class JwtResponse {
    private String token;
    private String type = "Bearer";
    private Integer idUsuario;
    private String nombreUsuario;
    private String correoInstitucional;
    private String rol;

    public JwtResponse(String token, Integer idUsuario, String nombreUsuario, String correoInstitucional, String rol) {
        this.token = token;
        this.idUsuario = idUsuario;
        this.nombreUsuario = nombreUsuario;
        this.correoInstitucional = correoInstitucional;
        this.rol = rol;
    }

    // Getters y Setters
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }
    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    public String getCorreoInstitucional() { return correoInstitucional; }
    public void setCorreoInstitucional(String correoInstitucional) { this.correoInstitucional = correoInstitucional; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}