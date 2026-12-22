# pedidos-lab

Laboratorio práctico en **Spring Boot 4** (Java 21 y Maven) orientado a construir un servicio de gestión de pedidos de forma incremental por ramas, cerrando brechas técnicas en **Arquitectura por Capas y Hexagonal**, **TDD**, **Patrones GRASP**, **API REST limpia**, **uso responsable de IA** y **prácticas Scrum (DoR / DoD)**.

## Propósito del laboratorio

- Diseñar un **dominio puro** en Java sin dependencias de Spring, JPA ni librerías de infraestructura.
- Separar las reglas de negocio de los detalles técnicos (controladores REST, persistencia, configuración).
- Evolucionar el proyecto por ramas con entregas verificables mediante pruebas automatizadas y revisión por Pull Request.

## Resumen de ramas técnicas y brechas cerradas

| Rama | Brecha técnica cerrada | Entregables principales |
| :--- | :--- | :--- |
| `feat/architecture-base` | Diseño de **Arquitectura por Capas + Hexagonal** con núcleo desacoplado del framework. | `domain.model` (`ItemPedido`, `Pedido`), `application.port.in` (`CrearPedidoUseCase`), `application.port.out` (`PedidoRepositoryPort`) y documentación arquitectónica base. |
| `feat/tdd-discount-engine` | Aplicación de **TDD estricto (Rojo-Verde-Refactor)** en dominio puro sin levantar Spring. | `CalculadoraDescuentoTest`, `CalculadoraDescuento` con `BigDecimal` (escala 2, `RoundingMode.HALF_UP`) y trazabilidad en commits `test(red)`, `feat(green)` y `refactor`. |
| `feat/grasp-discount-policies` | Refactorización con **Patrones GRASP** (**Polimorfismo**, **Alta Cohesión** y **Bajo Acoplamiento**). | `PoliticaDescuento`, `DescuentoVip`, `DescuentoPorMonto`, `SinDescuento`, inyección de políticas en `CalculadoraDescuento` y pruebas unitarias dedicadas por política. |
| `feat/orders-api` | Conexión **end-to-end** de puertos, casos de uso y adaptadores REST/persistencia sin contaminar `domain` ni `application`. | `CrearPedidoService`, `ObtenerPedidoUseCase`, `PedidoResultado`, `InMemoryPedidoRepositoryAdapter`, `PedidoConfig`, DTOs validados, `PedidoController`, `CrearPedidoServiceTest` y `PedidoControllerTest`. |
| `docs/ai-and-scrum-evidence` | Consolidación documental de evidencias técnicas, **uso de IA** y **Scrum (DoR / DoD)**. | Documentación final consolidada en este `README.md`. |

## Arquitectura (Capas + Hexagonal)

Las dependencias siempre apuntan hacia el centro (`infrastructure -> application -> domain`). Ni `domain` ni `application` conocen frameworks ni detalles de entrega o almacenamiento.

```text
                       +-------------------------------------------+
                       |           infrastructure (Adapters)       |
                       |                                           |
  HTTP / REST -------> |  adapter.in.web (PedidoController / DTOs) |
                       |            |                              |
                       |            v                              |
                       |  +-------------------------------------+  |
                       |  |            application              |  |
                       |  |                                     |  |
                       |  |  port.in  (CrearPedidoUseCase,      |  |
                       |  |            ObtenerPedidoUseCase)    |  |
                       |  |  service  (CrearPedidoService)      |  |
                       |  |            |                        |  |
                       |  |            v                        |  |
                       |  |  +-------------------------------+  |  |
                       |  |  |            domain             |  |  |
                       |  |  |                               |  |  |
                       |  |  |  model  (Pedido, ItemPedido)  |  |  |
                       |  |  |  policy (PoliticaDescuento,   |  |  |
                       |  |  |          CalculadoraDescuento)|  |  |
                       |  |  +-------------------------------+  |  |
                       |  |            ^                        |  |
                       |  |            |                        |  |
                       |  |  port.out (PedidoRepositoryPort)    |  |
                       |  +-------------------------------------+  |
                       |            ^                              |
                       |            | (implements)                 |
  Memoria / BD <------ |  adapter.out.persistence (InMemory...)    |
                       |  config (PedidoConfig @Configuration)     |
                       +-------------------------------------------+
```

### Responsabilidad de cada paquete (`co.pragma.labs.pedidos`)

- **`domain`**: Núcleo del negocio. Contiene modelos (`domain.model`: `Pedido`, `ItemPedido`) y políticas puras (`domain.policy`: `PoliticaDescuento`, `DescuentoVip`, `DescuentoPorMonto`, `SinDescuento`, `CalculadoraDescuento`). No tiene anotaciones ni imports de Spring, JPA ni Jakarta.
- **`application`**: Orquestación de casos de uso y contratos de entrada/salida, también libre de `@Service` y dependencias de framework.
  - `application.port.in`: Puertos de entrada (`CrearPedidoUseCase`, `ObtenerPedidoUseCase`, `PedidoResultado`).
  - `application.port.out`: Puertos de salida (`PedidoRepositoryPort`).
  - `application.service`: Implementación pura del caso de uso (`CrearPedidoService`).
