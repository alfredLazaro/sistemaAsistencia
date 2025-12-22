package com.asistencia.demo.dto.asistencia;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import com.asistencia.demo.dto.horario.HorarioResumenDTO;

/**
 * DTO de respuesta para el registro de asistencia
 * Contiene información detallada del resultado del marcado
 */
public class AsistenciaRegistroResponseDTO {
    
    private Integer idAsistencia;
    private String tipoMarcado; // "ENTRADA", "SALIDA", "ENTRADA_TARDIA", "SALIDA_SIN_ENTRADA"
    private String estadoAsistencia; // "PUNTUAL", "TARDANZA", "AUSENTE", "INCOMPLETO"
    private LocalDate fecha;
    private LocalTime horaMarcada;
    private LocalTime horaEntradaMarcada;
    private LocalTime horaSalidaMarcada;
    private String mensaje; // Mensaje descriptivo para el usuario
    private boolean exitoso;
    private String nombreEmpleado;
    private String ubicacionNombre;
    private HorarioResumenDTO horarioAplicado;
    private List<String> advertencias; // Advertencias o notas importantes
    
    // ========== CONSTRUCTORES ==========
    
    public AsistenciaRegistroResponseDTO() {
        this.advertencias = new ArrayList<>();
    }
    
    public AsistenciaRegistroResponseDTO(Integer idAsistencia, String tipoMarcado, 
                                         String estadoAsistencia, LocalDate fecha, 
                                         LocalTime horaMarcada, String mensaje, 
                                         boolean exitoso, String nombreEmpleado) {
        this.idAsistencia = idAsistencia;
        this.tipoMarcado = tipoMarcado;
        this.estadoAsistencia = estadoAsistencia;
        this.fecha = fecha;
        this.horaMarcada = horaMarcada;
        this.mensaje = mensaje;
        this.exitoso = exitoso;
        this.nombreEmpleado = nombreEmpleado;
        this.advertencias = new ArrayList<>();
    }
    
    // Constructor completo
    public AsistenciaRegistroResponseDTO(Integer idAsistencia, String tipoMarcado, 
                                         String estadoAsistencia, LocalDate fecha, 
                                         LocalTime horaMarcada, LocalTime horaEntradaMarcada,
                                         LocalTime horaSalidaMarcada, String mensaje, 
                                         boolean exitoso, String nombreEmpleado, 
                                         String ubicacionNombre, HorarioResumenDTO horarioAplicado, 
                                         List<String> advertencias) {
        this.idAsistencia = idAsistencia;
        this.tipoMarcado = tipoMarcado;
        this.estadoAsistencia = estadoAsistencia;
        this.fecha = fecha;
        this.horaMarcada = horaMarcada;
        this.horaEntradaMarcada = horaEntradaMarcada;
        this.horaSalidaMarcada = horaSalidaMarcada;
        this.mensaje = mensaje;
        this.exitoso = exitoso;
        this.nombreEmpleado = nombreEmpleado;
        this.ubicacionNombre = ubicacionNombre;
        this.horarioAplicado = horarioAplicado;
        this.advertencias = advertencias != null ? advertencias : new ArrayList<>();
    }
    
    // ========== MÉTODOS DE CONSTRUCCIÓN RÁPIDA ==========
    
    /**
     * Crea una respuesta exitosa de entrada
     */
    public static AsistenciaRegistroResponseDTO entradaExitosa(Integer idAsistencia, 
                                                                LocalDate fecha, 
                                                                LocalTime hora, 
                                                                String nombreEmpleado,
                                                                String estado) {
        AsistenciaRegistroResponseDTO dto = new AsistenciaRegistroResponseDTO();
        dto.setIdAsistencia(idAsistencia);
        dto.setTipoMarcado("ENTRADA");
        dto.setEstadoAsistencia(estado);
        dto.setFecha(fecha);
        dto.setHoraMarcada(hora);
        dto.setHoraEntradaMarcada(hora);
        dto.setMensaje("Entrada registrada exitosamente");
        dto.setExitoso(true);
        dto.setNombreEmpleado(nombreEmpleado);
        return dto;
    }
    
    /**
     * Crea una respuesta exitosa de salida
     */
    public static AsistenciaRegistroResponseDTO salidaExitosa(Integer idAsistencia, 
                                                               LocalDate fecha, 
                                                               LocalTime hora, 
                                                               String nombreEmpleado) {
        AsistenciaRegistroResponseDTO dto = new AsistenciaRegistroResponseDTO();
        dto.setIdAsistencia(idAsistencia);
        dto.setTipoMarcado("SALIDA");
        dto.setEstadoAsistencia("COMPLETO");
        dto.setFecha(fecha);
        dto.setHoraMarcada(hora);
        dto.setHoraSalidaMarcada(hora);
        dto.setMensaje("Salida registrada exitosamente");
        dto.setExitoso(true);
        dto.setNombreEmpleado(nombreEmpleado);
        return dto;
    }
    
