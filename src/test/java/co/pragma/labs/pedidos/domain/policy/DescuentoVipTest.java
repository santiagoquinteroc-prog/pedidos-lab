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

@DisplayName("DescuentoVip - Política de descuento del 15% para clientes VIP")
class DescuentoVipTest {

    private final DescuentoVip politica = new DescuentoVip();

    @Test
    @DisplayName("Debe aplicar y calcular 15% cuando el cliente es VIP")
    void debeAplicarYCalcularQuincePorCientoParaClienteVip() {
        Pedido pedidoVip = new Pedido(
                "PED-VIP-1",
                true,
                List.of(new ItemPedido("SKU-1", 1, new BigDecimal("80.00")))
        );

        assertTrue(politica.aplica(pedidoVip));
        assertEquals(new BigDecimal("12.00"), politica.calcular(pedidoVip));
    }

    @Test
    @DisplayName("No debe aplicar y debe retornar 0.00 cuando el cliente no es VIP")
    void noDebeAplicarParaClienteNormal() {
        Pedido pedidoNormal = new Pedido(
                "PED-NORM-1",
                false,
                List.of(new ItemPedido("SKU-1", 2, new BigDecimal("100.00")))
        );

        assertFalse(politica.aplica(pedidoNormal));
        assertEquals(new BigDecimal("0.00"), politica.calcular(pedidoNormal));
    }

    @Test
    @DisplayName("Debe manejar pedido nulo de forma segura en aplica y lanzar excepción en calcular")
    void debeManejarPedidoNulo() {
        assertFalse(politica.aplica(null));
        assertThrows(IllegalArgumentException.class, () -> politica.calcular(null));
    }
}
