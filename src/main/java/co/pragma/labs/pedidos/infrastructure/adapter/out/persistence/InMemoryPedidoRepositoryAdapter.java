package co.pragma.labs.pedidos.infrastructure.adapter.out.persistence;

import co.pragma.labs.pedidos.application.port.out.PedidoRepositoryPort;
import co.pragma.labs.pedidos.domain.model.Pedido;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryPedidoRepositoryAdapter implements PedidoRepositoryPort {

    private final Map<String, Pedido> storage = new ConcurrentHashMap<>();

    @Override
    public Pedido save(Pedido pedido) {
        if (pedido == null) {
            throw new IllegalArgumentException("El pedido no puede ser nulo");
        }
        if (pedido.getId() == null || pedido.getId().isBlank()) {
            throw new IllegalArgumentException("El identificador del pedido es obligatorio");
        }
        storage.put(pedido.getId(), pedido);
        return pedido;
    }

    @Override
    public Optional<Pedido> findById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(storage.get(id));
    }
}
