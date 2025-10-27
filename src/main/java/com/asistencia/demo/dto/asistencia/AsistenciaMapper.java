package com.asistencia.demo.dto.asistencia;

import com.asistencia.demo.model.Asistencia;
import com.asistencia.demo.model.Empleado;
import com.asistencia.demo.model.Administrador;
import com.asistencia.demo.model.Ubicacion;

public class AsistenciaMapper {

    public static AsistenciaResponseDTO toResponseDTO(Asistencia asistencia) {
        if (asistencia == null) {
            return null;
        }

        AsistenciaResponseDTO dto = new AsistenciaResponseDTO();
        dto.setIdAsistencia(asistencia.getIdAsistencia());
        dto.setFechaAsistencia(asistencia.getFechaAsistencia());
        dto.setHoraEntradaMarcada(asistencia.getHoraEntradaMarcada());
        dto.setHoraSalidaMarcada(asistencia.getHoraSalidaMarcada());
        dto.setTipoMarcado(asistencia.getTipoMarcado());
        dto.setEstado(asistencia.getEstado());
        dto.setObservaciones(asistencia.getObservaciones());
        dto.setCreationDate(asistencia.getCreationDate());

        //es interesante que devuelva esta informacion pero no es crucial por ahora
        /* 
        // Mapear empleado
        if (asistencia.getEmpleado() != null) {
            dto.setEmpleado(mapEmpleadoToDTO(asistencia.getEmpleado()));
        }

        // Mapear administrador supervisor
        if (asistencia.getAdministradorSupervisor() != null) {
            dto.setAdministradorSupervisor(mapAdministradorToDTO(asistencia.getAdministradorSupervisor()));
        }

        // Mapear ubicación
        if (asistencia.getUbicacion() != null) {
            dto.setUbicacion(mapUbicacionToDTO(asistencia.getUbicacion()));
        } */

        return dto;
    }

    public static AsistenciaResumenDTO toResumenDTO(Asistencia asistencia) {
        if (asistencia == null) {
            return null;
        }

        String nombreEmpleado = asistencia.getEmpleado() != null ? 
            asistencia.getEmpleado().getNombre() + " " + asistencia.getEmpleado().getApellido() : "N/A";
        
        String ubicacionNombre = asistencia.getUbicacion() != null ? 
            asistencia.getUbicacion().getNombre() : "N/A";

        return new AsistenciaResumenDTO(
            asistencia.getIdAsistencia(),
            asistencia.getFechaAsistencia(),
            asistencia.getHoraEntradaMarcada(),
            asistencia.getHoraSalidaMarcada(),
            asistencia.getTipoMarcado(),
            asistencia.getEstado(),
            nombreEmpleado,
            ubicacionNombre
        );
    }
/* 
    private static EmpleadoInfoDTO mapEmpleadoToDTO(Empleado empleado) {
        return new EmpleadoInfoDTO(
            empleado.getIdUsuario(),
            empleado.getNombre(),
            empleado.getApellido(),
            empleado.getEmail(),
            empleado.getNumeroDocumento(),
            empleado.getCargo()
        );
    }

    private static AdministradorInfoDTO mapAdministradorToDTO(Administrador administrador) {
        return new AdministradorInfoDTO(
            administrador.getIdUsuario(),
            administrador.getNombre(),
            administrador.getApellido(),
            administrador.getEmail(),
            administrador.getRol()
        );
    }

    private static UbicacionInfoDTO mapUbicacionToDTO(Ubicacion ubicacion) {
        return new UbicacionInfoDTO(
            ubicacion.getIdUbicacion(),
            ubicacion.getNombre(),
            ubicacion.getDireccion(),
            ubicacion.getCiudad(),
            ubicacion.getCodigoPostal()
        );
    } */
} 