package com.asistencia.demo.dto.login;

public class LoginResponseDTO {
    private Integer adminId;
    private String nombreUsuario;
    private String nombre;
    private String mensaje;

    // Constructor vacío (requerido por frameworks como Spring)
    public LoginResponseDTO() {}

    // Constructor con todos los campos
    public LoginResponseDTO(Integer adminId, String nombreUsuario, String nombre, String mensaje) {
        this.adminId = adminId;
        this.nombreUsuario = nombreUsuario;
        this.nombre = nombre;
        this.mensaje = mensaje;
    }

    // Getters
    public Integer getAdminId() {
        return adminId;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public String getMensaje() {
        return mensaje;
    }

    // Setters
    public void setAdminId(Integer adminId) {
        this.adminId = adminId;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}
