package com.asistencia.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name= "administrador")
@PrimaryKeyJoinColumn(name="id_usuario")
public class Administrador extends Usuario{

    @Column(name = "nombre_usuario", length = 20, unique = true, nullable = false)
    private String nombreUsuario;

    @Column(name = "contrasena", length = 30, nullable = false)
    private String contrasena;

    public Administrador(){}
    
    public Administrador(String nombre, String apellido, String cedulaIdentidad, String correoInstitucional,String telefono,String nombreUsuario, String password){
        super(nombre, apellido, cedulaIdentidad, correoInstitucional,telefono);
        this.nombreUsuario=nombreUsuario;
        this.contrasena=contrasena;
    }
    public String getNombreUsuario(){return nombreUsuario;}

    public String getContrasena(){return contrasena;}

}