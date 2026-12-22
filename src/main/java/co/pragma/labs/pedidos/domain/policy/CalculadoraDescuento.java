package co.pragma.labs.pedidos.domain.policy;

import co.pragma.labs.pedidos.domain.model.Pedido;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CalculadoraDescuento {

    private static final int ESCALA_MONETARIA = 2;
    private static final RoundingMode MODO_REDONDEO = RoundingMode.HALF_UP;
    private static final BigDecimal DESCUENTO_CERO = BigDecimal.ZERO.setScale(ESCALA_MONETARIA, MODO_REDONDEO);
    private static final BigDecimal MONTO_MINIMO_DESCUENTO_ESTANDAR = new BigDecimal("100.00");
    private static final BigDecimal TASA_SIN_DESCUENTO = BigDecimal.ZERO;
    private static final BigDecimal TASA_DESCUENTO_ESTANDAR = new BigDecimal("0.10");
    private static final BigDecimal TASA_DESCUENTO_VIP = new BigDecimal("0.15");

    public BigDecimal calcularDescuento(Pedido pedido) {
        validarPedido(pedido);

        BigDecimal subtotal = pedido.calcularSubtotal();
        if (!tieneSubtotalPositivo(subtotal)) {
            return DESCUENTO_CERO;
        }

        BigDecimal tasaDescuento = determinarTasaDescuento(pedido, subtotal);
        return aplicarPorcentaje(subtotal, tasaDescuento);
    }

    private void validarPedido(Pedido pedido) {
        if (pedido == null) {
            throw new IllegalArgumentException("El pedido no puede ser nulo");
        }
    }

    private boolean tieneSubtotalPositivo(BigDecimal subtotal) {
        return subtotal.compareTo(BigDecimal.ZERO) > 0;
    }

    private BigDecimal determinarTasaDescuento(Pedido pedido, BigDecimal subtotal) {
        if (pedido.isClienteVip()) {
            return TASA_DESCUENTO_VIP;
        }
        if (aplicaDescuentoEstandar(subtotal)) {
            return TASA_DESCUENTO_ESTANDAR;
        }
        return TASA_SIN_DESCUENTO;
    }

    private boolean aplicaDescuentoEstandar(BigDecimal subtotal) {
        return subtotal.compareTo(MONTO_MINIMO_DESCUENTO_ESTANDAR) >= 0;
    }

    private BigDecimal aplicarPorcentaje(BigDecimal subtotal, BigDecimal tasa) {
        return subtotal.multiply(tasa).setScale(ESCALA_MONETARIA, MODO_REDONDEO);
    }
}
