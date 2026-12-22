package co.pragma.labs.pedidos.domain.policy;

import co.pragma.labs.pedidos.domain.model.Pedido;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CalculadoraDescuento {

    private static final int ESCALA_MONETARIA = 2;
    private static final BigDecimal CERO = BigDecimal.ZERO.setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
    private static final BigDecimal UMBRAL_DESCUENTO_ESTANDAR = new BigDecimal("100.00");
    private static final BigDecimal PORCENTAJE_ESTANDAR = new BigDecimal("0.10");
    private static final BigDecimal PORCENTAJE_VIP = new BigDecimal("0.15");

    public BigDecimal calcularDescuento(Pedido pedido) {
        if (pedido == null) {
            throw new IllegalArgumentException("El pedido no puede ser nulo");
        }

        BigDecimal subtotal = pedido.calcularSubtotal();
        if (subtotal.compareTo(BigDecimal.ZERO) <= 0) {
            return CERO;
        }

        if (pedido.isClienteVip()) {
            return subtotal.multiply(PORCENTAJE_VIP)
                    .setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
        }

        if (subtotal.compareTo(UMBRAL_DESCUENTO_ESTANDAR) >= 0) {
            return subtotal.multiply(PORCENTAJE_ESTANDAR)
                    .setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
        }

        return CERO;
    }
}
