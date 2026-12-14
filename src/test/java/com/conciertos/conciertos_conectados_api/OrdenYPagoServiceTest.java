package com.conciertos.conciertos_conectados_api;

import com.conciertos.conciertos_conectados_api.dto.DetalleOrdenRequest;
import com.conciertos.conciertos_conectados_api.dto.OrdenRequest;
import com.conciertos.conciertos_conectados_api.dto.OrdenResponse;
import com.conciertos.conciertos_conectados_api.dto.PagoRequest;
import com.conciertos.conciertos_conectados_api.dto.PagoResponse;
import com.conciertos.conciertos_conectados_api.entity.DetalleOrden;
import com.conciertos.conciertos_conectados_api.entity.Entrada;
import com.conciertos.conciertos_conectados_api.entity.EstadoEvento;
import com.conciertos.conciertos_conectados_api.entity.EstadoOrden;
import com.conciertos.conciertos_conectados_api.entity.EstadoPago;
import com.conciertos.conciertos_conectados_api.entity.Evento;
import com.conciertos.conciertos_conectados_api.entity.Localidad;
import com.conciertos.conciertos_conectados_api.entity.MetodoPago;
import com.conciertos.conciertos_conectados_api.entity.Orden;
import com.conciertos.conciertos_conectados_api.entity.Pago;
import com.conciertos.conciertos_conectados_api.entity.RolUsuario;
import com.conciertos.conciertos_conectados_api.entity.Usuario;
import com.conciertos.conciertos_conectados_api.exception.ConflictoException;
import com.conciertos.conciertos_conectados_api.repository.EntradaRepository;
import com.conciertos.conciertos_conectados_api.repository.LocalidadRepository;
import com.conciertos.conciertos_conectados_api.repository.OrdenRepository;
import com.conciertos.conciertos_conectados_api.repository.PagoRepository;
import com.conciertos.conciertos_conectados_api.repository.UsuarioRepository;
import com.conciertos.conciertos_conectados_api.service.OrdenService;
import com.conciertos.conciertos_conectados_api.service.PagoService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrdenYPagoServiceTest {

    @Mock
    private OrdenRepository ordenRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private LocalidadRepository localidadRepository;

    @Mock
    private PagoRepository pagoRepository;

    @Mock
    private EntradaRepository entradaRepository;

    private OrdenService ordenService;
    private PagoService pagoService;

    @BeforeEach
    void setUp() {
        ordenService = new OrdenService(
                ordenRepository,
                usuarioRepository,
                localidadRepository,
                new BigDecimal("0.19")
        );
        pagoService = new PagoService(
                pagoRepository,
                ordenRepository,
                entradaRepository,
                ordenService
        );
    }

    @Test
    void crearOrdenCalculaTotalesYDescuentaCupo() {
        Usuario usuario = crearUsuario();
        Localidad localidad = crearLocalidad(10, new BigDecimal("100000.00"));

        when(usuarioRepository.findByDocumento("1090400002")).thenReturn(Optional.of(usuario));
        when(usuarioRepository.findByEmail("carlos@ejemplo.co")).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);
        when(localidadRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(localidad));
        when(localidadRepository.existsByEventoIdEventoAndEntradasDisponiblesGreaterThan(1L, 0)).thenReturn(true);
        when(ordenRepository.save(any(Orden.class))).thenAnswer(inv -> {
            Orden orden = inv.getArgument(0);
            orden.setIdOrden(1L);
            return orden;
        });

        OrdenRequest request = new OrdenRequest(
                "1090400002",
                "Carlos Mendoza",
                "carlos@ejemplo.co",
                "+573112223344",
                "Calle 15",
                List.of(new DetalleOrdenRequest(1L, 2))
        );

        OrdenResponse response = ordenService.crearOrden(request, null);

        assertEquals(new BigDecimal("200000.00"), response.subtotal());
        assertEquals(new BigDecimal("38000.00"), response.impuestos());
        assertEquals(new BigDecimal("238000.00"), response.total());
        assertEquals(EstadoOrden.PENDIENTE, response.estado());
        assertEquals(8, localidad.getEntradasDisponibles());
        assertNotNull(response.codigoOrden());
    }

    @Test
    void crearOrdenFallaCuandoCupoEsInsuficiente() {
        Usuario usuario = crearUsuario();
        Localidad localidad = crearLocalidad(1, new BigDecimal("100000.00"));

        when(usuarioRepository.findByDocumento("1090400002")).thenReturn(Optional.of(usuario));
        when(usuarioRepository.findByEmail("carlos@ejemplo.co")).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);
        when(localidadRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(localidad));

        OrdenRequest request = new OrdenRequest(
                "1090400002",
                "Carlos Mendoza",
                "carlos@ejemplo.co",
                "+573112223344",
                "Calle 15",
                List.of(new DetalleOrdenRequest(1L, 3))
        );

        assertThrows(ConflictoException.class, () -> ordenService.crearOrden(request, null));
    }

    @Test
    void registrarPagoApruebaOrdenYGeneraEntradasUnicas() {
        Usuario usuario = crearUsuario();
        Localidad localidad = crearLocalidad(10, new BigDecimal("100000.00"));

        Orden orden = new Orden();
        orden.setIdOrden(5L);
        orden.setCodigoOrden("ORD-ABC123");
        orden.setUsuario(usuario);
        orden.setEstado(EstadoOrden.PENDIENTE);
        orden.setSubtotal(new BigDecimal("200000.00"));
        orden.setImpuestos(new BigDecimal("38000.00"));
        orden.setTotal(new BigDecimal("238000.00"));

        DetalleOrden detalle = new DetalleOrden();
        detalle.setIdDetalle(10L);
        detalle.setLocalidad(localidad);
        detalle.setCantidad(3);
        detalle.setPrecioUnitario(new BigDecimal("100000.00"));
        detalle.setSubtotalLinea(new BigDecimal("300000.00"));
        orden.agregarDetalle(detalle);

        when(ordenRepository.findByCodigoOrden("ORD-ABC123")).thenReturn(Optional.of(orden));
        when(pagoRepository.existsByOrdenIdOrdenAndEstado(5L, EstadoPago.APROBADO)).thenReturn(false);
        when(pagoRepository.save(any(Pago.class))).thenAnswer(inv -> {
            Pago pago = inv.getArgument(0);
            pago.setIdPago(1L);
            return pago;
        });

        PagoRequest request = new PagoRequest("ORD-ABC123", MetodoPago.NEQUI, "NEQ-999", new BigDecimal("238000.00"));
        PagoResponse response = pagoService.registrarPago(request, null);

        assertEquals(EstadoPago.APROBADO, response.estado());
        assertEquals(EstadoOrden.PAGADA, orden.getEstado());

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Entrada>> captor = ArgumentCaptor.forClass(List.class);
        verify(entradaRepository).saveAll(captor.capture());
        assertEquals(3, captor.getValue().size());
    }

    private Usuario crearUsuario() {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(2L);
        usuario.setDocumento("1090400002");
        usuario.setNombreCompleto("Carlos Mendoza");
        usuario.setEmail("carlos@ejemplo.co");
        usuario.setRol(RolUsuario.CLIENTE);
        usuario.setActivo(Boolean.TRUE);
        return usuario;
    }

    private Localidad crearLocalidad(int disponibles, BigDecimal precio) {
        Evento evento = new Evento();
        evento.setIdEvento(1L);
        evento.setTitulo("Super Concierto");
        evento.setEstado(EstadoEvento.EN_VENTA);

        Localidad localidad = new Localidad();
        localidad.setIdLocalidad(1L);
        localidad.setEvento(evento);
        localidad.setNombre("VIP");
        localidad.setPrecio(precio);
        localidad.setCapacidadTotal(100);
        localidad.setEntradasDisponibles(disponibles);
        return localidad;
    }
}
