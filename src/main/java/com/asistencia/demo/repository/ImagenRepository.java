package com.asistencia.demo.repository;

import com.asistencia.demo.model.Imagen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ImagenRepository extends JpaRepository<Imagen, Integer> {

    // --- Métodos Personalizados Sugeridos ---

    /**
     * Encuentra una imagen por su nombre de archivo (el UUID).
     * Esto es útil para recuperar la imagen por la URL segura.
     * @param nombreArchivo El nombre único (UUID) del archivo.
     * @return La entidad Imagen o null si no se encuentra.
     */
    Imagen findByNombre_archivo(String nombreArchivo);

    /**
     * Encuentra todas las imágenes asociadas a un Empleado específico.
     * Útil para cargar todas las imágenes de un perfil.
     * @param empleadoId El ID del empleado.
     * @return Una lista de entidades Imagen.
     */
    List<Imagen> findByEmpleado_id(Integer empleadoId);

    /**
     * Elimina una imagen por su nombre de archivo.
     * Asegura la eliminación del registro en la DB.
     * @param nombreArchivo El nombre único del archivo.
     */
    void deleteByNombre_archivo(String nombreArchivo);
}
