package com.asistencia.demo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class EstudianteDTO {
    
    private Integer idEstudiante;
    
    @NotBlank(message = "La cédula de identidad es obligatoria")
    @Size(min = 5, max = 20, message = "La cédula debe tener entre 5 y 20 caracteres")
    private String cedulaIdentidad;
    
    @NotBlank(message = "El correo institucional es obligatorio")
    @Email(message = "El formato del correo no es válido")
    @Size(max = 100, message = "El correo no puede exceder los 100 caracteres")
    private String correoInstitucional;
    
    @Pattern(regexp = "^\\+?[0-9\\s\\-\\(\\)]{7,15}$", message = "Formato de número celular inválido")
    @Size(max = 15, message = "El número celular no puede exceder los 15 caracteres")
    private String nroCelular;
    
    private LocalDateTime creationDate;
    private LocalDateTime updateDate;

    // Constructores
    public EstudianteDTO() {}
    
    public EstudianteDTO(String cedulaIdentidad, String correoInstitucional, String nroCelular) {
        this.cedulaIdentidad = cedulaIdentidad;
        this.correoInstitucional = correoInstitucional;
        this.nroCelular = nroCelular;
    }

    // Getters y Setters
    public Integer getIdEstudiante() { return idEstudiante; }
    public void setIdEstudiante(Integer idEstudiante) { this.idEstudiante = idEstudiante; }
    
    public String getCedulaIdentidad() { return cedulaIdentidad; }
    public void setCedulaIdentidad(String cedulaIdentidad) { this.cedulaIdentidad = cedulaIdentidad; }
    
    public String getCorreoInstitucional() { return correoInstitucional; }
    public void setCorreoInstitucional(String correoInstitucional) { this.correoInstitucional = correoInstitucional; }
    
    public String getNroCelular() { return nroCelular; }
    public void setNroCelular(String nroCelular) { this.nroCelular = nroCelular; }
    
    public LocalDateTime getCreationDate() { return creationDate; }
    public void setCreationDate(LocalDateTime creationDate) { this.creationDate = creationDate; }
    
    public LocalDateTime getUpdateDate() { return updateDate; }
    public void setUpdateDate(LocalDateTime updateDate) { this.updateDate = updateDate; }
}