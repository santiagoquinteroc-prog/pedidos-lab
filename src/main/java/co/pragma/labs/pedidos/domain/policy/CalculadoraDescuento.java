package co.pragma.labs.pedidos.domain.policy;

import co.pragma.labs.pedidos.domain.model.Pedido;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

public class CalculadoraDescuento {

    private static final int ESCALA_MONETARIA = 2;
    private static final RoundingMode MODO_REDONDEO = RoundingMode.HALF_UP;
    private static final BigDecimal DESCUENTO_CERO = BigDecimal.ZERO.setScale(ESCALA_MONETARIA, MODO_REDONDEO);

    private final List<PoliticaDescuento> politicas;

    public CalculadoraDescuento(List<PoliticaDescuento> politicas) {
        if (politicas == null || politicas.isEmpty()) {
            throw new IllegalArgumentException("Debe proporcionar al menos una política de descuento");
        }
        this.politicas = List.copyOf(politicas);
    }

    public BigDecimal calcularDescuento(Pedido pedido) {
        validarPedido(pedido);

        if (pedido.calcularSubtotal().compareTo(BigDecimal.ZERO) <= 0) {
            return DESCUENTO_CERO;
        }

        return politicas.stream()
                .filter(politica -> politica.aplica(pedido))
                .map(politica -> politica.calcular(pedido))
                .max(Comparator.naturalOrder())
                .orElse(DESCUENTO_CERO)
                .setScale(ESCALA_MONETARIA, MODO_REDONDEO);
    }

    private void validarPedido(Pedido pedido) {
        if (pedido == null) {
            throw new IllegalArgumentException("El pedido no puede ser nulo");
        }
    }
}
