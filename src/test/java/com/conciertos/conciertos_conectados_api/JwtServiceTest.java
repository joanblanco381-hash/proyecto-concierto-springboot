package com.conciertos.conciertos_conectados_api;

import com.conciertos.conciertos_conectados_api.security.JwtService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    @Test
    void generaYValidaTokenJwtCorrectamente() {
        JwtService jwtService = new JwtService(
                "Y29uY2llcnRvcy1jb25lY3RhZG9zLWFwaS1qd3Qtc2VjcmV0LWtleS0yMDI2LXNlZ3VyYQ==",
                3600000L
        );

        UserDetails user = new User(
                "admin@conciertosconectados.co",
                "hash",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );

        String token = jwtService.generarToken(user, 1L, "ADMIN");
        assertEquals("admin@conciertosconectados.co", jwtService.extraerUsername(token));
        assertTrue(jwtService.esTokenValido(token, user));

        UserDetails otroUsuario = new User(
                "otro@ejemplo.co",
                "hash",
                List.of(new SimpleGrantedAuthority("ROLE_CLIENTE"))
        );
        assertFalse(jwtService.esTokenValido(token, otroUsuario));
    }
}
