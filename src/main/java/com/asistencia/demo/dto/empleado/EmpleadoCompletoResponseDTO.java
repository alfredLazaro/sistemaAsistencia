package com.asistencia.demo.dto.empleado;

import com.asistencia.demo.dto.horario.HorarioResponseDTO;
import com.asistencia.demo.dto.imagen.ImagenResponseDTO;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO de respuesta para operaciones masivas
 */
public class EmpleadoCompletoResponseDTO {
    
    private Integer idEmpleado;
    private String nombreEmpleado;
    private List<HorarioResponseDTO> horariosCreados;
    private List<ImagenResponseDTO> imagenesSubidas;
    private List<String> errores;
    private String mensaje;
    private boolean exitoso;
    
    // ========== CONSTRUCTORES ==========
    
    public EmpleadoCompletoResponseDTO() {
        this.horariosCreados = new ArrayList<>();
        this.imagenesSubidas = new ArrayList<>();
        this.errores = new ArrayList<>();
    }
    
    public EmpleadoCompletoResponseDTO(Integer idEmpleado, String nombreEmpleado) {
        this.idEmpleado = idEmpleado;
        this.nombreEmpleado = nombreEmpleado;
        this.horariosCreados = new ArrayList<>();
        this.imagenesSubidas = new ArrayList<>();
        this.errores = new ArrayList<>();
        this.exitoso = true;
    }
    
    // ========== GETTERS Y SETTERS ==========
    
    public Integer getIdEmpleado() {
        return idEmpleado;
    }
    
    public void setIdEmpleado(Integer idEmpleado) {
        this.idEmpleado = idEmpleado;
    }
    
    public String getNombreEmpleado() {
        return nombreEmpleado;
    }
    
    public void setNombreEmpleado(String nombreEmpleado) {
        this.nombreEmpleado = nombreEmpleado;
    }
    
    public List<HorarioResponseDTO> getHorariosCreados() {
        return horariosCreados;
    }
    
    public void setHorariosCreados(List<HorarioResponseDTO> horariosCreados) {
        this.horariosCreados = horariosCreados;
    }
    
    public List<ImagenResponseDTO> getImagenesSubidas() {
        return imagenesSubidas;
    }
    
    public void setImagenesSubidas(List<ImagenResponseDTO> imagenesSubidas) {
        this.imagenesSubidas = imagenesSubidas;
    }
    
    public List<String> getErrores() {
        return errores;
    }
    
    public void setErrores(List<String> errores) {
        this.errores = errores;
    }
    
    public String getMensaje() {
        return mensaje;
    }
    
    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
    
    public boolean isExitoso() {
        return exitoso;
    }
    
    public void setExitoso(boolean exitoso) {
        this.exitoso = exitoso;
    }
    
    // ========== MÉTODOS ÚTILES ==========
    
    public void agregarError(String error) {
        if (this.errores == null) {
            this.errores = new ArrayList<>();
        }
        this.errores.add(error);
        this.exitoso = false;
    }
    
    public void agregarHorario(HorarioResponseDTO horario) {
        if (this.horariosCreados == null) {
            this.horariosCreados = new ArrayList<>();
        }
        this.horariosCreados.add(horario);
    }
    
    public void agregarImagen(ImagenResponseDTO imagen) {
        if (this.imagenesSubidas == null) {
            this.imagenesSubidas = new ArrayList<>();
        }
        this.imagenesSubidas.add(imagen);
    }
    
    public boolean tieneErrores() {
        return this.errores != null && !this.errores.isEmpty();
    }
}