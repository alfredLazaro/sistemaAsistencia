package com.asistencia.demo.dto.asistencia;

import com.asistencia.demo.model.Asistencia;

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
} 