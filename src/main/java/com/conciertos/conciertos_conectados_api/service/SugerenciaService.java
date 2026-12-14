package com.conciertos.conciertos_conectados_api.service;

import com.conciertos.conciertos_conectados_api.dto.SugerenciaEstadoRequest;
import com.conciertos.conciertos_conectados_api.dto.SugerenciaRequest;
import com.conciertos.conciertos_conectados_api.dto.SugerenciaResponse;
import com.conciertos.conciertos_conectados_api.entity.EstadoSugerencia;
import com.conciertos.conciertos_conectados_api.entity.Sugerencia;
import com.conciertos.conciertos_conectados_api.entity.Usuario;
import com.conciertos.conciertos_conectados_api.exception.RecursoNoEncontradoException;
import com.conciertos.conciertos_conectados_api.repository.SugerenciaRepository;
import com.conciertos.conciertos_conectados_api.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SugerenciaService {

    private final SugerenciaRepository sugerenciaRepository;
    private final UsuarioRepository usuarioRepository;

    public SugerenciaService(SugerenciaRepository sugerenciaRepository, UsuarioRepository usuarioRepository) {
        this.sugerenciaRepository = sugerenciaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public SugerenciaResponse crear(SugerenciaRequest request, Authentication authentication) {
        Sugerencia sugerencia = new Sugerencia();
        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getName())) {
            Usuario usuario = usuarioRepository.findByEmail(authentication.getName()).orElse(null);
            sugerencia.setUsuario(usuario);
        }
        sugerencia.setNombre(request.nombre().trim());
        sugerencia.setEmail(request.email().trim().toLowerCase());
        sugerencia.setMensaje(request.mensaje().trim());
        sugerencia.setFechaCreacion(LocalDateTime.now());
        sugerencia.setEstado(EstadoSugerencia.NUEVA);

        return toResponse(sugerenciaRepository.save(sugerencia));
    }

    @Transactional(readOnly = true)
    public List<SugerenciaResponse> listar(EstadoSugerencia estado) {
        List<Sugerencia> lista = estado != null
                ? sugerenciaRepository.findByEstadoOrderByFechaCreacionDesc(estado)
                : sugerenciaRepository.findAllByOrderByFechaCreacionDesc();
        return lista.stream().map(SugerenciaService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public SugerenciaResponse obtenerPorId(Long idSugerencia) {
        return toResponse(buscarEntidad(idSugerencia));
    }

    @Transactional
    public SugerenciaResponse actualizarEstado(Long idSugerencia, SugerenciaEstadoRequest request) {
        Sugerencia sugerencia = buscarEntidad(idSugerencia);
        sugerencia.setEstado(request.estado());
        return toResponse(sugerenciaRepository.save(sugerencia));
    }

    @Transactional
    public void eliminar(Long idSugerencia) {
        Sugerencia sugerencia = buscarEntidad(idSugerencia);
        sugerenciaRepository.delete(sugerencia);
    }

    private Sugerencia buscarEntidad(Long idSugerencia) {
        return sugerenciaRepository.findById(idSugerencia)
                .orElseThrow(() -> new RecursoNoEncontradoException("Sugerencia no encontrada con id: " + idSugerencia));
    }

    public static SugerenciaResponse toResponse(Sugerencia sugerencia) {
        return new SugerenciaResponse(
                sugerencia.getIdSugerencia(),
                sugerencia.getUsuario() != null ? sugerencia.getUsuario().getIdUsuario() : null,
                sugerencia.getNombre(),
                sugerencia.getEmail(),
                sugerencia.getMensaje(),
                sugerencia.getFechaCreacion(),
                sugerencia.getEstado()
        );
    }
}
