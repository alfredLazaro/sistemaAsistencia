package com.asistencia.demo.service;

import com.asistencia.demo.model.Administrador;
import com.asistencia.demo.repository.AdministradorRepository;
import com.asistencia.demo.util.UserDetailsImpl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final AdministradorRepository administradorRepository;

    // Inyección por constructor - más limpio y evita circular references
    @Autowired
    public UserDetailsServiceImpl(AdministradorRepository administradorRepository) {
        this.administradorRepository = administradorRepository;
    }
    @Override
    public UserDetails loadUserByUsername(String nombreUsuario) throws UsernameNotFoundException {
        Administrador administrador = administradorRepository.findByNombreUsuario(nombreUsuario)
                .orElseThrow(() -> new UsernameNotFoundException("Administrador no encontrado: " + nombreUsuario));

        return UserDetailsImpl.build(administrador);
    }
}