- **`infrastructure`**: Capa externa con adaptadores técnicos y cableado de Spring Boot.
  - `infrastructure.adapter.in.web`: `PedidoController` y DTOs con validaciones Jakarta (`CrearPedidoRequest`, `ItemPedidoRequest`, `PedidoResponse`).
  - `infrastructure.adapter.out.persistence`: `InMemoryPedidoRepositoryAdapter` (`ConcurrentHashMap<String, Pedido>`).
  - `infrastructure.config`: `PedidoConfig` (`@Configuration`) que registra los `@Bean` de `PedidoRepositoryPort`, `CalculadoraDescuento` y `CrearPedidoService`.

### Comparación de arquitecturas

| Enfoque | Organización principal | Ventajas | Limitaciones |
| :--- | :--- | :--- | :--- |
| **Capas tradicional** | Separación horizontal por rol técnico (`controller`, `service`, `repository`, `entity`). | Simple, rápida de iniciar y familiar para cualquier equipo. | El dominio suele acoplarse a JPA/Spring y la lógica de negocio termina filtrándose hacia infraestructura. |
| **Modular (Monolito modular)** | División vertical por capacidades o dominios de negocio con fronteras explícitas entre módulos. | Reduce el acoplamiento entre funcionalidades y facilita escalar equipos o extraer servicios a futuro. | Requiere disciplina para mantener los límites internos y, por sí sola, no define cómo desacoplar el framework dentro de cada módulo. |
| **Hexagonal (Puertos y Adaptadores)** | Núcleo de dominio y casos de uso rodeados por puertos (interfaces) y adaptadores intercambiables. | Dominio 100% puro, alta testabilidad sin levantar el framework y facilidad para cambiar tecnologías de entrada/salida. | Introduce mayor número de clases, interfaces y mapeos en operaciones simples (CRUD básico). |

## TDD (Ciclo Rojo-Verde-Refactor)

En `feat/tdd-discount-engine` se implementó el motor inicial de descuentos aplicando TDD estricto en dominio puro con JUnit 5 (sin `@SpringBootTest`):

- **Reglas de negocio**:
  - Subtotal `>= 100.00` → **10% de descuento**.
  - Cliente VIP (`clienteVip == true`) → **15% de descuento** (prioridad VIP, no acumulable).
  - Sin condiciones aplicables o pedido sin ítems → **`0.00`**.
  - Pedido `null` → lanza `IllegalArgumentException`.
  - Precisión monetaria con `BigDecimal`, escala `2` y `RoundingMode.HALF_UP`.
- **Trazabilidad de los 3 commits**:
  1. **`test(red)`**: definir las pruebas unitarias en `CalculadoraDescuentoTest` y confirmar el fallo inicial.
  2. **`feat(green)`**: implementar en `CalculadoraDescuento` el código mínimo para pasar todas las pruebas.
  3. **`refactor`**: eliminar *magic numbers*, extraer constantes y métodos privados claros manteniendo el verde.

## Patrones GRASP aplicados

En `feat/grasp-discount-policies` se refactorizó `co.pragma.labs.pedidos.domain.policy` para eliminar condicionales rígidos por tipo de descuento:

- **Polimorfismo**: interfaz `PoliticaDescuento` (`aplica(Pedido)` y `calcular(Pedido)`), permitiendo agregar nuevas reglas sin modificar `CalculadoraDescuento`.
- **Alta Cohesión**: cada regla vive en su propia clase enfocada (`DescuentoVip`, `DescuentoPorMonto`, `SinDescuento`).
- **Bajo Acoplamiento**: `CalculadoraDescuento` depende únicamente de `PoliticaDescuento` (recibida como `List<PoliticaDescuento>` por constructor) y de `Pedido`, sin referencias a clases concretas ni frameworks.

## API REST de Pedidos

En `feat/orders-api` se expuso el flujo completo end-to-end mediante `PedidoController`:

| Método | Ruta | Respuestas | Descripción |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/pedidos` | `201 Created`, `400 Bad Request` | Crea un pedido con UUID, calcula `subtotal`, `descuento` y `total` (`BigDecimal`, escala 2) y lo guarda en memoria. |
| `GET` | `/api/pedidos/{id}` | `200 OK`, `404 Not Found` | Consulta un pedido por su identificador junto con sus valores calculados. |

### Ejemplo de Request / Response

```json
// POST /api/pedidos (Request)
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

```json
// 201 Created (Response)
{
  "id": "b7c8e910-4f2a-4c3b-9a1d-2e3f4a5b6c7d",
  "clienteVip": true,
  "subtotal": 200.00,
  "descuento": 30.00,
  "total": 170.00
}
```

