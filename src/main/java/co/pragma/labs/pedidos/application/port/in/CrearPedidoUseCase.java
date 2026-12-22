package co.pragma.labs.pedidos.application.port.in;

import co.pragma.labs.pedidos.domain.model.ItemPedido;
import co.pragma.labs.pedidos.domain.model.Pedido;

import java.util.List;
import java.util.Objects;

public interface CrearPedidoUseCase {

    Pedido crear(CrearPedidoCommand command);

    record CrearPedidoCommand(boolean clienteVip, List<ItemPedido> items) {

        public CrearPedidoCommand {
            Objects.requireNonNull(items, "La lista de ítems no puede ser nula");
            items = List.copyOf(items);
        }
    }
}
