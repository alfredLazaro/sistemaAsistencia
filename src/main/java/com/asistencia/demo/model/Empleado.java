package com.asistencia.demo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="empleado")
@PrimaryKeyJoinColumn(name = "id_usuario")
public class Empleado extends Usuario{

    @Id 
    @GeneratedVAlue(strategy = GeneartionType.IDENTITY)
    private Integer idEmpleado;

    @Column( name ="cargo")
    private String cargo;

    @Column( name ="activo")
    private boolean activo = true;

    public Empleado(){}

    public Empleado(String nombre, String apellido, String cedulaIdentidad, String correoInstitucional, String telefono,String cargo){
        super(nombre,apellido,cedulaIdentidad,correoInstitucional,telefono);
        this.cargo=cargo;
        
    }
    public String getCargo(){ return cargo;}
    public void setCargo(String cargo){ this.cargo = cargo;}
}