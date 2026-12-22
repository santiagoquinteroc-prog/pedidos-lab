package co.pragma.labs.pedidos.application.service;

import co.pragma.labs.pedidos.application.port.in.CrearPedidoUseCase.CrearPedidoCommand;
import co.pragma.labs.pedidos.application.port.in.PedidoResultado;
import co.pragma.labs.pedidos.application.port.out.PedidoRepositoryPort;
import co.pragma.labs.pedidos.domain.model.ItemPedido;
import co.pragma.labs.pedidos.domain.model.Pedido;
import co.pragma.labs.pedidos.domain.policy.CalculadoraDescuento;
import co.pragma.labs.pedidos.domain.policy.DescuentoPorMonto;
import co.pragma.labs.pedidos.domain.policy.DescuentoVip;
import co.pragma.labs.pedidos.domain.policy.SinDescuento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("CrearPedidoService - Orquestación pura del caso de uso de pedidos")
class CrearPedidoServiceTest {

    private FakePedidoRepository fakeRepository;
    private CrearPedidoService service;

    @BeforeEach
    void setUp() {
        fakeRepository = new FakePedidoRepository();
        CalculadoraDescuento calculadoraDescuento = new CalculadoraDescuento(List.of(
                new DescuentoVip(),
                new DescuentoPorMonto(),
                new SinDescuento()
        ));
        service = new CrearPedidoService(fakeRepository, calculadoraDescuento);
    }

    @Test
    @DisplayName("Debe crear un pedido VIP con UUID, calcular 15% de descuento, total y persistirlo")
    void debeCrearPedidoVipCalcularDescuentoYPersistir() {
        CrearPedidoCommand command = new CrearPedidoCommand(
                true,
                List.of(new ItemPedido("SKU-001", 2, new BigDecimal("100.00")))
        );

        PedidoResultado resultado = service.crear(command);

        assertNotNull(resultado.pedido().getId());
        assertDoesNotThrow(() -> UUID.fromString(resultado.pedido().getId()));
        assertTrue(resultado.pedido().isClienteVip());
        assertEquals(new BigDecimal("200.00"), resultado.subtotal());
        assertEquals(new BigDecimal("30.00"), resultado.descuento());
        assertEquals(new BigDecimal("170.00"), resultado.total());
        assertTrue(fakeRepository.findById(resultado.pedido().getId()).isPresent());
    }

    @Test
    @DisplayName("Debe crear un pedido normal >= 100.00 con 10% de descuento y consultarlo por ID")
    void debeCrearPedidoNormalYRecuperarloPorId() {
        CrearPedidoCommand command = new CrearPedidoCommand(
                false,
                List.of(new ItemPedido("SKU-002", 2, new BigDecimal("50.00")))
        );

        PedidoResultado creado = service.crear(command);
        Optional<PedidoResultado> encontrado = service.obtenerPorId(creado.pedido().getId());

        assertTrue(encontrado.isPresent());
        assertEquals(new BigDecimal("100.00"), encontrado.get().subtotal());
        assertEquals(new BigDecimal("10.00"), encontrado.get().descuento());
        assertEquals(new BigDecimal("90.00"), encontrado.get().total());
    }

    @Test
    @DisplayName("Debe retornar Optional.empty cuando el pedido no existe")
    void debeRetornarVacioCuandoPedidoNoExiste() {
        Optional<PedidoResultado> resultado = service.obtenerPorId("id-inexistente");

        assertTrue(resultado.isEmpty());
    }

    @Test
    @DisplayName("Debe rechazar comando nulo o sin ítems")
    void debeRechazarComandoInvalido() {
        assertThrows(IllegalArgumentException.class, () -> service.crear(null));
        assertThrows(
                IllegalArgumentException.class,
                () -> service.crear(new CrearPedidoCommand(false, List.of()))
        );
    }

    private static class FakePedidoRepository implements PedidoRepositoryPort {

        private final Map<String, Pedido> data = new HashMap<>();

        @Override
        public Pedido save(Pedido pedido) {
            data.put(pedido.getId(), pedido);
            return pedido;
        }

        @Override
        public Optional<Pedido> findById(String id) {
            return Optional.ofNullable(data.get(id));
        }
    }
}
