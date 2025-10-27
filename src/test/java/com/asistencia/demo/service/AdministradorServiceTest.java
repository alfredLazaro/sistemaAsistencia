package com.asistencia.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.asistencia.demo.dto.administrador.AdministradorCreateDTO;
import com.asistencia.demo.dto.administrador.AdministradorResponseDTO;
import com.asistencia.demo.model.Administrador;
import com.asistencia.demo.repository.AdministradorRepository;
import com.asistencia.demo.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
public class AdministradorServiceTest {
    @InjectMocks
    private AdministradorService administradorService;
    @Mock
    private AdministradorRepository administradorRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private UsuarioRepository usuarioRepository;

    @Test
    void testRegistrarAdministrador(){
        AdministradorCreateDTO dto = new AdministradorCreateDTO();
        dto.setNombre("Ana");
        dto.setApellido("Gómez");
        dto.setCedulaIdentidad("12345678");
        dto.setCorreoInstitucional("ana.gomez@empresa.com");
        dto.setTelefono("78945612");
        dto.setNombreUsuario("anaAdmin");
        dto.setPassword("securePass");

        Administrador adminMock = new Administrador();
        adminMock.setIdUsuario(1);
        adminMock.setNombre("Ana");
        adminMock.setApellido("Gómez");
        adminMock.setNombreUsuario("anaAdmin");
        adminMock.setCedulaIdentidad("12345678");
        adminMock.setCorreoInstitucional("ana.gomez@empresa.com");
        adminMock.setCreationDate(LocalDateTime.now());

        when(usuarioRepository.existsByCedulaIdentidad("12345678")).thenReturn(false);
        when(usuarioRepository.existsByCorreoInstitucional("ana.gomez@empresa.com")).thenReturn(false);
        when(administradorRepository.findByNombreUsuario("anaAdmin")).thenReturn(Optional.empty());
        
        when(passwordEncoder.encode("securePass")).thenReturn("encodedPass");
        when(administradorRepository.save(any(Administrador.class))).thenReturn(adminMock);

        AdministradorResponseDTO  result = administradorService.registrarAdministrador(dto);

        assertNotNull(result);
        assertEquals("Ana", result.getNombre());
        assertEquals("anaAdmin", result.getNombreUsuario());
    }
}
