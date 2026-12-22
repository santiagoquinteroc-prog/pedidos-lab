package co.pragma.labs.pedidos.domain.policy;

import co.pragma.labs.pedidos.domain.model.Pedido;

import java.math.BigDecimal;

public interface PoliticaDescuento {

    boolean aplica(Pedido pedido);

    BigDecimal calcular(Pedido pedido);
}
