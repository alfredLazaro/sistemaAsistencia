package com.asistencia.demo.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.asistencia.demo.model.Administrador;
import com.asistencia.demo.model.Rol;
import com.asistencia.demo.repository.AdministradorRepository;
@Component
@Profile("dev")
public class AdminSeeder implements CommandLineRunner{
    private final AdministradorRepository administradorRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminSeeder(AdministradorRepository administradorRepository,PasswordEncoder passwordEncoder){
        this.administradorRepository = administradorRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    @Override
    public void run(String... args){
        if (administradorRepository.count() == 0) {
            Administrador admin1 = new Administrador();
            admin1.setNombre("Ana");
            admin1.setApellido("Gómez Bolado");
            admin1.setCedulaIdentidad("2141353464");
            admin1.setCorreoInstitucional("ana.gomez@institucion.edu");
            admin1.setTelefono("123456789");
            admin1.setNombreUsuario("aAdmin");
            admin1.setPassword(passwordEncoder.encode("admin123"));
            admin1.setRol(Rol.ROLE_ADMIN);
            
            Administrador admin2 = new Administrador();
            admin2.setNombre("Luis");
            admin2.setApellido("Pérez Rodrigez");
            admin2.setCedulaIdentidad("21521454");
            admin2.setCorreoInstitucional("luis.perez@institucion.edu");
            admin2.setTelefono("987654321");
            admin2.setNombreUsuario("lAdmin");
            admin2.setPassword(passwordEncoder.encode("admin456"));
            admin2.setRol(Rol.ROLE_ADMIN);

            administradorRepository.save(admin1);
            administradorRepository.save(admin2);
        }
    
    }
}
