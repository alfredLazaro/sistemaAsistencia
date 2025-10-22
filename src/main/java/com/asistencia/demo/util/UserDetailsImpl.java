package com.asistencia.demo.util;

import com.asistencia.demo.model.Administrador;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.Objects;

public class UserDetailsImpl implements UserDetails {
    private Integer idUsuario;
    private String username;
    private String email;
    private String nombre;
    private String apellido;
    @JsonIgnore
    private String password;
    private Collection<? extends GrantedAuthority> authorities;

    public UserDetailsImpl(Integer idUsuario, String username, String email, 
                          String nombre, String apellido, String password,
                          Collection<? extends GrantedAuthority> authorities) {
        this.idUsuario = idUsuario;
        this.username = username;
        this.email = email;
        this.nombre = nombre;
        this.apellido = apellido;
        this.password = password;
        this.authorities = authorities;
    }

    public static UserDetailsImpl build(Administrador administrador) {
        GrantedAuthority authority = new SimpleGrantedAuthority(administrador.getRol().name());

        return new UserDetailsImpl(
                administrador.getIdUsuario(),
                administrador.getNombreUsuario(),
                administrador.getCorreoInstitucional(),
                administrador.getNombre(),
                administrador.getApellido(),
                administrador.getPassword(),
                Collections.singletonList(authority));
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    public Integer getIdUsuario() { return idUsuario; }
    public String getEmail() { return email; }
    public String getNombre() { return nombre; }
    public String getApellido() { return apellido; }

    @Override
    public String getPassword() { return password; }
    @Override
    public String getUsername() { return username; }
    @Override
    public boolean isAccountNonExpired() { return true; }
    @Override
    public boolean isAccountNonLocked() { return true; }
    @Override
    public boolean isCredentialsNonExpired() { return true; }
    @Override
    public boolean isEnabled() { return true; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserDetailsImpl user = (UserDetailsImpl) o;
        return Objects.equals(idUsuario, user.idUsuario);
    }
}