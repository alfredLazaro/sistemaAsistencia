package com.asistencia.demo.dto.empleado;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public class EmpleadoCreateDTO {
    
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 30, message = "El nombre debe tener entre 2 y 30 caracteres")
    @Pattern(regexp = "^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$", message = "El nombre solo puede contener letras y espacios")
    @Schema(example="Jorge")
    private String nombre;
    
    @NotBlank(message = "El apellido es obligatorio")
    @Size(min = 2, max = 40, message = "El apellido debe tener entre 2 y 40 caracteres")
    @Pattern(regexp = "^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$", message = "El apellido solo puede contener letras y espacios")
    @Schema(example="Gonzales Reiaso")
    private String apellido;
    
    @NotBlank(message = "La cédula de identidad es obligatoria")
    @Size(min = 6, max = 15, message = "La cédula debe tener entre 6 y 15 caracteres")
    @Pattern(regexp = "^[0-9]+$", message = "La cédula solo puede contener números")
    @Schema(example="3412342153")
    private String cedulaIdentidad;
    
    @NotBlank(message = "El correo institucional es obligatorio")
    @Email(message = "El formato del correo no es válido")
    @Size(max = 100, message = "El correo no puede exceder 100 caracteres")
    @Schema(example="2068123412@est.umss.edu")
    private String correoInstitucional;
    
    @Size(max = 15, message = "El teléfono no puede exceder 15 caracteres")
    @Pattern(regexp = "^[0-9+\\-\\s]*$", message = "Formato de teléfono no válido")
    @Schema(example="+591 74013928")
    private String telefono;
    
    @NotBlank(message = "El cargo es obligatorio")
    @Size(min = 2, max = 100, message = "El cargo debe tener entre 2 y 100 caracteres")
    @Schema(example="Tester")
    private String cargo;
    
    // Constructores
    public EmpleadoCreateDTO() {}
    
    public EmpleadoCreateDTO(String nombre, String apellido, String cedulaIdentidad, 
                           String correoInstitucional, String telefono, String cargo) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.cedulaIdentidad = cedulaIdentidad;
        this.correoInstitucional = correoInstitucional;
        this.telefono = telefono;
        this.cargo = cargo;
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
    
    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }
}