```bash
curl -X POST http://localhost:8080/api/pedidos \
  -H "Content-Type: application/json" \
  -d '{"clienteVip":true,"items":[{"sku":"SKU-001","cantidad":2,"precioUnitario":100.00}]}'

curl http://localhost:8080/api/pedidos/{id}
```

## Comandos rápidos

> Requisitos: **Java 21+** (`JAVA_HOME` apuntando a un JDK 21 o superior) y Maven Wrapper incluido (`mvnw` / `mvnw.cmd`).

| Acción | Windows (PowerShell) | Linux / macOS |
| :--- | :--- | :--- |
| **Compilar el proyecto** | `.\mvnw.cmd clean compile` | `./mvnw clean compile` |
| **Ejecutar toda la suite de pruebas** | `.\mvnw.cmd test` | `./mvnw test` |
| **Ejecutar solo pruebas unitarias de dominio** | `.\mvnw.cmd test "-Dtest=co.pragma.labs.pedidos.domain.policy.*Test"` | `./mvnw test -Dtest='co.pragma.labs.pedidos.domain.policy.*Test'` |
| **Levantar la API localmente** | `.\mvnw.cmd spring-boot:run` | `./mvnw spring-boot:run` |

## Cierre de brechas Scrum (DoR / DoD)

El laboratorio se gestionó siguiendo disciplina Scrum con tablero y trazabilidad en **Jira**, aplicando explícitamente criterios de entrada y salida en cada historia técnica:

- **Definition of Ready (DoR)** antes de iniciar cada rama:
  - Historia de usuario / tarea técnica redactada con alcance claro, restricciones arquitectónicas explícitas y **criterios de aceptación** verificables.
  - **Estimación** definida y dependencias entre historias identificadas (por ejemplo, arquitectura base previa al motor TDD y políticas GRASP previas a la exposición REST).
  - Estrategia de rama y convención de commits acordadas antes de codificar.
- **Definition of Done (DoD)** antes de cerrar cada historia en Jira:
  - Código implementado respetando pureza de `domain` y `application` (sin fugas de Spring/JPA/Jakarta).
  - **Pruebas automatizadas en verde** (`mvn test`) cubriendo casos felices, bordes y validaciones.
  - **Pull Request creado y revisado** hacia `main`, sin conflictos y con evidencia documental actualizada en `README.md`.

## Registro de uso de IA

| Rama | Herramientas de IA utilizadas | Uso aplicado | Validaciones humanas y técnicas |
| :--- | :--- | :--- | :--- |
| `feat/architecture-base` | **GitHub Copilot** (licencia de Pragma) y **Kiro** | Generación del esqueleto inicial de `domain.model` (`ItemPedido`, `Pedido`), puertos `application.port.in` / `application.port.out` y documentación arquitectónica base. | Revisión manual de imports y anotaciones confirmando 0 dependencias de Spring/JPA/Jakarta en `domain` y `application`; compilación con `mvn test-compile` y revisión de PR #1. |
| `feat/tdd-discount-engine` | **GitHub Copilot** (licencia de Pragma) y **Kiro** | Asistencia en el ciclo TDD estricto: pruebas unitarias `CalculadoraDescuentoTest` (`test(red)`), implementación mínima (`feat(green)`) y refactorización eliminando *magic numbers* (`refactor`). | Ejecución de `mvn test` en cada una de las 3 fases (fallo controlado en Rojo, paso en Verde y regresión en Refactor), validación de precisión `BigDecimal` (`HALF_UP`, escala 2) y revisión de PR #2. |
| `feat/grasp-discount-policies` | **GitHub Copilot** (licencia de Pragma) y **Kiro** | Extracción de `PoliticaDescuento`, implementación de `DescuentoVip`, `DescuentoPorMonto` y `SinDescuento`, refactorización polimórfica de `CalculadoraDescuento` y pruebas unitarias por política. | Ejecución de `mvn test` (17 pruebas unitarias en verde), verificación de ausencia de referencias concretas en `CalculadoraDescuento`, pureza de `domain` y revisión de PR #3. |
| `feat/orders-api` | **GitHub Copilot** (licencia de Pragma) y **Kiro** | Implementación de `CrearPedidoService`, `ObtenerPedidoUseCase`, `PedidoResultado`, `InMemoryPedidoRepositoryAdapter`, cableado en `PedidoConfig`, DTOs con Jakarta Validation, `PedidoController` y pruebas unitarias/web (`CrearPedidoServiceTest`, `PedidoControllerTest`). | Ejecución completa de `mvn test` (26 pruebas en verde: dominio, servicio, `@WebMvcTest` y contexto Spring Boot), verificación de pureza en `domain` y `application` y revisión de PR. |
| `docs/ai-and-scrum-evidence` | **GitHub Copilot** (licencia de Pragma) y **Kiro** | Consolidación del `README.md` final con mapa de brechas cerradas por rama, tabla de uso de IA, comandos rápidos y evidencias de Scrum (DoR / DoD). | Revisión integral de consistencia entre documentación, ramas e historial de PRs, verificando que no se modificó código fuente ni pruebas (`git status` / `git diff`). |
