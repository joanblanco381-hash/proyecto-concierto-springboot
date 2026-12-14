package com.conciertos.conciertos_conectados_api.service;

import com.conciertos.conciertos_conectados_api.dto.RecintoRequest;
import com.conciertos.conciertos_conectados_api.dto.RecintoResponse;
import com.conciertos.conciertos_conectados_api.entity.Recinto;
import com.conciertos.conciertos_conectados_api.exception.ConflictoException;
import com.conciertos.conciertos_conectados_api.exception.RecursoNoEncontradoException;
import com.conciertos.conciertos_conectados_api.repository.EventoRepository;
import com.conciertos.conciertos_conectados_api.repository.RecintoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecintoService {

    private final RecintoRepository recintoRepository;
    private final EventoRepository eventoRepository;

    public RecintoService(RecintoRepository recintoRepository, EventoRepository eventoRepository) {
        this.recintoRepository = recintoRepository;
        this.eventoRepository = eventoRepository;
    }

    @Transactional(readOnly = true)
    public List<RecintoResponse> listar(String ciudad) {
        List<Recinto> recintos = (ciudad != null && !ciudad.isBlank())
                ? recintoRepository.findByCiudadIgnoreCase(ciudad.trim())
                : recintoRepository.findAll();
        return recintos.stream().map(RecintoService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public RecintoResponse obtenerPorId(Long idRecinto) {
        return toResponse(buscarEntidad(idRecinto));
    }

    @Transactional
    public RecintoResponse crear(RecintoRequest request) {
        Recinto recinto = new Recinto();
        aplicarDatos(recinto, request);
        return toResponse(recintoRepository.save(recinto));
    }

    @Transactional
    public RecintoResponse actualizar(Long idRecinto, RecintoRequest request) {
        Recinto recinto = buscarEntidad(idRecinto);
        aplicarDatos(recinto, request);
        return toResponse(recintoRepository.save(recinto));
    }

    @Transactional
    public void eliminar(Long idRecinto) {
        Recinto recinto = buscarEntidad(idRecinto);
        if (eventoRepository.existsByRecintoIdRecinto(idRecinto)) {
            throw new ConflictoException("No se puede eliminar el recinto porque tiene eventos asociados");
        }
        recintoRepository.delete(recinto);
    }

    public Recinto buscarEntidad(Long idRecinto) {
        return recintoRepository.findById(idRecinto)
                .orElseThrow(() -> new RecursoNoEncontradoException("Recinto no encontrado con id: " + idRecinto));
    }

    private void aplicarDatos(Recinto recinto, RecintoRequest request) {
        recinto.setNombre(request.nombre().trim());
        recinto.setCiudad(request.ciudad().trim());
        recinto.setDepartamento(request.departamento().trim());
        recinto.setDireccion(request.direccion().trim());
        recinto.setCapacidadTotal(request.capacidadTotal());
    }

    public static RecintoResponse toResponse(Recinto recinto) {
        return new RecintoResponse(
                recinto.getIdRecinto(),
                recinto.getNombre(),
                recinto.getCiudad(),
                recinto.getDepartamento(),
                recinto.getDireccion(),
                recinto.getCapacidadTotal()
        );
    }
}
