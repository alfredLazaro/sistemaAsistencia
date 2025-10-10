package com.asistencia.demo.dto;

public class LoginRequestDTO {
    private String nombreUsuario;
    private String contrasena;

    // Constructor vacío (necesario para frameworks como Spring)
    public LoginRequestDTO() {
    }

    // Constructor con parámetros (útil para crear instancias rápidamente)
    public LoginRequestDTO(String nombreUsuario, String contrasena) {
        this.nombreUsuario = nombreUsuario;
        this.contrasena = contrasena;
    }

    // Getters
    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getContrasena() {
        return contrasena;
    }

    // Setters
    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }
}
package com.asistencia.demo.dto;

public class LoginRequestDTO {
    private String nombreUsuario;
    private String contrasena;

    // Constructor vacío (necesario para frameworks como Spring)
    public LoginRequestDTO() {
    }

    // Constructor con parámetros (útil para crear instancias rápidamente)
    public LoginRequestDTO(String nombreUsuario, String contrasena) {
        this.nombreUsuario = nombreUsuario;
        this.contrasena = contrasena;
    }
    // Getters
    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getContrasena() {
        return contrasena;
    }
    // Setters
    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }
}
