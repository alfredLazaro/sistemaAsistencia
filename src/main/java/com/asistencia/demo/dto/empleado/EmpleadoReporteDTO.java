package com.asistencia.demo.dto.empleado;

import java.util.List;

import com.asistencia.demo.dto.asistencia.AsistenciaResponseDTO;
import com.asistencia.demo.dto.horario.HorarioResponseDTO;

public class EmpleadoReporteDTO {
    private Integer idUsuario;
    private String nombre;
    private String apellido;
    private String email;
    private String carnet;
    private String cargo;
    private Boolean activo;
    private String telefono;
    private List<HorarioResponseDTO> horarios;
    private List<AsistenciaResponseDTO> asistencias;
    // Constructores
    public EmpleadoReporteDTO() {}

    public EmpleadoReporteDTO(Integer idUsuario, String nombre, String apellido, String email, 
                              String cedulaIdentidad, String cargo, Boolean activo) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        carnet = cedulaIdentidad;
        this.cargo = cargo;
        this.activo = activo;
    }

    public EmpleadoReporteDTO(Integer idUsuario, String nombre, String apellido, String email,
                              String cedulaIdentidad, String cargo, Boolean activo, String telefono) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        carnet = cedulaIdentidad;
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

    public String getcedulaIdentidad() { 
        return carnet; 
    }
    
    public void setcedulaIdentidad(String cedulaIdentidad) { 
        carnet = cedulaIdentidad; 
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

    public List<AsistenciaResponseDTO> getAsistencias(){ return asistencias;}
    public void setAsistencias(List<AsistenciaResponseDTO> asistencias){ this.asistencias=asistencias;}
}
