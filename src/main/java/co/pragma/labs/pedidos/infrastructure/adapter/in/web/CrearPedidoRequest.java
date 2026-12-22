package co.pragma.labs.pedidos.infrastructure.adapter.in.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CrearPedidoRequest(
        @NotNull(message = "El indicador clienteVip es obligatorio")
        Boolean clienteVip,

        @NotEmpty(message = "El pedido debe contener al menos un ítem")
        @Valid
        List<@NotNull(message = "El ítem no puede ser nulo") ItemPedidoRequest> items
) {
}
