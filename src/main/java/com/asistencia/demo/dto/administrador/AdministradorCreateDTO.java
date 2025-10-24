package com.asistencia.demo.dto.administrador;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public class AdministradorCreateDTO {
    
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 30, message = "El nombre debe tener entre 2 y 30 caracteres")
    @Schema(example="Gardo")
    private String nombre;
    
    @NotBlank(message = "El apellido es obligatorio")
    @Size(min = 2, max = 40, message = "El apellido debe tener entre 2 y 40 caracteres")
    @Schema(example="Cereso Lopes")
    private String apellido;
    
    @NotBlank(message = "La cédula de identidad es obligatoria")
    @Size(min = 6, max = 15, message = "La cédula debe tener entre 6 y 15 caracteres")
    @Schema(example="1234123525")
    private String cedulaIdentidad;
    
    @NotBlank(message = "El correo institucional es obligatorio")
    @Email(message = "El formato del correo no es válido")
    @Size(max = 100, message = "El correo no puede exceder 100 caracteres")
    @Schema(example="34123541@est.umss.edu")
    private String correoInstitucional;
    
    @Size(max = 15, message = "El teléfono no puede exceder 15 caracteres")
    @Schema(example="+591 63656733")
    private String telefono;
    
    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(min = 4, max = 20, message = "El nombre de usuario debe tener entre 4 y 20 caracteres")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "El nombre de usuario solo puede contener letras, números y guiones bajos")
    @Schema(example="adm")
    private String nombreUsuario;
    
    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 6, max = 30, message = "La contraseña debe tener entre 6 y 30 caracteres")
    @Schema(example="adm123")
    private String password;
    
    // Constructores
    public AdministradorCreateDTO() {}
    
    public AdministradorCreateDTO(String nombre, String apellido, String cedulaIdentidad, 
                                 String correoInstitucional, String telefono, 
                                 String nombreUsuario, String password) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.cedulaIdentidad = cedulaIdentidad;
        this.correoInstitucional = correoInstitucional;
        this.telefono = telefono;
        this.nombreUsuario = nombreUsuario;
        this.password = password;
    }
    
    // Getters y Setters
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    
    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }
    
    public String getCedulaIdentidad() { return cedulaIdentidad; }
    public void setCedulaIdentidad(String cedulaIdentidad) { this.cedulaIdentidad = cedulaIdentidad; }
    
    public String getCorreoInstitucional() { return correoInstitucional; }
    public void setCorreoInstitucional(String correoInstitucional) { this.correoInstitucional = correoInstitucional; }
    
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    
    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}