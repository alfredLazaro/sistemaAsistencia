package com.asistencia.demo.dto.empleado;

import com.asistencia.demo.dto.horario.HorarioResponseDTO;

import java.util.List;

public class EmpleadoCompletoDTO {
    private Integer idUsuario;
    private String nombre;
    private String apellido;
    private String email;
    private String numeroDocumento;
    private String cargo;
    private Boolean activo;
    private String telefono;
    private List<HorarioResponseDTO> horarios;

    // Constructores
    public EmpleadoCompletoDTO() {}

    public EmpleadoCompletoDTO(Integer idUsuario, String nombre, String apellido, String email, 
                              String numeroDocumento, String cargo, Boolean activo) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        this.numeroDocumento = numeroDocumento;
        this.cargo = cargo;
        this.activo = activo;
    }

    public EmpleadoCompletoDTO(Integer idUsuario, String nombre, String apellido, String email,
                              String numeroDocumento, String cargo, Boolean activo, String telefono) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        this.numeroDocumento = numeroDocumento;
        this.cargo = cargo;
        this.activo = activo;
        this.telefono = telefono;
    }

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

    public String getEmail() { 
        return email; 
    }
    
    public void setEmail(String email) { 
        this.email = email; 
    }

    public String getNumeroDocumento() { 
        return numeroDocumento; 
    }
    
    public void setNumeroDocumento(String numeroDocumento) { 
        this.numeroDocumento = numeroDocumento; 
    }

    public String getCargo() { 
        return cargo; 
    }
    
    public void setCargo(String cargo) { 
        this.cargo = cargo; 
    }

    public Boolean getActivo() { 
        return activo; 
    }
    
    public void setActivo(Boolean activo) { 
        this.activo = activo; 
    }

    public String getTelefono() { 
        return telefono; 
    }
    
    public void setTelefono(String telefono) { 
        this.telefono = telefono; 
    }

    public List<HorarioResponseDTO> getHorarios() { 
        return horarios; 
    }
    
    public void setHorarios(List<HorarioResponseDTO> horarios) { 
        this.horarios = horarios; 
    }
/* 
    public List<AsistenciaResumenDTO> getAsistencias() { 
        return asistencias; 
    }
    
    public void setAsistencias(List<AsistenciaResumenDTO> asistencias) { 
        this.asistencias = asistencias; 
    }

    public EstadisticasEmpleadoDTO getEstadisticas() { 
        return estadisticas; 
    }
    
    public void setEstadisticas(EstadisticasEmpleadoDTO estadisticas) { 
        this.estadisticas = estadisticas; 
    }

    // Métodos útiles
    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    public boolean tieneHorariosActivos() {
        return horarios != null && 
               horarios.stream().anyMatch(horario -> 
                   horario.getActivo() != null && horario.getActivo());
    }

    public int getTotalHorariosActivos() {
        if (horarios == null) return 0;
        return (int) horarios.stream()
                .filter(horario -> horario.getActivo() != null && horario.getActivo())
                .count();
    }

    public int getTotalAsistencias() {
        if (asistencias == null) return 0;
        return asistencias.size();
    } */

    @Override
    public String toString() {
        return "EmpleadoCompletoDTO{" +
                "idUsuario=" + idUsuario +
                ", nombre='" + nombre + '\'' +
                ", apellido='" + apellido + '\'' +
                ", email='" + email + '\'' +
                ", cargo='" + cargo + '\'' +
                ", activo=" + activo +
                ", totalHorarios=" + (horarios != null ? horarios.size() : 0) +
                '}';
    }
}