package co.pragma.labs.pedidos.infrastructure.adapter.in.web;

import co.pragma.labs.pedidos.application.port.in.CrearPedidoUseCase;
import co.pragma.labs.pedidos.application.port.in.CrearPedidoUseCase.CrearPedidoCommand;
import co.pragma.labs.pedidos.application.port.in.ObtenerPedidoUseCase;
import co.pragma.labs.pedidos.application.port.in.PedidoResultado;
import co.pragma.labs.pedidos.domain.model.ItemPedido;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final CrearPedidoUseCase crearPedidoUseCase;
    private final ObtenerPedidoUseCase obtenerPedidoUseCase;

    public PedidoController(
            CrearPedidoUseCase crearPedidoUseCase,
            ObtenerPedidoUseCase obtenerPedidoUseCase
    ) {
        this.crearPedidoUseCase = crearPedidoUseCase;
        this.obtenerPedidoUseCase = obtenerPedidoUseCase;
    }

    @PostMapping
    public ResponseEntity<PedidoResponse> crearPedido(@Valid @RequestBody CrearPedidoRequest request) {
        List<ItemPedido> items = request.items().stream()
                .map(item -> new ItemPedido(item.sku(), item.cantidad(), item.precioUnitario()))
                .toList();

        PedidoResultado resultado = crearPedidoUseCase.crear(
                new CrearPedidoCommand(request.clienteVip(), items)
        );
        PedidoResponse response = PedidoResponse.from(resultado);

        return ResponseEntity
                .created(URI.create("/api/pedidos/" + response.id()))
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponse> obtenerPedido(@PathVariable String id) {
        return obtenerPedidoUseCase.obtenerPorId(id)
                .map(PedidoResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
