package com.conciertos.conciertos_conectados_api.service;

import com.conciertos.conciertos_conectados_api.dto.PagoRequest;
import com.conciertos.conciertos_conectados_api.dto.PagoResponse;
import com.conciertos.conciertos_conectados_api.entity.DetalleOrden;
import com.conciertos.conciertos_conectados_api.entity.Entrada;
import com.conciertos.conciertos_conectados_api.entity.EstadoEntrada;
import com.conciertos.conciertos_conectados_api.entity.EstadoOrden;
import com.conciertos.conciertos_conectados_api.entity.EstadoPago;
import com.conciertos.conciertos_conectados_api.entity.Orden;
import com.conciertos.conciertos_conectados_api.entity.Pago;
import com.conciertos.conciertos_conectados_api.exception.ConflictoException;
import com.conciertos.conciertos_conectados_api.exception.RecursoNoEncontradoException;
import com.conciertos.conciertos_conectados_api.exception.ReglaNegocioException;
import com.conciertos.conciertos_conectados_api.repository.EntradaRepository;
import com.conciertos.conciertos_conectados_api.repository.OrdenRepository;
import com.conciertos.conciertos_conectados_api.repository.PagoRepository;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PagoService {

    private final PagoRepository pagoRepository;
    private final OrdenRepository ordenRepository;
    private final EntradaRepository entradaRepository;
    private final OrdenService ordenService;

    public PagoService(
            PagoRepository pagoRepository,
            OrdenRepository ordenRepository,
            EntradaRepository entradaRepository,
            OrdenService ordenService
    ) {
        this.pagoRepository = pagoRepository;
        this.ordenRepository = ordenRepository;
        this.entradaRepository = entradaRepository;
        this.ordenService = ordenService;
    }

    @Transactional
    public PagoResponse registrarPago(PagoRequest request, Authentication authentication) {
        Orden orden = ordenService.buscarPorCodigo(request.codigoOrden());
        OrdenService.validarAccesoOrden(orden, authentication);

        if (orden.getEstado() != EstadoOrden.PENDIENTE) {
            throw new ConflictoException(
                    "La orden " + orden.getCodigoOrden() + " no puede pagarse porque su estado es " + orden.getEstado());
        }

        if (pagoRepository.existsByOrdenIdOrdenAndEstado(orden.getIdOrden(), EstadoPago.APROBADO)) {
            throw new ConflictoException("La orden " + orden.getCodigoOrden() + " ya tiene un pago aprobado");
        }

        if (request.monto().setScale(2, RoundingMode.HALF_UP).compareTo(orden.getTotal()) != 0) {
            throw new ReglaNegocioException(
                    "El monto del pago (" + request.monto() + ") debe coincidir con el total de la orden (" + orden.getTotal() + ")");
        }

        Pago pago = new Pago();
        pago.setOrden(orden);
        pago.setMetodoPago(request.metodoPago());
        String referencia = (request.referenciaExterna() != null && !request.referenciaExterna().isBlank())
                ? request.referenciaExterna().trim()
                : generarReferencia();
        pago.setReferenciaExterna(referencia);
        pago.setMonto(request.monto().setScale(2, RoundingMode.HALF_UP));
        pago.setEstado(EstadoPago.APROBADO);
        pago.setFechaPago(LocalDateTime.now());

        Pago guardado = pagoRepository.save(pago);

        orden.setEstado(EstadoOrden.PAGADA);
        ordenRepository.save(orden);

        generarEntradasParaOrden(orden);

        return toResponse(guardado);
    }

    @Transactional(readOnly = true)
    public List<PagoResponse> listarPorOrden(String codigoOrden, Authentication authentication) {
        Orden orden = ordenService.buscarPorCodigo(codigoOrden);
        OrdenService.validarAccesoOrden(orden, authentication);
        return pagoRepository.findByOrdenIdOrdenOrderByFechaPagoDesc(orden.getIdOrden()).stream()
                .map(PagoService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PagoResponse obtenerPorId(Long idPago, Authentication authentication) {
        Pago pago = pagoRepository.findById(idPago)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pago no encontrado con id: " + idPago));
        OrdenService.validarAccesoOrden(pago.getOrden(), authentication);
        return toResponse(pago);
    }

    private void generarEntradasParaOrden(Orden orden) {
        List<Entrada> entradas = new ArrayList<>();
        for (DetalleOrden detalle : orden.getDetalles()) {
            for (int i = 0; i < detalle.getCantidad(); i++) {
                Entrada entrada = new Entrada();
                entrada.setDetalleOrden(detalle);
                entrada.setCodigoQr(generarCodigoQr());
                entrada.setEstado(EstadoEntrada.VALIDA);
                entradas.add(entrada);
            }
        }
        entradaRepository.saveAll(entradas);
    }

    private String generarCodigoQr() {
        return "QR-" + UUID.randomUUID().toString().replace("-", "").toUpperCase();
    }

    private String generarReferencia() {
        return "REF-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }

    public static PagoResponse toResponse(Pago pago) {
        return new PagoResponse(
                pago.getIdPago(),
                pago.getOrden().getIdOrden(),
                pago.getOrden().getCodigoOrden(),
                pago.getMetodoPago(),
                pago.getReferenciaExterna(),
                pago.getMonto(),
                pago.getEstado(),
                pago.getFechaPago()
        );
    }
}
