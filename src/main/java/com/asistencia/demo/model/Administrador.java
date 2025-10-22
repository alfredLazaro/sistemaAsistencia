package com.asistencia.demo.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name= "administrador")
@PrimaryKeyJoinColumn(name="id_usuario")
public class Administrador extends Usuario{

    @Column(name = "nombre_usuario", length = 20, unique = true, nullable = false)
    private String nombreUsuario;

    @Column(name = "contrasena", length = 255, nullable = false)
    private String contrasena;

    //relacion: un administrador puede supervisar muchas asistencias
    @OneToMany(mappedBy= "administradorSupervisor")
    private List<Asistencia> asistenciaSupervisadas;

    public Administrador(){}
    
    public Administrador(String nombre, String apellido, String cedulaIdentidad, String correoInstitucional, String telefono, String nombreUsuario, String contrasena) {
        super(nombre, apellido, cedulaIdentidad, correoInstitucional, telefono, Rol.ROLE_ADMIN);
        this.nombreUsuario = nombreUsuario;
        this.contrasena = contrasena;
    }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }

    public List<Asistencia> getAsistenciaSupervisadas() { return asistenciaSupervisadas; }
    public void setAsistenciaSupervisadas(List<Asistencia> asistenciaSupervisadas) { this.asistenciaSupervisadas = asistenciaSupervisadas; }
}