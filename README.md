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

## Registro de uso de IA

- **Rama `feat/architecture-base`**: Se utilizó **GitHub Copilot / Kiro** como apoyo para generar el esqueleto base del dominio (`ItemPedido`, `Pedido`), los puertos de aplicación (`CrearPedidoUseCase`, `PedidoRepositoryPort`) y la documentación arquitectónica inicial en este `README.md`.
- **Validación humana y técnica**: Se revisó el código generado y se validó que los paquetes `domain` y `application` no contengan anotaciones ni imports de Spring, JPA o Jakarta, manteniendo el dominio 100% puro.
