package com.asistencia.demo.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ubicacion")
public class Ubicacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idUbicacion;
    
    @Column(name = "nombre", length = 100, nullable = false)
    private String nombre; // Ej: "Oficina Central", "Sucursal Norte"
    
    @Column(name = "direccion", length = 255)
    private String direccion;
    
    @Column(name = "latitud")
    private Double latitud;
    
    @Column(name = "longitud")
    private Double longitud;
    
    @Column(name = "radio_permitido_metros")
    private Integer radioPermitidoMetros = 100; // Radio permitido para marcar asistencia
    
    // Relación UNO a MUCHOS: Una ubicación tiene MUCHAS asistencias
    @OneToMany(mappedBy = "ubicacion")
    private List<Asistencia> asistencias;
    
    @OneToMany(mappedBy = "ubicacion")
    private List<Empleado> empleados = new ArrayList<>();
    // Relación con Imagen (una sola imagen por ubicación)
/*     @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "id_imagen", referencedColumnName = "idImagen")
    private Imagen imagen; */
    public Ubicacion() {
    }
    
    // Constructor con parámetros básicos
    public Ubicacion(String nombre, String direccion, Double latitud, Double longitud) {
        this.nombre = nombre;
        this.direccion = direccion;
        this.latitud = latitud;
        this.longitud = longitud;
    }
    // Constructor con todos los parámetros (excepto id y lista)
    public Ubicacion(String nombre, String direccion, Double latitud, Double longitud, Integer radioPermitidoMetros) {
        this.nombre = nombre;
        this.direccion = direccion;
        this.latitud = latitud;
        this.longitud = longitud;
        this.radioPermitidoMetros = radioPermitidoMetros;
    }
    // ========== GETTERS ==========
    
    public Integer getIdUbicacion() {
        return idUbicacion;
    }
    public String getNombre() {
        return nombre;
    }
    public String getDireccion() {
        return direccion;
    }
    public Double getLatitud() {
        return latitud;
    }
    public Double getLongitud() {
        return longitud;
    }
    public Integer getRadioPermitidoMetros() {
        return radioPermitidoMetros;
    }
    public List<Asistencia> getAsistencias() {
        return asistencias;
    }
    public List<Empleado> getEmpleado(){ return empleados;}
/*     public Imagen getImagen(){ return imagen;} */
    // ========== SETTERS ==========
    public void setIdUbicacion(Integer idUbicacion) {
        this.idUbicacion = idUbicacion;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }
    public void setLatitud(Double latitud) {
        this.latitud = latitud;
    }
    public void setLongitud(Double longitud) {
        this.longitud = longitud;
    }
    public void setRadioPermitidoMetros(Integer radioPermitidoMetros) {
        this.radioPermitidoMetros = radioPermitidoMetros;
    }
    public void setAsistencias(List<Asistencia> asistencias) {
        this.asistencias = asistencias;
    }
    public void setEmpleado(List<Empleado> empleados){ this.empleados=empleados;}
/*     public void setImagen(Imagen imagen){ this.imagen=imagen;} */
    // ========== MÉTODOS UTILES ==========
    
    // Método para agregar una asistencia a la lista
    public void agregarAsistencia(Asistencia asistencia) {
        this.asistencias.add(asistencia);
        asistencia.setUbicacion(this);
    }
    
    // Método para remover una asistencia de la lista
    public void removerAsistencia(Asistencia asistencia) {
        this.asistencias.remove(asistencia);
        asistencia.setUbicacion(null);
    }
    
    // Método toString para debugging
    @Override
    public String toString() {
        return "Ubicacion{" +
                "idUbicacion=" + idUbicacion +
                ", nombre='" + nombre + '\'' +
                ", direccion='" + direccion + '\'' +
                ", latitud=" + latitud +
                ", longitud=" + longitud +
                ", radioPermitidoMetros=" + radioPermitidoMetros +
                '}';
    }
}