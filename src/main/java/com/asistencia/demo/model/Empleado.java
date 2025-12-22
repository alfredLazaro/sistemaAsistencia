package com.asistencia.demo.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name="empleado")
@PrimaryKeyJoinColumn(name = "id_usuario")
public class Empleado extends Usuario{

    @Column( name = "cargo")
    private String cargo;

    @Column( name = "activo")
    private boolean activo = true;

    //relacion uno a muchos: cada empleado tiene un horario asignado
    @OneToMany(mappedBy = "empleado", cascade = CascadeType.ALL,fetch = FetchType.LAZY, orphanRemoval = true)
    private List<Horario> horarios;

    //relacion uno a muchos: un empleado tiene muchas asistencia
    @OneToMany(mappedBy = "empleado", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Asistencia> asistencias;

    @OneToMany(mappedBy = "empleado", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Imagen> imagenes;

    @ManyToOne
    @JoinColumn(name = "ubicacion_id") 
    private Ubicacion ubicacion;
    public Empleado(){}

    public Empleado(String nombre, String apellido, String cedulaIdentidad, String correoInstitucional, String telefono, String cargo) {
        super(nombre, apellido, cedulaIdentidad, correoInstitucional, telefono,Rol.ROLE_EMPLEADO);
        this.cargo = cargo;
    }

    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public List<Horario> getHorarios() { return horarios; }
    public void setHorarios(List<Horario> horarios) { this.horarios = horarios; }

    public List<Asistencia> getAsistencias() { return asistencias; }
    public void setAsistencias(List<Asistencia> asistencias) { this.asistencias = asistencias; }

    public List<Imagen> getImagenes(){ return imagenes;}
    public void setImagenes(List<Imagen> imagenes) { this.imagenes=imagenes;}
    public Ubicacion getUbicacion(){ return ubicacion;}
    public void setUbicacion(Ubicacion ubicacion){ this.ubicacion=ubicacion;}
}