package com.conciertos.conciertos_conectados_api.service;

import com.conciertos.conciertos_conectados_api.dto.DetalleOrdenRequest;
import com.conciertos.conciertos_conectados_api.dto.DetalleOrdenResponse;
import com.conciertos.conciertos_conectados_api.dto.OrdenRequest;
import com.conciertos.conciertos_conectados_api.dto.OrdenResponse;
import com.conciertos.conciertos_conectados_api.entity.DetalleOrden;
import com.conciertos.conciertos_conectados_api.entity.EstadoEvento;
import com.conciertos.conciertos_conectados_api.entity.EstadoOrden;
import com.conciertos.conciertos_conectados_api.entity.Evento;
import com.conciertos.conciertos_conectados_api.entity.Localidad;
import com.conciertos.conciertos_conectados_api.entity.Orden;
import com.conciertos.conciertos_conectados_api.entity.RolUsuario;
import com.conciertos.conciertos_conectados_api.entity.Usuario;
import com.conciertos.conciertos_conectados_api.exception.ConflictoException;
import com.conciertos.conciertos_conectados_api.exception.RecursoNoEncontradoException;
import com.conciertos.conciertos_conectados_api.exception.ReglaNegocioException;
import com.conciertos.conciertos_conectados_api.repository.LocalidadRepository;
import com.conciertos.conciertos_conectados_api.repository.OrdenRepository;
import com.conciertos.conciertos_conectados_api.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrdenService {

    private final OrdenRepository ordenRepository;
    private final UsuarioRepository usuarioRepository;
    private final LocalidadRepository localidadRepository;
    private final BigDecimal tasaImpuesto;

    public OrdenService(
            OrdenRepository ordenRepository,
            UsuarioRepository usuarioRepository,
            LocalidadRepository localidadRepository,
            @Value("${app.orden.tasa-impuesto:0.19}") BigDecimal tasaImpuesto
    ) {
        this.ordenRepository = ordenRepository;
        this.usuarioRepository = usuarioRepository;
        this.localidadRepository = localidadRepository;
        this.tasaImpuesto = tasaImpuesto;
    }

    @Transactional
    public OrdenResponse crearOrden(OrdenRequest request, Authentication authentication) {
        Usuario usuario = resolverUsuario(request, authentication);

        Orden orden = new Orden();
        orden.setCodigoOrden(generarCodigoOrden());
        orden.setUsuario(usuario);
        orden.setFechaOrden(LocalDateTime.now());
        orden.setEstado(EstadoOrden.PENDIENTE);

        BigDecimal subtotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        Set<Evento> eventosAfectados = new HashSet<>();

        for (DetalleOrdenRequest item : request.items()) {
            Localidad localidad = localidadRepository.findByIdForUpdate(item.idLocalidad())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "Localidad no encontrada con id: " + item.idLocalidad()));

            if (localidad.getEvento().getEstado() != EstadoEvento.EN_VENTA) {
                throw new ConflictoException(
                        "El evento de la localidad " + localidad.getNombre() + " no está disponible para la venta");
            }

            if (localidad.getEntradasDisponibles() < item.cantidad()) {
                throw new ConflictoException(
                        "Cupo insuficiente en la localidad: " + localidad.getNombre());
            }

            localidad.setEntradasDisponibles(localidad.getEntradasDisponibles() - item.cantidad());
            localidadRepository.save(localidad);
            eventosAfectados.add(localidad.getEvento());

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

        for (Evento evento : eventosAfectados) {
            if (!localidadRepository.existsByEventoIdEventoAndEntradasDisponiblesGreaterThan(
                    evento.getIdEvento(), 0)) {
                evento.setEstado(EstadoEvento.AGOTADO);
            }
        }

        BigDecimal impuestos = subtotal.multiply(tasaImpuesto).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(impuestos).setScale(2, RoundingMode.HALF_UP);

        orden.setSubtotal(subtotal);
        orden.setImpuestos(impuestos);
        orden.setTotal(total);

        Orden guardada = ordenRepository.save(orden);
        return toResponse(guardada);
    }

    @Transactional(readOnly = true)
    public OrdenResponse obtenerPorCodigo(String codigoOrden, Authentication authentication) {
        Orden orden = buscarPorCodigo(codigoOrden);
        validarAccesoOrden(orden, authentication);
        return toResponse(orden);
    }

    @Transactional(readOnly = true)
    public List<OrdenResponse> listarMisOrdenes(Authentication authentication) {
        String email = authentication.getName();
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + email));
        return ordenRepository.findByUsuarioIdUsuarioOrderByFechaOrdenDesc(usuario.getIdUsuario()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrdenResponse> listarTodas() {
        return ordenRepository.findAllByOrderByFechaOrdenDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public OrdenResponse cancelarOrden(String codigoOrden, Authentication authentication) {
        Orden orden = buscarPorCodigo(codigoOrden);
        validarAccesoOrden(orden, authentication);

        if (orden.getEstado() != EstadoOrden.PENDIENTE) {
            throw new ConflictoException(
                    "Solo se pueden cancelar órdenes en estado PENDIENTE; estado actual: " + orden.getEstado());
        }

        for (DetalleOrden detalle : orden.getDetalles()) {
            Localidad localidad = localidadRepository.findByIdForUpdate(detalle.getLocalidad().getIdLocalidad())
                    .orElseThrow(() -> new RecursoNoEncontradoException(
                            "Localidad no encontrada con id: " + detalle.getLocalidad().getIdLocalidad()));
            int restaurado = Math.min(
                    localidad.getCapacidadTotal(),
                    localidad.getEntradasDisponibles() + detalle.getCantidad()
            );
            localidad.setEntradasDisponibles(restaurado);
            localidadRepository.save(localidad);

            Evento evento = localidad.getEvento();
            if (evento.getEstado() == EstadoEvento.AGOTADO && restaurado > 0) {
                evento.setEstado(EstadoEvento.EN_VENTA);
            }
        }

        orden.setEstado(EstadoOrden.CANCELADA);
        return toResponse(ordenRepository.save(orden));
    }

    public Orden buscarPorCodigo(String codigoOrden) {
        return ordenRepository.findByCodigoOrden(limpiar(codigoOrden))
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Orden no encontrada con código: " + codigoOrden));
    }

    public static void validarAccesoOrden(Orden orden, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return;
        }
        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        if (!esAdmin && !orden.getUsuario().getEmail().equalsIgnoreCase(authentication.getName())) {
            throw new AccessDeniedException("No tienes permiso para acceder a esta orden");
        }
    }

    private Usuario resolverUsuario(OrdenRequest request, Authentication authentication) {
        String documento = limpiar(request.documento());
        String email = limpiar(request.email()).toLowerCase();

        if (authentication != null && authentication.isAuthenticated()) {
            boolean esAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
            if (!esAdmin && !email.equalsIgnoreCase(authentication.getName())) {
                throw new AccessDeniedException("No puedes crear una orden a nombre de otro correo electrónico");
            }
        }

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
