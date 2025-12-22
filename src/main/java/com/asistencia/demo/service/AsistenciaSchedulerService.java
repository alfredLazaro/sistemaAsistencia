package com.asistencia.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Servicio para tareas programadas relacionadas con asistencias
 */
@Service
public class AsistenciaSchedulerService {

    @Autowired
    private AsistenciaService asistenciaService;

    /**
     * Se ejecuta todos los días a las 23:59 (11:59 PM)
     * Crea registros de AUSENTE para empleados que no marcaron asistencia
     */
    @Scheduled(cron = "0 59 23 * * *") // Segundos Minutos Horas Día Mes DíaSemana
    public void procesarAusenciasDelDia() {
        System.out.println("========================================");
        System.out.println("INICIO: Procesamiento de ausencias del día");
        System.out.println("Fecha/Hora: " + LocalDateTime.now());
        System.out.println("========================================");
        
        try {
            asistenciaService.crearAsistenciasAusentesDelDia(LocalDate.now());
            System.out.println("✓ Procesamiento de ausencias completado exitosamente");
        } catch (Exception e) {
            System.err.println("✗ Error al procesar ausencias: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("========================================");
    }

    /**
     * Se ejecuta todos los días a la 01:00 AM
     * Procesa ausencias del día anterior (por si faltó el proceso de la noche)
     * Este es un proceso de respaldo
     */
    @Scheduled(cron = "0 0 1 * * *")
    public void procesarAusenciasDiaAnterior() {
        System.out.println("========================================");
        System.out.println("INICIO: Procesamiento de ausencias del día anterior (respaldo)");
        System.out.println("Fecha/Hora: " + LocalDateTime.now());
        System.out.println("========================================");
        
        try {
            asistenciaService.procesarAsistenciasAusentesDelDiaAnterior();
            System.out.println("✓ Procesamiento de ausencias del día anterior completado");
        } catch (Exception e) {
            System.err.println("✗ Error al procesar ausencias del día anterior: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("========================================");
    }
}