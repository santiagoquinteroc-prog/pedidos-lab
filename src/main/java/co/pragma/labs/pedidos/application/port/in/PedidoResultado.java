package co.pragma.labs.pedidos.application.port.in;

import co.pragma.labs.pedidos.domain.model.Pedido;

import java.math.BigDecimal;
import java.util.Objects;

public record PedidoResultado(
        Pedido pedido,
        BigDecimal subtotal,
        BigDecimal descuento,
        BigDecimal total
) {

    public PedidoResultado {
        Objects.requireNonNull(pedido, "El pedido no puede ser nulo");
        Objects.requireNonNull(subtotal, "El subtotal no puede ser nulo");
        Objects.requireNonNull(descuento, "El descuento no puede ser nulo");
        Objects.requireNonNull(total, "El total no puede ser nulo");
    }
}
