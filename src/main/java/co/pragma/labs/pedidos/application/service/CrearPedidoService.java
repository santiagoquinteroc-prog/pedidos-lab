package co.pragma.labs.pedidos.application.service;

import co.pragma.labs.pedidos.application.port.in.CrearPedidoUseCase;
import co.pragma.labs.pedidos.application.port.in.ObtenerPedidoUseCase;
import co.pragma.labs.pedidos.application.port.in.PedidoResultado;
import co.pragma.labs.pedidos.application.port.out.PedidoRepositoryPort;
import co.pragma.labs.pedidos.domain.model.Pedido;
import co.pragma.labs.pedidos.domain.policy.CalculadoraDescuento;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class CrearPedidoService implements CrearPedidoUseCase, ObtenerPedidoUseCase {

    private static final int ESCALA_MONETARIA = 2;
    private static final RoundingMode MODO_REDONDEO = RoundingMode.HALF_UP;

    private final PedidoRepositoryPort pedidoRepositoryPort;
    private final CalculadoraDescuento calculadoraDescuento;

    public CrearPedidoService(
            PedidoRepositoryPort pedidoRepositoryPort,
            CalculadoraDescuento calculadoraDescuento
    ) {
        this.pedidoRepositoryPort = Objects.requireNonNull(
                pedidoRepositoryPort, "El repositorio de pedidos es obligatorio"
        );
        this.calculadoraDescuento = Objects.requireNonNull(
                calculadoraDescuento, "La calculadora de descuento es obligatoria"
        );
    }

    @Override
    public PedidoResultado crear(CrearPedidoCommand command) {
        if (command == null) {
            throw new IllegalArgumentException("El comando de creación de pedido no puede ser nulo");
        }
        if (command.items().isEmpty()) {
            throw new IllegalArgumentException("El pedido debe contener al menos un ítem");
        }

        Pedido nuevoPedido = new Pedido(
                UUID.randomUUID().toString(),
                command.clienteVip(),
                command.items()
        );
        Pedido pedidoGuardado = pedidoRepositoryPort.save(nuevoPedido);
        return construirResultado(pedidoGuardado);
    }

    @Override
    public Optional<PedidoResultado> obtenerPorId(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return pedidoRepositoryPort.findById(id)
                .map(this::construirResultado);
    }

    private PedidoResultado construirResultado(Pedido pedido) {
        BigDecimal subtotal = pedido.calcularSubtotal().setScale(ESCALA_MONETARIA, MODO_REDONDEO);
        BigDecimal descuento = calculadoraDescuento.calcularDescuento(pedido)
                .setScale(ESCALA_MONETARIA, MODO_REDONDEO);
        BigDecimal total = subtotal.subtract(descuento).setScale(ESCALA_MONETARIA, MODO_REDONDEO);
        return new PedidoResultado(pedido, subtotal, descuento, total);
    }
}
