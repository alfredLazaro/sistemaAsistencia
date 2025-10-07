package com.asistencia.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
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
/*     @OneToMany(mappedBy = "empleado", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Horario> horarios = new ArrayList<>(); */
    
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