    /**
     * Crea una respuesta de error
     */
    public static AsistenciaRegistroResponseDTO error(String mensaje) {
        AsistenciaRegistroResponseDTO dto = new AsistenciaRegistroResponseDTO();
        dto.setMensaje(mensaje);
        dto.setExitoso(false);
        return dto;
    }
    
    // ========== GETTERS Y SETTERS ==========
    
    public Integer getIdAsistencia() {
        return idAsistencia;
    }
    
    public void setIdAsistencia(Integer idAsistencia) {
        this.idAsistencia = idAsistencia;
    }
    
    public String getTipoMarcado() {
        return tipoMarcado;
    }
    
    public void setTipoMarcado(String tipoMarcado) {
        this.tipoMarcado = tipoMarcado;
    }
    
    public String getEstadoAsistencia() {
        return estadoAsistencia;
    }
    
    public void setEstadoAsistencia(String estadoAsistencia) {
        this.estadoAsistencia = estadoAsistencia;
    }
    
    public LocalDate getFecha() {
        return fecha;
    }
    
    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }
    
    public LocalTime getHoraMarcada() {
        return horaMarcada;
    }
    
    public void setHoraMarcada(LocalTime horaMarcada) {
        this.horaMarcada = horaMarcada;
    }
    
    public LocalTime getHoraEntradaMarcada() {
        return horaEntradaMarcada;
    }
    
    public void setHoraEntradaMarcada(LocalTime horaEntradaMarcada) {
        this.horaEntradaMarcada = horaEntradaMarcada;
    }
    
    public LocalTime getHoraSalidaMarcada() {
        return horaSalidaMarcada;
    }
    
    public void setHoraSalidaMarcada(LocalTime horaSalidaMarcada) {
        this.horaSalidaMarcada = horaSalidaMarcada;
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
    
    public String getNombreEmpleado() {
        return nombreEmpleado;
    }
    
    public void setNombreEmpleado(String nombreEmpleado) {
        this.nombreEmpleado = nombreEmpleado;
    }
    
    public String getUbicacionNombre() {
        return ubicacionNombre;
    }
    
    public void setUbicacionNombre(String ubicacionNombre) {
        this.ubicacionNombre = ubicacionNombre;
    }
    
    public HorarioResumenDTO getHorarioAplicado() {
        return horarioAplicado;
    }
    
    public void setHorarioAplicado(HorarioResumenDTO horarioAplicado) {
        this.horarioAplicado = horarioAplicado;
    }
    
    public List<String> getAdvertencias() {
        return advertencias;
    }
    
    public void setAdvertencias(List<String> advertencias) {
        this.advertencias = advertencias;
    }
    
    // ========== MÉTODOS ÚTILES ==========
    
    /**
     * Agrega una advertencia a la lista
     */
    public void agregarAdvertencia(String advertencia) {
        if (this.advertencias == null) {
            this.advertencias = new ArrayList<>();
        }
        this.advertencias.add(advertencia);
    }
    
    /**
     * Verifica si tiene advertencias
     */
    public boolean tieneAdvertencias() {
        return this.advertencias != null && !this.advertencias.isEmpty();
    }
    
    /**
     * Verifica si es un marcado de entrada
     */
    public boolean esEntrada() {
        return "ENTRADA".equals(this.tipoMarcado);
    }
    
    /**
     * Verifica si es un marcado de salida
     */
    public boolean esSalida() {
        return "SALIDA".equals(this.tipoMarcado);
    }
    
    /**
     * Verifica si fue puntual
     */
    public boolean esPuntual() {
        return "PUNTUAL".equals(this.estadoAsistencia);
    }
    
    /**
     * Verifica si hubo tardanza
     */
    public boolean esTardanza() {
        return "TARDANZA".equals(this.estadoAsistencia);
    }
    
    @Override
    public String toString() {
        return "AsistenciaRegistroResponseDTO{" +
                "idAsistencia=" + idAsistencia +
                ", tipoMarcado='" + tipoMarcado + '\'' +
                ", estadoAsistencia='" + estadoAsistencia + '\'' +
                ", fecha=" + fecha +
                ", horaMarcada=" + horaMarcada +
                ", mensaje='" + mensaje + '\'' +
                ", exitoso=" + exitoso +
                ", nombreEmpleado='" + nombreEmpleado + '\'' +
                ", ubicacionNombre='" + ubicacionNombre + '\'' +
                ", advertencias=" + advertencias +
                '}';
    }
}