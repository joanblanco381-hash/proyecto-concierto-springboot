package com.conciertos.conciertos_conectados_api.service;

import com.conciertos.conciertos_conectados_api.dto.LocalidadRequest;
import com.conciertos.conciertos_conectados_api.dto.LocalidadResponse;
import com.conciertos.conciertos_conectados_api.entity.Evento;
import com.conciertos.conciertos_conectados_api.entity.Localidad;
import com.conciertos.conciertos_conectados_api.exception.RecursoNoEncontradoException;
import com.conciertos.conciertos_conectados_api.exception.ReglaNegocioException;
import com.conciertos.conciertos_conectados_api.repository.EventoRepository;
import com.conciertos.conciertos_conectados_api.repository.LocalidadRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LocalidadService {

    private final LocalidadRepository localidadRepository;
    private final EventoRepository eventoRepository;

    public LocalidadService(LocalidadRepository localidadRepository, EventoRepository eventoRepository) {
        this.localidadRepository = localidadRepository;
        this.eventoRepository = eventoRepository;
    }

    @Transactional(readOnly = true)
    public List<LocalidadResponse> listarPorEvento(Long idEvento) {
        if (!eventoRepository.existsById(idEvento)) {
            throw new RecursoNoEncontradoException("Evento no encontrado con id: " + idEvento);
        }
        return localidadRepository.findByEventoIdEvento(idEvento).stream()
                .map(LocalidadService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LocalidadResponse obtenerPorId(Long idLocalidad) {
        return toResponse(buscarEntidad(idLocalidad));
    }

    @Transactional
    public LocalidadResponse crear(LocalidadRequest request) {
        Evento evento = eventoRepository.findById(request.idEvento())
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento no encontrado con id: " + request.idEvento()));

        Integer disponibles = request.entradasDisponibles() != null
                ? request.entradasDisponibles()
                : request.capacidadTotal();
        validarCupoYPrecio(request.precio(), request.capacidadTotal(), disponibles);

        Localidad localidad = new Localidad();
        localidad.setEvento(evento);
        localidad.setNombre(request.nombre().trim());
        localidad.setPrecio(request.precio().setScale(2, RoundingMode.HALF_UP));
        localidad.setCapacidadTotal(request.capacidadTotal());
        localidad.setEntradasDisponibles(disponibles);

        return toResponse(localidadRepository.save(localidad));
    }

    @Transactional
    public LocalidadResponse actualizar(Long idLocalidad, LocalidadRequest request) {
        Localidad localidad = buscarEntidad(idLocalidad);
        Evento evento = eventoRepository.findById(request.idEvento())
                .orElseThrow(() -> new RecursoNoEncontradoException("Evento no encontrado con id: " + request.idEvento()));

        Integer disponibles = request.entradasDisponibles() != null
                ? request.entradasDisponibles()
                : localidad.getEntradasDisponibles();
        validarCupoYPrecio(request.precio(), request.capacidadTotal(), disponibles);

        localidad.setEvento(evento);
        localidad.setNombre(request.nombre().trim());
        localidad.setPrecio(request.precio().setScale(2, RoundingMode.HALF_UP));
        localidad.setCapacidadTotal(request.capacidadTotal());
        localidad.setEntradasDisponibles(disponibles);

        return toResponse(localidadRepository.save(localidad));
    }

    @Transactional
    public void eliminar(Long idLocalidad) {
        Localidad localidad = buscarEntidad(idLocalidad);
        localidadRepository.delete(localidad);
    }

    private Localidad buscarEntidad(Long idLocalidad) {
        return localidadRepository.findById(idLocalidad)
                .orElseThrow(() -> new RecursoNoEncontradoException("Localidad no encontrada con id: " + idLocalidad));
    }

    private void validarCupoYPrecio(BigDecimal precio, Integer capacidadTotal, Integer disponibles) {
        if (precio.compareTo(BigDecimal.ZERO) < 0) {
            throw new ReglaNegocioException("El precio de la localidad no puede ser negativo");
        }
        if (disponibles < 0 || disponibles > capacidadTotal) {
            throw new ReglaNegocioException(
                    "Las entradas disponibles deben estar entre 0 y la capacidad total (" + capacidadTotal + ")");
        }
    }

    public static LocalidadResponse toResponse(Localidad localidad) {
        return new LocalidadResponse(
                localidad.getIdLocalidad(),
                localidad.getEvento().getIdEvento(),
                localidad.getNombre(),
                localidad.getPrecio(),
                localidad.getCapacidadTotal(),
                localidad.getEntradasDisponibles()
        );
    }
}
