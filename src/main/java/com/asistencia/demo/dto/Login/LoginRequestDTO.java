package com.asistencia.demo.dto.login;

public class LoginRequestDTO {

    private String nombreUsuario;
    private String password;

    // Constructor vacío (necesario para frameworks como Spring)
    public LoginRequestDTO() {
    }

    // Constructor con parámetros (útil para crear instancias rápidamente)
    public LoginRequestDTO(String nombreUsuario, String password) {
        this.nombreUsuario = nombreUsuario;
        this.password = password;
    }
    // Getters
    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getPassword() {
        return password;
    }
    // Setters
    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
