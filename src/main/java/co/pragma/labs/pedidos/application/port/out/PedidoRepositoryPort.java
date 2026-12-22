package co.pragma.labs.pedidos.application.port.out;

import co.pragma.labs.pedidos.domain.model.Pedido;

import java.util.Optional;

public interface PedidoRepositoryPort {

    Pedido save(Pedido pedido);

    Optional<Pedido> findById(String id);
}
