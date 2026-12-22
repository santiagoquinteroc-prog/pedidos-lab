package co.pragma.labs.pedidos.domain.policy;

import co.pragma.labs.pedidos.domain.model.Pedido;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class DescuentoPorMonto implements PoliticaDescuento {

    private static final int ESCALA_MONETARIA = 2;
    private static final RoundingMode MODO_REDONDEO = RoundingMode.HALF_UP;
    private static final BigDecimal DESCUENTO_CERO = BigDecimal.ZERO.setScale(ESCALA_MONETARIA, MODO_REDONDEO);
    private static final BigDecimal MONTO_MINIMO = new BigDecimal("100.00");
    private static final BigDecimal TASA_DESCUENTO = new BigDecimal("0.10");

    @Override
    public boolean aplica(Pedido pedido) {
        return pedido != null && pedido.calcularSubtotal().compareTo(MONTO_MINIMO) >= 0;
    }

    @Override
    public BigDecimal calcular(Pedido pedido) {
        if (pedido == null) {
            throw new IllegalArgumentException("El pedido no puede ser nulo");
        }
        if (!aplica(pedido)) {
            return DESCUENTO_CERO;
        }
        return pedido.calcularSubtotal()
                .multiply(TASA_DESCUENTO)
                .setScale(ESCALA_MONETARIA, MODO_REDONDEO);
    }
}
