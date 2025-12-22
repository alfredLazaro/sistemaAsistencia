package com.asistencia.demo.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
@Entity
@Table(name = "asistencia")
public class Asistencia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idAsistencia;
    
    @Column(name = "fecha_asistencia", nullable = false)
    private LocalDate fechaAsistencia;
    
    @Column(name = "hora_entrada_marcada")
    private LocalTime horaEntradaMarcada;
    
    @Column(name = "hora_salida_marcada")
    private LocalTime horaSalidaMarcada;
    
    @Column(name = "tipo_marcado", length = 20) // "ENTRADA", "SALIDA", "COMPLETO"
    private String tipoMarcado;
    
    @Column(name = "estado", length = 20) // "PUNTUAL", "TARDANZA"
    private String estado;
    
    @Column(name = "observaciones", length = 255)
    private String observaciones;
    
    // Relación MUCHOS a UNO: Muchas asistencias pertenecen a UN empleado
    @ManyToOne
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;
    
    // Relación MUCHOS a UNO: Una asistencia puede ser supervisada por UN administrador
    @ManyToOne
    @JoinColumn(name = "id_administrador_supervisor")
    private Administrador administradorSupervisor;
    
    // Relación MUCHOS a UNO: Una asistencia se marca desde UNA ubicación
    @ManyToOne
    @JoinColumn(name = "id_ubicacion")
    private Ubicacion ubicacion;
    // Relación MUCHOS a UNO: Una asistencia se marca para UN horario específico
    @ManyToOne
    @JoinColumn(name = "id_horario", nullable = false)
    private Horario horario;

    @Column(name = "creation_date")
    private LocalDateTime creationDate;
    
    public Asistencia() {
    }
    
    // Constructor para marcado de entrada
    public Asistencia(LocalDate fechaAsistencia, LocalTime horaEntradaMarcada, 
                     Empleado empleado, Ubicacion ubicacion, Horario horario) {
        this.fechaAsistencia = fechaAsistencia;
        this.horaEntradaMarcada = horaEntradaMarcada;
        this.empleado = empleado;
        this.ubicacion = ubicacion;
        this.horario = horario;
        this.tipoMarcado = "ENTRADA";
    }
    
    // Constructor para marcado completo (entrada y salida)
    public Asistencia(LocalDate fechaAsistencia, LocalTime horaEntradaMarcada, 
                     LocalTime horaSalidaMarcada, Empleado empleado, Ubicacion ubicacion) {
        this.fechaAsistencia = fechaAsistencia;
        this.horaEntradaMarcada = horaEntradaMarcada;
        this.horaSalidaMarcada = horaSalidaMarcada;
        this.empleado = empleado;
        this.ubicacion = ubicacion;
        this.tipoMarcado = "COMPLETO";
    }
    
    // Constructor con todos los parámetros
    public Asistencia(LocalDate fechaAsistencia, LocalTime horaEntradaMarcada, 
                     LocalTime horaSalidaMarcada, String tipoMarcado, String estado,
                     String observaciones, Empleado empleado, Administrador administradorSupervisor, 
                     Ubicacion ubicacion) {
        this.fechaAsistencia = fechaAsistencia;
        this.horaEntradaMarcada = horaEntradaMarcada;
        this.horaSalidaMarcada = horaSalidaMarcada;
        this.tipoMarcado = tipoMarcado;
        this.estado = estado;
        this.observaciones = observaciones;
        this.empleado = empleado;
        this.administradorSupervisor = administradorSupervisor;
        this.ubicacion = ubicacion;
    }
    
    @PrePersist
    protected void onCreate() {
        if (creationDate == null) {
            creationDate = LocalDateTime.now();
        }
    }
    
    // ========== GETTERS ==========
    
    public Integer getIdAsistencia() {
        return idAsistencia;
    }
    
    public LocalDate getFechaAsistencia() {
        return fechaAsistencia;
    }
    
    public LocalTime getHoraEntradaMarcada() {
        return horaEntradaMarcada;
    }
    
    public LocalTime getHoraSalidaMarcada() {
        return horaSalidaMarcada;
    }
    
    public String getTipoMarcado() {
        return tipoMarcado;
    }
    
    public String getEstado() {
        return estado;
    }
    
    public String getObservaciones() {
        return observaciones;
    }
    
    public Empleado getEmpleado() {
        return empleado;
    }
    
    public Administrador getAdministradorSupervisor() {
        return administradorSupervisor;
    }
    
    public Ubicacion getUbicacion() {
        return ubicacion;
    }
    
    public LocalDateTime getCreationDate() {
        return creationDate;
    }
    public Horario getHorario(){
        return horario;
    }
    // ========== SETTERS ==========
    
    public void setIdAsistencia(Integer idAsistencia) {
        this.idAsistencia = idAsistencia;
    }
    
    public void setFechaAsistencia(LocalDate fechaAsistencia) {
        this.fechaAsistencia = fechaAsistencia;
    }
    
    public void setHoraEntradaMarcada(LocalTime horaEntradaMarcada) {
        this.horaEntradaMarcada = horaEntradaMarcada;
    }
    
    public void setHoraSalidaMarcada(LocalTime horaSalidaMarcada) {
        this.horaSalidaMarcada = horaSalidaMarcada;
    }
    
    public void setTipoMarcado(String tipoMarcado) {
        this.tipoMarcado = tipoMarcado;
    }
    
    public void setEstado(String estado) {
        this.estado = estado;
    }
    
    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
    
    public void setEmpleado(Empleado empleado) {
        this.empleado = empleado;
    }
    
    public void setAdministradorSupervisor(Administrador administradorSupervisor) {
        this.administradorSupervisor = administradorSupervisor;
    }
    
    public void setUbicacion(Ubicacion ubicacion) {
        this.ubicacion = ubicacion;
    }
    
    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }
    public void setHorario(Horario horario){
        this.horario=horario;
    }
    // ========== MÉTODOS UTILES ==========
    
    // Método para marcar la salida
    public void marcarSalida(LocalTime horaSalida) {
        this.horaSalidaMarcada = horaSalida;
        if (this.horaEntradaMarcada != null && this.horaSalidaMarcada != null) {
            this.tipoMarcado = "COMPLETO";
        } else {
            this.tipoMarcado = "SALIDA";
        }
    }
    
    // Método para agregar observación
    public void agregarObservacion(String observacion) {
        if (this.observaciones == null) {
            this.observaciones = observacion;
        } else {
            this.observaciones += "; " + observacion;
        }
    }
    
    // Método para calcular si es asistencia completa
    public boolean esAsistenciaCompleta() {
        return "COMPLETO".equals(this.tipoMarcado);
    }
    
    // Método toString para debugging
    @Override
    public String toString() {
        return "Asistencia{" +
                "idAsistencia=" + idAsistencia +
                ", fechaAsistencia=" + fechaAsistencia +
                ", horaEntradaMarcada=" + horaEntradaMarcada +
                ", horaSalidaMarcada=" + horaSalidaMarcada +
                ", tipoMarcado='" + tipoMarcado + '\'' +
                ", estado='" + estado + '\'' +
                ", observaciones='" + observaciones + '\'' +
                ", empleado=" + (empleado != null ? empleado.getIdUsuario() : "null") +
                ", creationDate=" + creationDate +
                '}';
    }
}