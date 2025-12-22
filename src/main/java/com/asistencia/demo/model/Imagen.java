package com.asistencia.demo.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "imagen")
public class Imagen {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idImagen;

    @Column(name = "nombre_archivo", nullable = false, unique = true)
    private String nombreArchivo; // UUID generado

    @Column(name = "nombre_original", nullable = false)
    private String nombreOriginal; // Nombre original del archivo subido

    @Column(name = "ruta_completa", nullable = false)
    private String rutaCompleta;

    @Column(name = "mime_type", nullable = false)
    private String mimeType; // image/png, image/jpeg, etc.

    @Column(name = "tamanio_bytes")
    private Long tamanioBytes;

    @Column(name = "fecha_subida")
    private LocalDateTime fechaSubida;

    // Relación muchos a uno: muchas imágenes pertenecen a un empleado
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @OneToOne(mappedBy = "imagen", cascade = CascadeType.ALL, orphanRemoval = true)
    private Descriptor descriptor;

/*     @OneToOne(mappedBy = "imagen")
    private Ubicacion ubicacion; */
    // ========== CONSTRUCTORES ==========
    
    public Imagen() {
    }

    public Imagen(String nombreArchivo, String nombreOriginal, String rutaCompleta, 
                  String mimeType, Long tamanioBytes, Empleado empleado) {
        this.nombreArchivo = nombreArchivo;
        this.nombreOriginal = nombreOriginal;
        this.rutaCompleta = rutaCompleta;
        this.mimeType = mimeType;
        this.tamanioBytes = tamanioBytes;
        this.empleado = empleado;
        this.fechaSubida = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (fechaSubida == null) {
            fechaSubida = LocalDateTime.now();
        }
    }
    // --- 3. GETTERS Y SETTERS ---
    public Integer getIdImagen() {return idImagen;}
    public void setIdImagen(Integer idImagen) {this.idImagen = idImagen;}
    public String getNombreArchivo() {return nombreArchivo;}
    public void setNombre_archivo(String nombreArchivo) {this.nombreArchivo = nombreArchivo;}
        public String getNombreOriginal() {
        return nombreOriginal;
    }
    public void setNombreOriginal(String nombreOriginal) {
        this.nombreOriginal = nombreOriginal;
    }
    public String getRutaCompleta() {return rutaCompleta;}
    public void setRutaCompleta(String rutaCompleta) {this.rutaCompleta = rutaCompleta;}
    public String getMimeType() {return mimeType;}
    public void setMimeType(String mimeType) {this.mimeType = mimeType;}
    public Long getTamanioBytes() {
        return tamanioBytes;
    }
    public void setTamanioBytes(Long tamanioBytes) {
        this.tamanioBytes = tamanioBytes;
    }
    public LocalDateTime getFechaSubida() {
        return fechaSubida;
    }
    public void setFechaSubida(LocalDateTime fechaSubida) {
        this.fechaSubida = fechaSubida;
    }
    public Empleado getEmpleado() {return empleado;}
    public void setEmpleado(Empleado empleado) {this.empleado = empleado;}
    // ========== MÉTODOS ÚTILES ==========
    
    public String getTamanioFormateado() {
        if (tamanioBytes == null) return "0 KB";
        
        double kb = tamanioBytes / 1024.0;
        if (kb < 1024) {
            return String.format("%.2f KB", kb);
        }
        double mb = kb / 1024.0;
        return String.format("%.2f MB", mb);
    }

    @Override
    public String toString() {
        return "Imagen{" +
                "idImagen=" + idImagen +
                ", nombreArchivo='" + nombreArchivo + '\'' +
                ", nombreOriginal='" + nombreOriginal + '\'' +
                ", mimeType='" + mimeType + '\'' +
                ", tamanioBytes=" + tamanioBytes +
                ", fechaSubida=" + fechaSubida +
                '}';
    }

    public boolean tieneDescriptor() {
        return descriptor != null;
    }
    
    // ========== GETTER Y SETTER ==========
    
    public Descriptor getDescriptor() {
        return descriptor;
    }
    
    public void setDescriptor(Descriptor descriptor) {
        this.descriptor = descriptor;
        if (descriptor != null) {
            descriptor.setImagen(this);
        }
    }
}