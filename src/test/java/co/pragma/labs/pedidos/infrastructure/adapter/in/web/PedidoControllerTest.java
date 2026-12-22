package co.pragma.labs.pedidos.infrastructure.adapter.in.web;

import co.pragma.labs.pedidos.application.port.in.CrearPedidoUseCase;
import co.pragma.labs.pedidos.application.port.in.ObtenerPedidoUseCase;
import co.pragma.labs.pedidos.application.port.in.PedidoResultado;
import co.pragma.labs.pedidos.domain.model.ItemPedido;
import co.pragma.labs.pedidos.domain.model.Pedido;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PedidoController.class)
@DisplayName("PedidoController - Pruebas de capa web REST")
class PedidoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CrearPedidoUseCase crearPedidoUseCase;

    @MockitoBean
    private ObtenerPedidoUseCase obtenerPedidoUseCase;

    @Test
    @DisplayName("POST /api/pedidos debe retornar 201 Created con los valores calculados")
    void debeRetornar201AlCrearPedidoValido() throws Exception {
        Pedido pedido = new Pedido(
                "ped-123",
                true,
                List.of(new ItemPedido("SKU-001", 2, new BigDecimal("100.00")))
        );
        PedidoResultado resultado = new PedidoResultado(
                pedido,
                new BigDecimal("200.00"),
                new BigDecimal("30.00"),
                new BigDecimal("170.00")
        );
        when(crearPedidoUseCase.crear(any())).thenReturn(resultado);

        String requestJson = """
                {
                  "clienteVip": true,
                  "items": [
                    {
                      "sku": "SKU-001",
                      "cantidad": 2,
                      "precioUnitario": 100.00
                    }
                  ]
                }
                """;

        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/pedidos/ped-123"))
                .andExpect(jsonPath("$.id").value("ped-123"))
                .andExpect(jsonPath("$.clienteVip").value(true))
                .andExpect(jsonPath("$.subtotal").value(200.00))
                .andExpect(jsonPath("$.descuento").value(30.00))
                .andExpect(jsonPath("$.total").value(170.00));
    }

    @Test
    @DisplayName("POST /api/pedidos debe retornar 400 Bad Request cuando el DTO es inválido")
    void debeRetornar400CuandoDtoEsInvalido() throws Exception {
        String invalidRequestJson = """
                {
                  "clienteVip": null,
                  "items": []
                }
                """;

        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequestJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/pedidos/{id} debe retornar 200 OK cuando el pedido existe")
    void debeRetornar200CuandoPedidoExiste() throws Exception {
        Pedido pedido = new Pedido(
                "ped-456",
                false,
                List.of(new ItemPedido("SKU-002", 2, new BigDecimal("50.00")))
        );
        PedidoResultado resultado = new PedidoResultado(
                pedido,
                new BigDecimal("100.00"),
                new BigDecimal("10.00"),
                new BigDecimal("90.00")
        );
        when(obtenerPedidoUseCase.obtenerPorId("ped-456")).thenReturn(Optional.of(resultado));

        mockMvc.perform(get("/api/pedidos/ped-456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("ped-456"))
                .andExpect(jsonPath("$.clienteVip").value(false))
                .andExpect(jsonPath("$.subtotal").value(100.00))
                .andExpect(jsonPath("$.descuento").value(10.00))
                .andExpect(jsonPath("$.total").value(90.00));
    }

    @Test
    @DisplayName("GET /api/pedidos/{id} debe retornar 404 Not Found cuando el pedido no existe")
    void debeRetornar404CuandoPedidoNoExiste() throws Exception {
        when(obtenerPedidoUseCase.obtenerPorId("no-existe")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/pedidos/no-existe"))
                .andExpect(status().isNotFound());
    }
}
