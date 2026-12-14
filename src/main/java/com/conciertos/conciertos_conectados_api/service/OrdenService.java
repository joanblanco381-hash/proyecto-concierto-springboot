package com.conciertos.conciertos_conectados_api.service;

import com.conciertos.conciertos_conectados_api.dto.DetalleOrdenRequest;
import com.conciertos.conciertos_conectados_api.dto.DetalleOrdenResponse;
import com.conciertos.conciertos_conectados_api.dto.OrdenRequest;
import com.conciertos.conciertos_conectados_api.dto.OrdenResponse;
import com.conciertos.conciertos_conectados_api.entity.DetalleOrden;
import com.conciertos.conciertos_conectados_api.entity.EstadoEvento;
import com.conciertos.conciertos_conectados_api.entity.EstadoOrden;
import com.conciertos.conciertos_conectados_api.entity.Localidad;
import com.conciertos.conciertos_conectados_api.entity.Orden;
import com.conciertos.conciertos_conectados_api.entity.RolUsuario;
import com.conciertos.conciertos_conectados_api.entity.Usuario;
import com.conciertos.conciertos_conectados_api.exception.RecursoNoEncontradoException;
import com.conciertos.conciertos_conectados_api.exception.ReglaNegocioException;
import com.conciertos.conciertos_conectados_api.repository.LocalidadRepository;
import com.conciertos.conciertos_conectados_api.repository.OrdenRepository;
import com.conciertos.conciertos_conectados_api.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrdenService {

    private final OrdenRepository ordenRepository;
    private final UsuarioRepository usuarioRepository;
    private final LocalidadRepository localidadRepository;

    public OrdenService(
            OrdenRepository ordenRepository,
            UsuarioRepository usuarioRepository,
            LocalidadRepository localidadRepository
    ) {
        this.ordenRepository = ordenRepository;
        this.usuarioRepository = usuarioRepository;
        this.localidadRepository = localidadRepository;
    }

    @Transactional
    public OrdenResponse crearOrden(OrdenRequest request) {
        Usuario usuario = resolverUsuario(request);

        Orden orden = new Orden();
        orden.setCodigoOrden(generarCodigoOrden());
        orden.setUsuario(usuario);
        orden.setFechaOrden(LocalDateTime.now());
        orden.setEstado(EstadoOrden.PENDIENTE);

        BigDecimal subtotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        for (DetalleOrdenRequest item : request.items()) {
            Localidad localidad = localidadRepository.findById(item.idLocalidad())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "Localidad no encontrada con id: " + item.idLocalidad()));

            if (localidad.getEvento().getEstado() != EstadoEvento.EN_VENTA) {
                throw new ReglaNegocioException(
                        "El evento de la localidad " + localidad.getNombre() + " no está disponible para la venta");
            }

            if (localidad.getEntradasDisponibles() < item.cantidad()) {
                throw new ReglaNegocioException(
                        "Cupo insuficiente en la localidad: " + localidad.getNombre());
            }

            localidad.setEntradasDisponibles(localidad.getEntradasDisponibles() - item.cantidad());

            BigDecimal precioUnitario = localidad.getPrecio().setScale(2, RoundingMode.HALF_UP);
            BigDecimal subtotalLinea = precioUnitario
                    .multiply(BigDecimal.valueOf(item.cantidad()))
                    .setScale(2, RoundingMode.HALF_UP);

            DetalleOrden detalle = new DetalleOrden();
            detalle.setLocalidad(localidad);
            detalle.setCantidad(item.cantidad());
            detalle.setPrecioUnitario(precioUnitario);
            detalle.setSubtotalLinea(subtotalLinea);

            orden.agregarDetalle(detalle);
            subtotal = subtotal.add(subtotalLinea);
        }

        BigDecimal impuestos = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(impuestos).setScale(2, RoundingMode.HALF_UP);

        orden.setSubtotal(subtotal);
        orden.setImpuestos(impuestos);
        orden.setTotal(total);

        Orden guardada = ordenRepository.save(orden);
        return toResponse(guardada);
    }

    @Transactional(readOnly = true)
    public OrdenResponse obtenerPorCodigo(String codigoOrden) {
        Orden orden = ordenRepository.findByCodigoOrden(limpiar(codigoOrden))
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Orden no encontrada con código: " + codigoOrden));
        return toResponse(orden);
    }

    private Usuario resolverUsuario(OrdenRequest request) {
        String documento = limpiar(request.documento());
        String email = limpiar(request.email());

        Optional<Usuario> porDocumento = usuarioRepository.findByDocumento(documento);
        Optional<Usuario> porEmail = usuarioRepository.findByEmail(email);

        if (porDocumento.isPresent() && porEmail.isPresent()
                && !porDocumento.get().getIdUsuario().equals(porEmail.get().getIdUsuario())) {
            throw new ReglaNegocioException("El documento y el email pertenecen a usuarios distintos");
        }

        Usuario usuario = porDocumento.or(() -> porEmail).orElseGet(Usuario::new);
        usuario.setDocumento(documento);
        usuario.setNombreCompleto(limpiar(request.nombreCompleto()));
        usuario.setEmail(email);
        usuario.setTelefono(limpiar(request.telefono()));
        usuario.setDireccion(limpiar(request.direccion()));

        if (usuario.getIdUsuario() == null) {
            usuario.setRol(RolUsuario.CLIENTE);
            usuario.setFechaRegistro(LocalDateTime.now());
            usuario.setActivo(Boolean.TRUE);
        }

        return usuarioRepository.save(usuario);
    }

    private String generarCodigoOrden() {
        return "ORD-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }

    private String limpiar(String valor) {
        return valor == null ? null : valor.trim();
    }

    private OrdenResponse toResponse(Orden orden) {
        List<DetalleOrdenResponse> detalles = orden.getDetalles().stream()
                .map(d -> new DetalleOrdenResponse(
                        d.getIdDetalle(),
                        d.getLocalidad().getIdLocalidad(),
                        d.getLocalidad().getNombre(),
                        d.getCantidad(),
                        d.getPrecioUnitario(),
                        d.getSubtotalLinea()))
                .toList();

        return new OrdenResponse(
                orden.getIdOrden(),
                orden.getCodigoOrden(),
                orden.getUsuario().getIdUsuario(),
                orden.getUsuario().getDocumento(),
                orden.getUsuario().getNombreCompleto(),
                orden.getFechaOrden(),
                orden.getSubtotal(),
                orden.getImpuestos(),
                orden.getTotal(),
                orden.getEstado(),
                detalles);
    }
}
