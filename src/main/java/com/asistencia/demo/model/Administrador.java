package com.asistencia.demo.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name= "administrador")
@PrimaryKeyJoinColumn(name="id_usuario")
public class Administrador extends Usuario{

    @Column(name = "nombre_usuario", length = 20, unique = true, nullable = false)
    private String nombreUsuario;

    @Column(name = "password", length = 255, nullable = false)
    private String password;

    //relacion: un administrador puede supervisar muchas asistencias
    @OneToMany(mappedBy= "administradorSupervisor")
    private List<Asistencia> asistenciaSupervisadas;

    public Administrador(){}
    
    public Administrador(String nombre, String apellido, String cedulaIdentidad, String correoInstitucional, String telefono, String nombreUsuario, String password) {
        super(nombre, apellido, cedulaIdentidad, correoInstitucional, telefono, Rol.ROLE_ADMIN);
        this.nombreUsuario = nombreUsuario;
        this.password = password;
    }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

    public String getContrasena() { return password; }
    public void setContrasena(String password) { this.password = password; }

    public List<Asistencia> getAsistenciaSupervisadas() { return asistenciaSupervisadas; }
    public void setAsistenciaSupervisadas(List<Asistencia> asistenciaSupervisadas) { this.asistenciaSupervisadas = asistenciaSupervisadas; }
}