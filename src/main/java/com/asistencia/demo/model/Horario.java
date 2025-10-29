package com.asistencia.demo.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
@Entity
@Table(name = "horario")
public class Horario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idHorario;
    
    @Column(name = "dia_semana", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private DiaSemana diaSemana; // LUNES, MARTES, MIERCOLES, etc.
    
    @Column(name = "hora_entrada", nullable = false)
    private LocalTime horaEntrada;
    
    @Column(name = "hora_salida", nullable = false)
    private LocalTime horaSalida;
    
    @Column(name = "tolerancia_minutos")
    private Integer toleranciaMinutos = 10;
    
    // Relación MUCHOS a UNO: Muchos horarios pertenecen a UN empleado
    @ManyToOne
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;
    // Relación UNO a MUCHOS: Un horario puede tener MUCHAS asistencias
    @OneToMany(mappedBy = "horario")
    private List<Asistencia> asistencias;
    public Horario() {}

    public Horario(DiaSemana diaSemana, LocalTime horaEntrada, LocalTime horaSalida, Empleado empleado) {
        this.diaSemana = diaSemana;
        this.horaEntrada = horaEntrada;
        this.horaSalida = horaSalida;
        this.empleado = empleado;
    }

    public Horario(DiaSemana diaSemana, LocalTime horaEntrada, LocalTime horaSalida, Integer toleranciaMinutos, Empleado empleado) {
        this.diaSemana = diaSemana;
        this.horaEntrada = horaEntrada;
        this.horaSalida = horaSalida;
        this.toleranciaMinutos = toleranciaMinutos;
        this.empleado = empleado;
    }

    // Métodos de utilidad
    public boolean esHorarioValidoParaFecha(LocalDate fecha) {
        return this.diaSemana.equals(obtenerDiaSemanaDesdeFecha(fecha));
    }
    
    public boolean estaDentroDelHorario(LocalTime hora) {
        return !hora.isBefore(horaEntrada) && !hora.isAfter(horaSalida);
    }
    
    public boolean esPuntual(LocalTime horaMarcada) {
        LocalTime horaMaxima = horaEntrada.plusMinutes(toleranciaMinutos);
        return !horaMarcada.isAfter(horaMaxima);
    }
    
    private DiaSemana obtenerDiaSemanaDesdeFecha(LocalDate fecha) {
        return DiaSemana.valueOf(fecha.getDayOfWeek().name());
    }
    public Integer getIdHorario() { return idHorario; }
    public void setIdHorario(Integer idHorario) { this.idHorario = idHorario; }
    
    public DiaSemana getDiaSemana() { return diaSemana; }
    public void setDiaSemana(DiaSemana diaSemana) { this.diaSemana = diaSemana; }
    
    public LocalTime getHoraEntrada() { return horaEntrada; }
    public void setHoraEntrada(LocalTime horaEntrada) { this.horaEntrada = horaEntrada; }
    
    public LocalTime getHoraSalida() { return horaSalida; }
    public void setHoraSalida(LocalTime horaSalida) { this.horaSalida = horaSalida; }
    
    public Integer getToleranciaMinutos() { return toleranciaMinutos; }
    public void setToleranciaMinutos(Integer toleranciaMinutos) { this.toleranciaMinutos = toleranciaMinutos; }
    
    public Empleado getEmpleado() { return empleado; }
    public void setEmpleado(Empleado empleado) { this.empleado = empleado; }

    // Métodos útiles para manejar horarios
/*     public void agregarHorario(Horario horario) {
        horarios.add(horario);
        horario.setEmpleado(this);
    } */
/* 
    public void removerHorario(Horario horario) {
        horarios.remove(horario);
        horario.setEmpleado(null);
    } */
}
