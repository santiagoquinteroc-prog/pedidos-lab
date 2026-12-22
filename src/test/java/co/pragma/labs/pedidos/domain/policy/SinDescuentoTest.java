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

@DisplayName("SinDescuento - Política por defecto sin descuento (0.00)")
class SinDescuentoTest {

    private final SinDescuento politica = new SinDescuento();

    @Test
    @DisplayName("Debe aplicar a cualquier pedido válido y retornar 0.00")
    void debeAplicarYRetornarCeroParaCualquierPedido() {
        Pedido pedido = new Pedido(
                "PED-SIN-1",
                false,
                List.of(new ItemPedido("SKU-1", 1, new BigDecimal("50.00")))
        );

        assertTrue(politica.aplica(pedido));
        assertEquals(new BigDecimal("0.00"), politica.calcular(pedido));
    }

    @Test
    @DisplayName("Debe manejar pedido nulo de forma segura en aplica y lanzar excepción en calcular")
    void debeManejarPedidoNulo() {
        assertFalse(politica.aplica(null));
        assertThrows(IllegalArgumentException.class, () -> politica.calcular(null));
    }
}
