package co.pragma.labs.pedidos.domain.policy;

import co.pragma.labs.pedidos.domain.model.ItemPedido;
import co.pragma.labs.pedidos.domain.model.Pedido;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("CalculadoraDescuento - Reglas de negocio de descuentos")
class CalculadoraDescuentoTest {

    private CalculadoraDescuento calculadoraDescuento;

    @BeforeEach
    void setUp() {
        calculadoraDescuento = new CalculadoraDescuento(List.of(
                new DescuentoVip(),
                new DescuentoPorMonto(),
                new SinDescuento()
        ));
    }

    @Test
    @DisplayName("Debe retornar 0.00 cuando el pedido es normal y el subtotal es menor a 100.00")
    void debeRetornarCeroParaPedidoNormalMenorACien() {
        Pedido pedido = new Pedido(
                "PED-001",
                false,
                List.of(new ItemPedido("SKU-001", 1, new BigDecimal("99.99")))
        );

        BigDecimal descuento = calculadoraDescuento.calcularDescuento(pedido);

        assertEquals(new BigDecimal("0.00"), descuento);
    }

    @Test
    @DisplayName("Debe aplicar 10% de descuento cuando el pedido es normal y el subtotal es mayor o igual a 100.00")
    void debeAplicarDiezPorCientoParaPedidoNormalMayorOIgualACien() {
        Pedido pedido = new Pedido(
                "PED-002",
                false,
                List.of(new ItemPedido("SKU-002", 2, new BigDecimal("50.00")))
        );

        BigDecimal descuento = calculadoraDescuento.calcularDescuento(pedido);

        assertEquals(new BigDecimal("10.00"), descuento);
    }

    @Test
    @DisplayName("Debe aplicar 15% de descuento (no acumulable) cuando el cliente es VIP y el subtotal es >= 100.00")
    void debeAplicarQuincePorCientoNoAcumulableParaClienteVipConSubtotalAlto() {
        Pedido pedido = new Pedido(
                "PED-003",
                true,
                List.of(new ItemPedido("SKU-003", 2, new BigDecimal("100.00")))
        );

        BigDecimal descuento = calculadoraDescuento.calcularDescuento(pedido);

        assertEquals(new BigDecimal("30.00"), descuento);
    }

    @Test
    @DisplayName("Debe aplicar 15% de descuento cuando el cliente es VIP incluso con subtotal menor a 100.00")
    void debeAplicarQuincePorCientoParaClienteVipConSubtotalMenorACien() {
        Pedido pedido = new Pedido(
                "PED-004",
                true,
                List.of(new ItemPedido("SKU-004", 1, new BigDecimal("80.00")))
        );

        BigDecimal descuento = calculadoraDescuento.calcularDescuento(pedido);

        assertEquals(new BigDecimal("12.00"), descuento);
    }

    @Test
    @DisplayName("Debe retornar 0.00 cuando el pedido no tiene ítems")
    void debeRetornarCeroParaPedidoVacio() {
        Pedido pedidoVacio = new Pedido("PED-005", true, List.of());

        BigDecimal descuento = calculadoraDescuento.calcularDescuento(pedidoVacio);

        assertEquals(new BigDecimal("0.00"), descuento);
    }

    @Test
    @DisplayName("Debe lanzar IllegalArgumentException cuando el pedido es nulo")
    void debeLanzarExcepcionCuandoPedidoEsNulo() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculadoraDescuento.calcularDescuento(null)
        );

        assertEquals("El pedido no puede ser nulo", exception.getMessage());
    }

    @Test
    @DisplayName("Debe aplicar el mayor descuento sin importar el orden en que se inyecten las políticas")
    void debeAplicarMayorDescuentoSinImportarElOrdenDePoliticas() {
        CalculadoraDescuento calculadoraOrdenInvertido = new CalculadoraDescuento(List.of(
                new SinDescuento(),
                new DescuentoPorMonto(),
                new DescuentoVip()
        ));
        Pedido pedidoVipAlto = new Pedido(
                "PED-006",
                true,
                List.of(new ItemPedido("SKU-006", 2, new BigDecimal("100.00")))
        );

        BigDecimal descuento = calculadoraOrdenInvertido.calcularDescuento(pedidoVipAlto);

        assertEquals(new BigDecimal("30.00"), descuento);
    }

    @Test
    @DisplayName("Debe permitir extender con nuevas políticas por polimorfismo sin modificar CalculadoraDescuento")
    void debePermitirExtenderConNuevaPoliticaPolimorfica() {
        PoliticaDescuento politicaPromocional = new PoliticaDescuento() {
            @Override
            public boolean aplica(Pedido pedido) {
                return pedido != null;
            }

            @Override
            public BigDecimal calcular(Pedido pedido) {
                return pedido.calcularSubtotal()
                        .multiply(new BigDecimal("0.20"))
                        .setScale(2, RoundingMode.HALF_UP);
            }
        };
        CalculadoraDescuento calculadoraConPromo = new CalculadoraDescuento(List.of(
                new DescuentoVip(),
                new DescuentoPorMonto(),
                politicaPromocional
        ));
        Pedido pedido = new Pedido(
                "PED-007",
                true,
                List.of(new ItemPedido("SKU-007", 1, new BigDecimal("200.00")))
        );

        BigDecimal descuento = calculadoraConPromo.calcularDescuento(pedido);

        assertEquals(new BigDecimal("40.00"), descuento);
    }

    @Test
    @DisplayName("Debe lanzar IllegalArgumentException si la lista de políticas es nula o vacía")
    void debeLanzarExcepcionCuandoPoliticasSonNulasOVacias() {
        assertThrows(IllegalArgumentException.class, () -> new CalculadoraDescuento(null));
        assertThrows(IllegalArgumentException.class, () -> new CalculadoraDescuento(List.of()));
    }
}
