package com.asistencia.demo.service;

import com.asistencia.demo.model.Administrador;
import com.asistencia.demo.repository.AdministradorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Map;
import java.util.HashMap;
@Service
public class AuthService {
    
    @Autowired
    private AdministradorRepository administradorRepository;
    
    public boolean validarAdministrador(Integer adminId) {
        if (adminId == null) {
            return false;
        }
        
        Optional<Administrador> adminOpt = administradorRepository.findById(adminId);
        if (adminOpt.isEmpty()) {
            return false;
        }
        return true;
    }
    
    public Optional<Administrador> autenticar(String nombreUsuario, String contrasena) {
        Optional<Administrador> adminOpt = administradorRepository.findByNombreUsuario(nombreUsuario);
        
        if (adminOpt.isPresent()) {
            Administrador admin = adminOpt.get();
            // 🚨 EN PRODUCCIÓN: Usar BCrypt para comparar contraseñas hasheadas
            if (admin.getContrasena().equals(contrasena)) {
                return Optional.of(admin);
            }
        }
        
        return Optional.empty();
    }


}