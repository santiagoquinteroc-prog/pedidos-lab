package co.pragma.labs.pedidos.infrastructure.adapter.in.web;

import co.pragma.labs.pedidos.application.port.in.PedidoResultado;

import java.math.BigDecimal;

public record PedidoResponse(
        String id,
        boolean clienteVip,
        BigDecimal subtotal,
        BigDecimal descuento,
        BigDecimal total
) {

    public static PedidoResponse from(PedidoResultado resultado) {
        return new PedidoResponse(
                resultado.pedido().getId(),
                resultado.pedido().isClienteVip(),
                resultado.subtotal(),
                resultado.descuento(),
                resultado.total()
        );
    }
}
