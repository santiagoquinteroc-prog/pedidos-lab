package co.pragma.labs.pedidos.application.port.in;

import java.util.Optional;

public interface ObtenerPedidoUseCase {

    Optional<PedidoResultado> obtenerPorId(String id);
}
