# pedidos-lab

Laboratorio práctico en **Spring Boot 4** (Java 21 y Maven) orientado a construir un servicio de gestión de pedidos de forma incremental por ramas, combinando **Arquitectura por Capas** y **Arquitectura Hexagonal (Puertos y Adaptadores)** con un núcleo de dominio 100% desacoplado del framework.

## Propósito del laboratorio

- Diseñar un **dominio puro** en Java sin dependencias de Spring, JPA ni librerías de infraestructura.
- Separar las reglas de negocio de los detalles técnicos (controladores REST, persistencia, configuración).
- Sentar una base limpia sobre la cual incorporar en ramas posteriores lógica de negocio (como descuentos), desarrollo guiado por pruebas (TDD) y adaptadores de entrada/salida.

## Arquitectura (Capas + Hexagonal)

Las dependencias siempre apuntan hacia el centro (`infrastructure -> application -> domain`). Ni `domain` ni `application` conocen frameworks ni detalles de entrega o almacenamiento.

```text
                       +-------------------------------------------+
                       |           infrastructure (Adapters)       |
                       |                                           |
  HTTP / REST -------> |  adapter.in (Controllers / DTOs)          |
                       |            |                              |
                       |            v                              |
                       |  +-------------------------------------+  |
                       |  |            application              |  |
                       |  |                                     |  |
                       |  |  port.in  (CrearPedidoUseCase)      |  |
                       |  |            |                        |  |
                       |  |            v                        |  |
                       |  |  +-------------------------------+  |  |
                       |  |  |            domain             |  |  |
                       |  |  |                               |  |  |
                       |  |  |  model (Pedido, ItemPedido)   |  |  |
                       |  |  |  Reglas e invariantes puras   |  |  |
                       |  |  +-------------------------------+  |  |
                       |  |            ^                        |  |
                       |  |            |                        |  |
                       |  |  port.out (PedidoRepositoryPort)    |  |
                       |  +-------------------------------------+  |
                       |            ^                              |
                       |            | (implements)                 |
  Base de datos <----- |  adapter.out (JPA / Persistencia)         |
                       +-------------------------------------------+
```

### Responsabilidad de cada paquete (`co.pragma.labs.pedidos`)

- **`domain`**: Núcleo del negocio. Contiene las entidades, objetos de valor y reglas puras (`domain.model`: `Pedido`, `ItemPedido`). No tiene anotaciones ni imports de Spring, JPA ni Jakarta.
- **`application`**: Orquestación de casos de uso y definición de contratos de entrada y salida.
  - `application.port.in`: Puertos de entrada que exponen las operaciones del sistema (`CrearPedidoUseCase`).
  - `application.port.out`: Puertos de salida que definen qué necesita la aplicación del exterior sin acoplarse a una tecnología (`PedidoRepositoryPort`).
- **`infrastructure`**: Capa externa (a implementar en próximas ramas). Contiene los adaptadores técnicos de entrada (controladores REST, DTOs), adaptadores de salida (repositorios JPA, entidades de base de datos, mappers) y la configuración de Spring Boot para cablear puertos y adaptadores.

## Comparación de arquitecturas

| Enfoque | Organización principal | Ventajas | Limitaciones |
| :--- | :--- | :--- | :--- |
| **Capas tradicional** | Separación horizontal por rol técnico (`controller`, `service`, `repository`, `entity`). | Simple, rápida de iniciar y familiar para cualquier equipo. | El dominio suele acoplarse a JPA/Spring y la lógica de negocio termina filtrándose hacia infraestructura. |
| **Modular (Monolito modular)** | División vertical por capacidades o dominios de negocio con fronteras explícitas entre módulos. | Reduce el acoplamiento entre funcionalidades y facilita escalar equipos o extraer servicios a futuro. | Requiere disciplina para mantener los límites internos y, por sí sola, no define cómo desacoplar el framework dentro de cada módulo. |
| **Hexagonal (Puertos y Adaptadores)** | Núcleo de dominio y casos de uso rodeados por puertos (interfaces) y adaptadores intercambiables. | Dominio 100% puro, alta testabilidad sin levantar el framework y facilidad para cambiar tecnologías de entrada/salida. | Introduce mayor número de clases, interfaces y mapeos en operaciones simples (CRUD básico). |

## TDD (Ciclo Rojo-Verde-Refactor)

En la rama `feat/tdd-discount-engine` se implementó el motor inicial de descuentos (`CalculadoraDescuento`) aplicando TDD estricto en dominio puro con JUnit 5 (sin levantar contexto de Spring Boot).

### Reglas de negocio cubiertas

- **Descuento estándar (10%)**: aplica cuando el subtotal del pedido es mayor o igual a `100.00`.
- **Descuento VIP (15%)**: aplica cuando `clienteVip` es `true` con prioridad VIP y **no acumulable** con el descuento estándar.
- **Sin descuento (`0.00`)**: aplica cuando el pedido no cumple ninguna condición o no tiene ítems.
- **Validación de entrada**: si el pedido es `null`, lanza `IllegalArgumentException`.
- **Precisión monetaria**: cálculos con `BigDecimal`, escala `2` y `RoundingMode.HALF_UP`.

### Propósito de los 3 commits del ciclo TDD

1. **`test(red)`**: definir primero el comportamiento esperado en `CalculadoraDescuentoTest` y confirmar que la ejecución falla antes de escribir código productivo.
2. **`feat(green)`**: implementar en `CalculadoraDescuento` el código mínimo necesario para que todas las pruebas unitarias pasen.
3. **`refactor`**: mejorar la legibilidad del código eliminando *magic numbers*, extrayendo constantes explícitas y métodos privados bien nombrados, manteniendo todas las pruebas en verde sin cambiar el comportamiento externo.

