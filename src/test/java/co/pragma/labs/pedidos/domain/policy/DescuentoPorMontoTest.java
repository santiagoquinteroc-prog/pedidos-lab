package co.pragma.labs.pedidos.domain.policy;

import co.pragma.labs.pedidos.domain.model.ItemPedido;
import co.pragma.labs.pedidos.domain.model.Pedido;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("DescuentoPorMonto - Política de descuento del 10% para subtotales >= 100.00")
class DescuentoPorMontoTest {

    private final DescuentoPorMonto politica = new DescuentoPorMonto();

    @Test
    @DisplayName("Debe aplicar y calcular 10% cuando el subtotal es igual a 100.00")
    void debeAplicarYCalcularDiezPorCientoEnElUmbral() {
        Pedido pedido = new Pedido(
                "PED-MNT-1",
                false,
                List.of(new ItemPedido("SKU-1", 2, new BigDecimal("50.00")))
        );

        assertTrue(politica.aplica(pedido));
        assertEquals(new BigDecimal("10.00"), politica.calcular(pedido));
    }

    @Test
    @DisplayName("No debe aplicar y debe retornar 0.00 cuando el subtotal es menor a 100.00")
    void noDebeAplicarCuandoSubtotalEsMenorACien() {
        Pedido pedido = new Pedido(
                "PED-MNT-2",
                false,
                List.of(new ItemPedido("SKU-1", 1, new BigDecimal("99.99")))
        );

        assertFalse(politica.aplica(pedido));
        assertEquals(new BigDecimal("0.00"), politica.calcular(pedido));
    }

    @Test
    @DisplayName("Debe manejar pedido nulo de forma segura en aplica y lanzar excepción en calcular")
    void debeManejarPedidoNulo() {
        assertFalse(politica.aplica(null));
        assertThrows(IllegalArgumentException.class, () -> politica.calcular(null));
    }
}
