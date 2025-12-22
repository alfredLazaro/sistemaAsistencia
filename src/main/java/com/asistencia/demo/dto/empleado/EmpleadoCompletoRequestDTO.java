package com.asistencia.demo.dto.empleado;

import com.asistencia.demo.dto.horario.HorarioRequestDTO;
import java.util.List;

/**
 * DTO para crear/actualizar empleado con horarios e imágenes
 */
public class EmpleadoCompletoRequestDTO {
    
    private Integer idEmpleado;
    private List<HorarioRequestDTO> horarios;
    // Las imágenes se manejarán como MultipartFile[] en el controlador
    
    // ========== CONSTRUCTORES ==========
    
    public EmpleadoCompletoRequestDTO() {
    }
    
    public EmpleadoCompletoRequestDTO(Integer idEmpleado, List<HorarioRequestDTO> horarios) {
        this.idEmpleado = idEmpleado;
        this.horarios = horarios;
    }
    
    // ========== GETTERS Y SETTERS ==========
    
    public Integer getIdEmpleado() {
        return idEmpleado;
    }
    public void setIdEmpleado(Integer idEmpleado) {
        this.idEmpleado = idEmpleado;
    }
    public List<HorarioRequestDTO> getHorarios() {
        return horarios;
    }
    public void setHorarios(List<HorarioRequestDTO> horarios) {
        this.horarios = horarios;
    }
}