## Patrones GRASP aplicados

En la rama `feat/grasp-discount-policies` se refactorizó el motor de descuentos para eliminar condicionales rígidos (`if/else`) por tipo de descuento y evidenciar explícitamente tres patrones **GRASP** en el paquete `co.pragma.labs.pedidos.domain.policy`:

- **Polimorfismo**: Se definió la interfaz `PoliticaDescuento` (`aplica(Pedido)` y `calcular(Pedido)`). En lugar de ramificar por tipo de regla dentro de `CalculadoraDescuento`, cada política resuelve su propia condición y cálculo de forma polimórfica, permitiendo agregar nuevas reglas sin modificar `CalculadoraDescuento`.
- **Alta Cohesión**: Cada regla de negocio vive en una clase pequeña y enfocada con una única responsabilidad:
  - `DescuentoVip`: aplica `15%` únicamente cuando `clienteVip` es `true`.
  - `DescuentoPorMonto`: aplica `10%` únicamente cuando el subtotal es `>= 100.00`.
  - `SinDescuento`: política base que retorna `0.00` por defecto.
- **Bajo Acoplamiento**: `CalculadoraDescuento` depende exclusivamente de la abstracción `PoliticaDescuento` (recibe `List<PoliticaDescuento>` por constructor) y del modelo `Pedido`, sin referencias directas a las implementaciones concretas ni a ningún framework externo.

## API REST de Pedidos

En la rama `feat/orders-api` se conectó el flujo completo end-to-end respetando la Arquitectura Hexagonal: `PedidoController` (adaptador web de entrada) invoca los puertos de entrada (`CrearPedidoUseCase`, `ObtenerPedidoUseCase`), implementados por `CrearPedidoService` (Java puro, sin `@Service`), que colabora con `CalculadoraDescuento` y `PedidoRepositoryPort` (implementado por `InMemoryPedidoRepositoryAdapter`), todo cableado desde `PedidoConfig`.

### Endpoints disponibles

| Método | Ruta | Respuestas | Descripción |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/pedidos` | `201 Created`, `400 Bad Request` | Crea un pedido, calcula `subtotal`, `descuento` y `total` (`BigDecimal`, escala 2) y lo guarda en memoria. |
| `GET` | `/api/pedidos/{id}` | `200 OK`, `404 Not Found` | Consulta un pedido por su identificador junto con sus montos calculados. |

### Ejemplo de Request / Response

**Request (`POST /api/pedidos`)**

```json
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
```

**Response (`201 Created`)**

```json
{
  "id": "b7c8e910-4f2a-4c3b-9a1d-2e3f4a5b6c7d",
  "clienteVip": true,
  "subtotal": 200.00,
  "descuento": 30.00,
  "total": 170.00
}
```

### Ejemplo con `curl`

```bash
curl -X POST http://localhost:8080/api/pedidos \
  -H "Content-Type: application/json" \
  -d '{
    "clienteVip": true,
    "items": [
      { "sku": "SKU-001", "cantidad": 2, "precioUnitario": 100.00 }
    ]
  }'

curl http://localhost:8080/api/pedidos/{id}
```

## Registro de uso de IA

- **Rama `feat/architecture-base`**: Se utilizó **GitHub Copilot / Kiro** como apoyo para generar el esqueleto base del dominio (`ItemPedido`, `Pedido`), los puertos de aplicación (`CrearPedidoUseCase`, `PedidoRepositoryPort`) y la documentación arquitectónica inicial en este `README.md`. Se revisó el código generado y se validó que los paquetes `domain` y `application` no contengan anotaciones ni imports de Spring, JPA o Jakarta, manteniendo el dominio 100% puro.
- **Rama `feat/tdd-discount-engine`**: Se utilizó **GitHub Copilot / Kiro** siguiendo el ciclo TDD estricto para generar las pruebas unitarias (`CalculadoraDescuentoTest`), la implementación mínima (`CalculadoraDescuento`), la refactorización sin *magic numbers* y esta documentación; cada fase (Rojo, Verde y Refactor) se validó ejecutando `mvn test` (`.\mvnw.cmd test -Dtest=CalculadoraDescuentoTest`) y comprobando la ausencia de dependencias de framework en el dominio.
- **Rama `feat/grasp-discount-policies`**: Se utilizó **GitHub Copilot / Kiro** para extraer la interfaz `PoliticaDescuento`, implementar `DescuentoVip`, `DescuentoPorMonto` y `SinDescuento`, refactorizar `CalculadoraDescuento` hacia polimorfismo e inyección de políticas por constructor, añadir pruebas unitarias dedicadas por política y documentar los patrones GRASP; se validó ejecutando `mvn test` (`.\mvnw.cmd test -Dtest=*Test` en `domain.policy`) y verificando que `domain` continúe 100% libre de anotaciones o imports de Spring/JPA/Jakarta.
- **Rama `feat/orders-api`**: Se utilizó **GitHub Copilot / Kiro** para implementar `CrearPedidoService`, `ObtenerPedidoUseCase`, `PedidoResultado`, `InMemoryPedidoRepositoryAdapter`, la configuración de beans en `PedidoConfig`, los DTOs validados y `PedidoController`, junto con `CrearPedidoServiceTest`, `PedidoControllerTest` y la documentación REST; se validó ejecutando `mvn test` (`.\mvnw.cmd test`) completo y verificando que `domain` y `application` no contengan anotaciones ni imports de Spring o Jakarta.
