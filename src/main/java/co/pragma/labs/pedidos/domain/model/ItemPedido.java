package co.pragma.labs.pedidos.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

public record ItemPedido(String sku, int cantidad, BigDecimal precioUnitario) {

    public ItemPedido {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("El SKU del ítem es obligatorio");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }
        Objects.requireNonNull(precioUnitario, "El precio unitario es obligatorio");
        if (precioUnitario.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El precio unitario no puede ser negativo");
        }
    }

    public BigDecimal calcularSubtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }
}
