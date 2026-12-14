package com.conciertos.conciertos_conectados_api.service;

import com.conciertos.conciertos_conectados_api.dto.UsuarioRequest;
import com.conciertos.conciertos_conectados_api.dto.UsuarioResponse;
import com.conciertos.conciertos_conectados_api.entity.Usuario;
import com.conciertos.conciertos_conectados_api.exception.ConflictoException;
import com.conciertos.conciertos_conectados_api.exception.RecursoNoEncontradoException;
import com.conciertos.conciertos_conectados_api.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarTodos() {
        return usuarioRepository.findAll().stream()
                .map(UsuarioService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPorId(Long idUsuario) {
        return toResponse(buscarEntidad(idUsuario));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest request) {
        String documento = request.documento().trim();
        String email = request.email().trim().toLowerCase();

        if (usuarioRepository.existsByDocumento(documento)) {
            throw new ConflictoException("Ya existe un usuario con el documento: " + documento);
        }
        if (usuarioRepository.existsByEmail(email)) {
            throw new ConflictoException("Ya existe un usuario con el email: " + email);
        }

        Usuario usuario = new Usuario();
        aplicarDatos(usuario, request, documento, email);
        if (request.password() != null && !request.password().isBlank()) {
            usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        usuario.setFechaRegistro(LocalDateTime.now());
        usuario.setActivo(request.activo() != null ? request.activo() : Boolean.TRUE);

        return toResponse(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponse actualizar(Long idUsuario, UsuarioRequest request) {
        Usuario usuario = buscarEntidad(idUsuario);
        String documento = request.documento().trim();
        String email = request.email().trim().toLowerCase();

        usuarioRepository.findByDocumento(documento)
                .filter(existente -> !existente.getIdUsuario().equals(idUsuario))
                .ifPresent(existente -> {
                    throw new ConflictoException("Ya existe otro usuario con el documento: " + documento);
                });

        usuarioRepository.findByEmail(email)
                .filter(existente -> !existente.getIdUsuario().equals(idUsuario))
                .ifPresent(existente -> {
                    throw new ConflictoException("Ya existe otro usuario con el email: " + email);
                });

        aplicarDatos(usuario, request, documento, email);
        if (request.password() != null && !request.password().isBlank()) {
            usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        if (request.activo() != null) {
            usuario.setActivo(request.activo());
        }

        return toResponse(usuarioRepository.save(usuario));
    }

    @Transactional
    public void eliminar(Long idUsuario) {
        Usuario usuario = buscarEntidad(idUsuario);
        usuarioRepository.delete(usuario);
    }

    private Usuario buscarEntidad(Long idUsuario) {
        return usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado con id: " + idUsuario));
    }

    private void aplicarDatos(Usuario usuario, UsuarioRequest request, String documento, String email) {
        usuario.setDocumento(documento);
        usuario.setNombreCompleto(request.nombreCompleto().trim());
        usuario.setEmail(email);
        usuario.setTelefono(request.telefono().trim());
        usuario.setDireccion(request.direccion().trim());
        usuario.setRol(request.rol());
    }

    public static UsuarioResponse toResponse(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getIdUsuario(),
                usuario.getDocumento(),
                usuario.getNombreCompleto(),
                usuario.getEmail(),
                usuario.getTelefono(),
                usuario.getDireccion(),
                usuario.getRol(),
                usuario.getFechaRegistro(),
                usuario.getActivo()
        );
    }
}
