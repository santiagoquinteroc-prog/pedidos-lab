package co.pragma.labs.pedidos.domain.policy;

import co.pragma.labs.pedidos.domain.model.Pedido;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class SinDescuento implements PoliticaDescuento {

    private static final int ESCALA_MONETARIA = 2;
    private static final RoundingMode MODO_REDONDEO = RoundingMode.HALF_UP;
    private static final BigDecimal DESCUENTO_CERO = BigDecimal.ZERO.setScale(ESCALA_MONETARIA, MODO_REDONDEO);

    @Override
    public boolean aplica(Pedido pedido) {
        return pedido != null;
    }

    @Override
    public BigDecimal calcular(Pedido pedido) {
        if (pedido == null) {
            throw new IllegalArgumentException("El pedido no puede ser nulo");
        }
        return DESCUENTO_CERO;
    }
}
