package co.pragma.labs.pedidos.infrastructure.config;

import co.pragma.labs.pedidos.application.port.out.PedidoRepositoryPort;
import co.pragma.labs.pedidos.application.service.CrearPedidoService;
import co.pragma.labs.pedidos.domain.policy.CalculadoraDescuento;
import co.pragma.labs.pedidos.domain.policy.DescuentoPorMonto;
import co.pragma.labs.pedidos.domain.policy.DescuentoVip;
import co.pragma.labs.pedidos.domain.policy.SinDescuento;
import co.pragma.labs.pedidos.infrastructure.adapter.out.persistence.InMemoryPedidoRepositoryAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class PedidoConfig {

    @Bean
    public PedidoRepositoryPort pedidoRepositoryPort() {
        return new InMemoryPedidoRepositoryAdapter();
    }

    @Bean
    public CalculadoraDescuento calculadoraDescuento() {
        return new CalculadoraDescuento(List.of(
                new DescuentoVip(),
                new DescuentoPorMonto(),
                new SinDescuento()
        ));
    }

    @Bean
    public CrearPedidoService crearPedidoService(
            PedidoRepositoryPort pedidoRepositoryPort,
            CalculadoraDescuento calculadoraDescuento
    ) {
        return new CrearPedidoService(pedidoRepositoryPort, calculadoraDescuento);
    }
}
