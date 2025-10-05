package com.asistencia.demo.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public class UsuarioDTO {

    private Integer idUsuario;

    @NotBlank(message = "El nombre no puede estar vacío")
    @Size(max = 30, message = "El nombre no puede tener más de 30 caracteres")
    private String nombre;

    @NotBlank(message = "El apellido no puede estar vacío")
    @Size(max = 40, message = "El apellido no puede tener más de 40 caracteres")
    private String apellido;

    @NotBlank(message = "La cédula de identidad es obligatoria")
    @Size(max = 20, message = "La cédula no puede tener más de 20 caracteres")
    private String cedulaIdentidad;

    @NotBlank(message = "El correo institucional es obligatorio")
    @Email(message = "El correo institucional debe tener un formato válido")
    @Size(max = 100, message = "El correo no puede tener más de 100 caracteres")
    private String correoInstitucional;

    @Size(max = 15, message = "El número de celular no puede tener más de 15 caracteres")
    private String telefono;

    private LocalDateTime creationDate;
    private LocalDateTime updateDate;

    public UsuarioDTO() {}

    public UsuarioDTO(Integer idUsuario, String nombre, String apellido, String cedulaIdentidad,
                      String correoInstitucional, String telefono,
                      LocalDateTime creationDate, LocalDateTime updateDate) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.apellido = apellido;
        this.cedulaIdentidad = cedulaIdentidad;
        this.correoInstitucional = correoInstitucional;
        this.telefono = telefono;
        this.creationDate = creationDate;
        this.updateDate = updateDate;
    }
    /* public static UsuarioDTO toDTO(Usuario usuario) {
    return new UsuarioDTO(
        usuario.getIdUsuario(),
        usuario.getNombre(),
        usuario.getApellido(),
        usuario.getCedulaIdentidad(),
        usuario.getCorreoInstitucional(),
        usuario.getTelefono(),
        usuario.getCreationDate(),
        usuario.getUpdateDate()
    );
} */

    // Getters y Setters
    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getCedulaIdentidad() {
        return cedulaIdentidad;
    }

    public void setCedulaIdentidad(String cedulaIdentidad) {
        this.cedulaIdentidad = cedulaIdentidad;
    }

    public String getCorreoInstitucional() {
        return correoInstitucional;
    }

    public void setCorreoInstitucional(String correoInstitucional) {
        this.correoInstitucional = correoInstitucional;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }

    public LocalDateTime getUpdateDate() {
        return updateDate;
    }

    public void setUpdateDate(LocalDateTime updateDate) {
        this.updateDate = updateDate;
    }
}
