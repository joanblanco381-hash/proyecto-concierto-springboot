package com.conciertos.conciertos_conectados_api.service;

import com.conciertos.conciertos_conectados_api.dto.AuthResponse;
import com.conciertos.conciertos_conectados_api.dto.LoginRequest;
import com.conciertos.conciertos_conectados_api.dto.RegistroRequest;
import com.conciertos.conciertos_conectados_api.dto.UsuarioResponse;
import com.conciertos.conciertos_conectados_api.entity.RolUsuario;
import com.conciertos.conciertos_conectados_api.entity.Usuario;
import com.conciertos.conciertos_conectados_api.exception.ConflictoException;
import com.conciertos.conciertos_conectados_api.exception.RecursoNoEncontradoException;
import com.conciertos.conciertos_conectados_api.repository.UsuarioRepository;
import com.conciertos.conciertos_conectados_api.security.JwtService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password())
        );

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado con email: " + email));

        UserDetails userDetails = construirUserDetails(usuario);
        String token = jwtService.generarToken(userDetails, usuario.getIdUsuario(), usuario.getRol().name());
        return new AuthResponse(token, "Bearer", jwtService.getExpirationMs(), UsuarioService.toResponse(usuario));
    }

    @Transactional
    public AuthResponse registro(RegistroRequest request) {
        String documento = request.documento().trim();
        String email = request.email().trim().toLowerCase();

        if (usuarioRepository.existsByDocumento(documento)) {
            throw new ConflictoException("Ya existe un usuario registrado con el documento: " + documento);
        }
        if (usuarioRepository.existsByEmail(email)) {
            throw new ConflictoException("Ya existe un usuario registrado con el email: " + email);
        }

        Usuario usuario = new Usuario();
        usuario.setDocumento(documento);
        usuario.setNombreCompleto(request.nombreCompleto().trim());
        usuario.setEmail(email);
        usuario.setTelefono(request.telefono().trim());
        usuario.setDireccion(request.direccion().trim());
        usuario.setRol(RolUsuario.CLIENTE);
        usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        usuario.setFechaRegistro(LocalDateTime.now());
        usuario.setActivo(Boolean.TRUE);

        Usuario guardado = usuarioRepository.save(usuario);
        UserDetails userDetails = construirUserDetails(guardado);
        String token = jwtService.generarToken(userDetails, guardado.getIdUsuario(), guardado.getRol().name());

        return new AuthResponse(token, "Bearer", jwtService.getExpirationMs(), UsuarioService.toResponse(guardado));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPerfilActual(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado con email: " + email));
        return UsuarioService.toResponse(usuario);
    }

    private UserDetails construirUserDetails(Usuario usuario) {
        return new User(
                usuario.getEmail(),
                usuario.getPasswordHash() != null ? usuario.getPasswordHash() : "",
                List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name()))
        );
    }
}
