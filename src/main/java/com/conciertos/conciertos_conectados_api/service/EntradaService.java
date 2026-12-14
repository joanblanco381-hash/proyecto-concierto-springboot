package com.conciertos.conciertos_conectados_api.service;

import com.conciertos.conciertos_conectados_api.dto.EntradaResponse;
import com.conciertos.conciertos_conectados_api.entity.Entrada;
import com.conciertos.conciertos_conectados_api.entity.EstadoEntrada;
import com.conciertos.conciertos_conectados_api.entity.Orden;
import com.conciertos.conciertos_conectados_api.exception.ConflictoException;
import com.conciertos.conciertos_conectados_api.exception.RecursoNoEncontradoException;
import com.conciertos.conciertos_conectados_api.repository.EntradaRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EntradaService {

    private final EntradaRepository entradaRepository;
    private final OrdenService ordenService;

    public EntradaService(EntradaRepository entradaRepository, OrdenService ordenService) {
        this.entradaRepository = entradaRepository;
        this.ordenService = ordenService;
    }

    @Transactional(readOnly = true)
    public List<EntradaResponse> listarPorOrden(String codigoOrden, Authentication authentication) {
        Orden orden = ordenService.buscarPorCodigo(codigoOrden);
        OrdenService.validarAccesoOrden(orden, authentication);
        return entradaRepository.findByDetalleOrdenOrdenIdOrden(orden.getIdOrden()).stream()
                .map(EntradaService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EntradaResponse obtenerPorCodigoQr(String codigoQr, Authentication authentication) {
        Entrada entrada = buscarPorQr(codigoQr);
        OrdenService.validarAccesoOrden(entrada.getDetalleOrden().getOrden(), authentication);
        return toResponse(entrada);
    }

    @Transactional
    public EntradaResponse usarEntrada(String codigoQr) {
        Entrada entrada = buscarPorQr(codigoQr);
        if (entrada.getEstado() != EstadoEntrada.VALIDA) {
            throw new ConflictoException(
                    "La entrada " + entrada.getCodigoQr() + " no es válida para ingreso; estado actual: " + entrada.getEstado());
        }
        entrada.setEstado(EstadoEntrada.USADA);
        entrada.setFechaUso(LocalDateTime.now());
        return toResponse(entradaRepository.save(entrada));
    }

    @Transactional
    public EntradaResponse anularEntrada(String codigoQr) {
        Entrada entrada = buscarPorQr(codigoQr);
        if (entrada.getEstado() != EstadoEntrada.VALIDA) {
            throw new ConflictoException(
                    "Solo se pueden anular entradas en estado VALIDA; estado actual: " + entrada.getEstado());
        }
        entrada.setEstado(EstadoEntrada.ANULADA);
        return toResponse(entradaRepository.save(entrada));
    }

    private Entrada buscarPorQr(String codigoQr) {
        return entradaRepository.findByCodigoQr(codigoQr.trim())
                .orElseThrow(() -> new RecursoNoEncontradoException("Entrada no encontrada con QR: " + codigoQr));
    }

    public static EntradaResponse toResponse(Entrada entrada) {
        return new EntradaResponse(
                entrada.getIdEntrada(),
                entrada.getDetalleOrden().getIdDetalle(),
                entrada.getDetalleOrden().getOrden().getCodigoOrden(),
                entrada.getDetalleOrden().getLocalidad().getNombre(),
                entrada.getDetalleOrden().getLocalidad().getEvento().getTitulo(),
                entrada.getCodigoQr(),
                entrada.getEstado(),
                entrada.getFechaUso()
        );
    }
}
