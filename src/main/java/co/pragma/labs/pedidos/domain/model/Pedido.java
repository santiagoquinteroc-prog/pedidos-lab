package co.pragma.labs.pedidos.domain.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public class Pedido {

    private final String id;
    private final boolean clienteVip;
    private final List<ItemPedido> items;

    public Pedido(String id, boolean clienteVip, List<ItemPedido> items) {
        if (id != null && id.isBlank()) {
            throw new IllegalArgumentException("El identificador del pedido no puede estar vacío");
        }
        Objects.requireNonNull(items, "La lista de ítems no puede ser nula");
        this.id = id;
        this.clienteVip = clienteVip;
        this.items = List.copyOf(items);
    }

    public BigDecimal calcularSubtotal() {
        return items.stream()
                .map(ItemPedido::calcularSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public String getId() {
        return id;
    }

    public boolean isClienteVip() {
        return clienteVip;
    }

    public List<ItemPedido> getItems() {
        return items;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Pedido pedido)) {
            return false;
        }
        return clienteVip == pedido.clienteVip
                && Objects.equals(id, pedido.id)
                && Objects.equals(items, pedido.items);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, clienteVip, items);
    }

    @Override
    public String toString() {
        return "Pedido{"
                + "id='" + id + '\''
                + ", clienteVip=" + clienteVip
                + ", items=" + items
                + '}';
    }
}
