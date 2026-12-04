# SaboresYa: pedidos de comida a domicilio con patrones de diseño y Spring Boot

Proyecto final (Caso C) del curso *Modelos de Programación*.

## 1. Descripción del caso y cómo ejecutarlo

**SaboresYa** es una plataforma de domicilios (ficticia) que conecta restaurantes con clientes. Este servicio web permite consultar restaurantes y su carta, armar un pedido con adiciones a los platos, elegir cómo se entrega, calcular el valor con la tarifa que corresponda, confirmar o cancelar el pedido, cobrarlo con una pasarela de pago externa (simulada) y avisar a quien deba enterarse. Los datos viven **en memoria** (no hay base de datos) y se cargan al arrancar.

El proyecto sigue el método de las guías: primero el **dominio** (Java puro, probado en consola) y después la capa web con Spring Boot. Los patrones se implementan a mano en el paquete `dominio`, que **no importa nada de Spring**.

### Requisitos

- **Java 17 o superior** (probado con Java 21).
- **Maven 3.6 o superior**.
- Spring Boot 3.3.5 (se descarga con Maven).

### Ejecutar la API

```bash
mvn spring-boot:run
```

La API queda en `http://localhost:8080`. Para empaquetar y ejecutar el jar:

```bash
mvn clean package
java -jar target/saboresya-0.0.1-SNAPSHOT.jar
```

### Probar la API

- `pruebas.http` (IntelliJ o la extensión REST Client de VS Code): cubre F1 a F6, el reporte y los errores 400, 404, 409 y 402. Hay que ejecutarlo **en orden y con la aplicación recién arrancada** (explicación al inicio del archivo).
- Con `curl`, por ejemplo:

```bash
curl http://localhost:8080/api/restaurantes
curl -X POST http://localhost:8080/api/pedidos -H "Content-Type: application/json" \
  -d '{"restauranteId":1,"items":[{"platoId":1,"cantidad":2,"adiciones":["QUESO","PAPAS"]}],"tipoEntrega":"MOTO","tipoCliente":"PRIMER_PEDIDO","propina":2000}'
```

### Probar el dominio en consola (sin arrancar Spring)

```bash
mvn compile
java -Dstdout.encoding=UTF-8 -cp target/classes com.saboresya.config.AppConsola
```

Recorre pedido exitoso con adiciones, errores de validación, transiciones de estado, pago aprobado y rechazado, resumen y reportes (53 comprobaciones; termina con código 1 si alguna falla). Usa un reloj fijo a las 13:00 de Bogotá para que sea repetible.

### Estructura

```
saboresya/
|-- README.md
|-- pruebas.http
|-- pom.xml
`-- src/main/java/edu/modelos/saboresya/
    |-- SaboresyaApplication.java
    |-- dominio/   Java puro, SIN Spring: patrones y reglas de negocio
    |-- config/    SaboresyaConfig (@Configuration: ensamblaje y datos de ejemplo) y AppConsola
    `-- web/       Controladores, DTO (web/dto) y ManejadorErrores
```

---

## 2. Tabla de patrones

Patrones implementados: **10** (2 creacionales, 3 estructurales, 5 de comportamiento). **No** se implementan P2 (Factory), P8 (Composite) ni P14 (Command/Memento). Los tipos de entrega no usan una fábrica: son clases que implementan una interfaz y se registran por nombre en `SaboresyaConfig`.

Todos los archivos están bajo `src/main/java/com/saboresya/dominio/`.

| Problema | Patrón | Clases que lo implementan | Archivos |
|---|---|---|---|
| P1: un pedido tiene muchos datos y varios son opcionales | **Builder** (creacional) | `PedidoBuilder` (construye `Pedido`) | `modelo/PedidoBuilder.java`, `modelo/Pedido.java` |
| P3: consecutivo de pedidos y parámetros globales únicos | **Singleton** (creacional) | `ParametrosApp` | `parametros/ParametrosApp.java` |
| P4: adiciones combinables que cambian precio y descripción | **Decorator** (estructural) | `ProductoPedido`, `PlatoBase`, `AdicionDecorator`, `QuesoExtra`, `PorcionPapas`, `SalsaExtra`, `BebidaAdicional` | `adicion/*.java` |
| P5: la pasarela externa tiene otro formato de datos | **Adapter** (estructural) | `ProcesadorPago` (objetivo), `AdaptadorPasarelaExterna`, `PasarelaExterna` (adaptada), `ResultadoPago`, `RespuestaExterna` | `pago/*.java` |
| P6: el cliente de la API no debe conocer validación, tarifa, pago ni avisos | **Facade** (estructural) | `SaboresYaFachada` (apoyada por `ArmadorItems`, `Catalogos`, `DatosPedido`, `DatosItem`) | `fachada/*.java` |
| P9: la tarifa se cobra distinto según el caso y debe poder cambiarse | **Strategy** (comportamiento) | `EstrategiaTarifa`, `TarifaNormal`, `TarifaEnvioGratis`, `TarifaPrimerPedido`, `TarifaPremium`, `DesgloseTarifa` | `tarifa/*.java` |
| P10: varias validaciones antes de crear el pedido, que pueden variar | **Chain of Responsibility** (comportamiento) | `ValidadorPedido`, `ValidadorRestauranteAbierto`, `ValidadorDisponibilidad`, `ValidadorMaximoPlatos`, `ValidadorMontoMinimo`, `ValidadorEdad`, `ValidadorEntrega`, `SolicitudPedido` | `validacion/*.java` |
| P11: el pedido pasa por estados con transiciones distintas | **State** (comportamiento) | `EstadoPedido`, `EstadoPendiente`, `EstadoConfirmado`, `EstadoPagado`, `EstadoEntregado`, `EstadoCancelado` | `estado/*.java` |
| P12: varias partes deben enterarse cuando un pedido cambia | **Observer** (comportamiento) | `ObservadorPedido`, `PublicadorPedidos` (sujeto), `ResumenVentas`, `NotificadorRestaurante`, `CorreoSimulado` | `observador/*.java` |
| P13: los reportes comparten estructura pero cambia el contenido | **Template Method** (comportamiento) | `ReporteBase`, `ReporteVentasPorPlato`, `ReporteVentasPorRestaurante`, `ReporteGenerado` | `reporte/*.java` |

Los patrones colaboran en un mismo caso de uso. Crear un pedido (F2) pasa por: los catálogos por nombre, los **Decorator** de `ArmadorItems`, la cadena de validación (**Chain**), el **Builder** con la **Strategy** de tarifa, el estado inicial (**State**) y el aviso a los **Observer**, todo dirigido por la **Facade**. Pagar (F5) usa **State** + **Adapter** + **Observer**. Los reportes (P13) filtran con `generaIngreso()`, que responde cada **State**.

---

## 3. Tabla de rutas

| Método | Ruta | Descripción | Códigos de respuesta |
|---|---|---|---|
| GET | `/api/restaurantes` | F1: lista de restaurantes | 200 |
| GET | `/api/restaurantes/{id}/carta` | F1: carta del restaurante (con banderas `restringido` y `disponible`) | 200, 400 (id no numérico), 404 |
| POST | `/api/pedidos` | F2: crear un pedido | 201, 400, 404, 409, 415 |
| GET | `/api/pedidos/{id}` | F3: consultar un pedido | 200, 400 (id no numérico), 404 |
| POST | `/api/pedidos/{id}/confirmar` | F4: confirmar | 200, 400, 404, 409 |
| POST | `/api/pedidos/{id}/cancelar` | F4: cancelar | 200, 400, 404, 409 |
| POST | `/api/pedidos/{id}/pago` | F5: pagar con la pasarela externa | 200, 400, 404, 409, 402 |
| GET | `/api/resumen` | F6: resumen de ventas | 200 |
| GET | `/api/reportes/{tipo}` | P13: reporte (`platos` o `restaurantes`) | 200, 400 (tipo desconocido) |

Cualquier ruta inexistente responde 404, un método HTTP no permitido responde 405 y un fallo inesperado responde 500. **Todos los errores** tienen el cuerpo `{"error": "mensaje"}`.

| Código | Cuándo se usa |
|---|---|
| 400 | Datos inválidos o regla incumplida: JSON roto, id no numérico, tipo de entrega, tarifa, adición o reporte desconocidos, plato fuera de la carta, monto mínimo, máximo de platos, edad, entrega en bicicleta con más de 5 platos |
| 402 | La pasarela de pago externa rechaza el cobro |
| 404 | Restaurante o pedido inexistente (incluye `restauranteId` ausente, que llega como 0) |
| 409 | Restaurante cerrado, plato agotado o transición de estado no permitida |
| 415 | El cuerpo no se envió como `application/json` |

---

## 4. Diagrama de clases del dominio

Incluye las **61 clases e interfaces** del paquete `dominio` (más `Instantanea`, el record anidado de `ResumenVentas`). Se leen así:

- `*--` **composición**: la clase crea el objeto con `new` y lo guarda.
- `o--` **agregación**: la clase recibe el objeto (constructor o método) y lo guarda.
- `..>` **dependencia**: solo lo usa, lo crea localmente o lo devuelve.

Notas de lectura: las flechas hacia las cuatro excepciones se omiten para que el dibujo se pueda leer (se lanzan desde validadores, estados, `Registro`, `Restaurante`, `PedidoBuilder`, `ArmadorItems` y la fachada). Los tipos del JDK (`Clock`, `IntSupplier`, `List`, `Map`) no se dibujan. En `SaboresYaFachada`, `*-- Pedido` indica que la fachada es quien dispara la creación (con el Builder) y la única que guarda y gobierna los pedidos.

```mermaid
classDiagram
    %% ---------- Modelo ----------
    class Plato {
        <<record>>
        +int id
        +String nombre
        +int precioBase
        +boolean restringido
        +boolean disponible
    }
    class Restaurante {
        +estaAbierto(hora) boolean
        +obtenerPlato(platoId) Plato
        +carta() List
    }
    class ItemPedido {
        <<record>>
        +int cantidad
        +subtotal() int
    }
    class Registro~T~ {
        +registrar(nombre, elemento) Registro
        +obtener(nombre) T
    }
    class Pedido {
        +confirmar()
        +cancelar()
        +pagar()
        +entregar()
        +verificarPago()
        +generaIngreso() boolean
        +total() int
        +cantidadPlatos() int
    }
    class PedidoBuilder {
        +id(id) PedidoBuilder
        +restaurante(r) PedidoBuilder
        +items(items) PedidoBuilder
        +entrega(e) PedidoBuilder
        +tarifa(t) PedidoBuilder
        +propina(p) PedidoBuilder
        +notas(n) PedidoBuilder
        +build() Pedido
    }

    %% ---------- Singleton ----------
    class ParametrosApp {
        +getInstance()$ ParametrosApp
        +siguienteIdPedido() int
        +montoMinimo() int
        +maxPlatos() int
        +edadMinima() int
    }

    %% ---------- Decorator ----------
    class ProductoPedido {
        <<interface>>
        +descripcion() String
        +precio() int
    }
    class PlatoBase
    class AdicionDecorator {
        <<abstract>>
        #nombre()* String
        #costo()* int
    }
    class QuesoExtra
    class PorcionPapas
    class SalsaExtra
    class BebidaAdicional

    %% ---------- Tipos de entrega ----------
    class TipoEntrega {
        <<interface>>
        +nombre() String
        +costo() int
        +minutosEstimados() int
        +validar(cantidadPlatos)
    }
    class EntregaMoto
    class EntregaBicicleta
    class EntregaLocal

    %% ---------- Strategy ----------
    class EstrategiaTarifa {
        <<interface>>
        +nombre() String
        +calcular(subtotalPlatos, costoEnvio) DesgloseTarifa
    }
    class DesgloseTarifa {
        <<record>>
        +int subtotal
        +int envio
        +int descuento
        +total() int
    }
    class TarifaNormal
    class TarifaEnvioGratis
    class TarifaPrimerPedido
    class TarifaPremium

    %% ---------- Chain of Responsibility ----------
    class SolicitudPedido {
        <<record>>
        +Integer edadCliente
        +LocalTime hora
        +totalPlatos() int
        +subtotal() int
        +contieneRestringidos() boolean
    }
    class ValidadorPedido {
        <<abstract>>
        +enlazar(siguiente) ValidadorPedido
        +validar(solicitud)
        #comprobar(solicitud)*
    }
    class ValidadorRestauranteAbierto
    class ValidadorDisponibilidad
    class ValidadorMaximoPlatos
    class ValidadorMontoMinimo
    class ValidadorEdad
    class ValidadorEntrega

    %% ---------- State ----------
    class EstadoPedido {
        <<interface>>
        +nombre() String
        +confirmar() EstadoPedido
        +cancelar() EstadoPedido
        +pagar() EstadoPedido
        +entregar() EstadoPedido
        +generaIngreso() boolean
    }
    class EstadoPendiente
    class EstadoConfirmado
    class EstadoPagado
    class EstadoEntregado
    class EstadoCancelado

    %% ---------- Observer ----------
    class ObservadorPedido {
        <<interface>>
        +alCrear(pedido)
        +alConfirmar(pedido)
        +alCancelar(pedido)
        +alPagar(pedido)
        +alEntregar(pedido)
    }
    class PublicadorPedidos {
        +suscribir(observador)
        +publicar(aviso, pedido)
    }
    class ResumenVentas {
        +instantanea() Instantanea
    }
    class Instantanea {
        <<record>>
        +int pedidosCreados
        +int pedidosCancelados
        +int pedidosPagados
        +int platosVendidos
        +long ingresos
    }
    class NotificadorRestaurante {
        +mensajes() List
    }
    class CorreoSimulado {
        +correos() List
    }

    %% ---------- Adapter ----------
    class ProcesadorPago {
        <<interface>>
        +cobrar(pedidoId, montoPesos) ResultadoPago
    }
    class ResultadoPago {
        <<record>>
        +boolean aprobado
        +String mensaje
    }
    class AdaptadorPasarelaExterna
    class PasarelaExterna {
        +procesarTransaccion(referencia, montoCentavos, moneda) RespuestaExterna
    }
    class RespuestaExterna {
        <<record>>
        +String codigo
        +String descripcion
    }

    %% ---------- Template Method ----------
    class ReporteBase {
        <<abstract>>
        +generar(pedidos) ReporteGenerado
        #titulo()* String
        #encabezado()* List
        #filas(vendidos)* List
        #totales(vendidos) List
        #aFilas(acumulado)$ List
    }
    class ReporteGenerado {
        <<record>>
        +String titulo
        +List encabezado
        +List filas
        +List totales
    }
    class ReporteVentasPorPlato
    class ReporteVentasPorRestaurante

    %% ---------- Facade ----------
    class DatosItem {
        <<record>>
        +int platoId
        +int cantidad
        +List adiciones
    }
    class DatosPedido {
        <<record>>
        +int restauranteId
        +String tipoEntrega
        +String tipoCliente
        +Integer edadCliente
        +Integer propina
        +String notas
    }
    class Catalogos {
        <<record>>
    }
    class ArmadorItems {
        +armar(restaurante, datos) List
    }
    class SaboresYaFachada {
        +listarRestaurantes() List
        +consultarRestaurante(id) Restaurante
        +crearPedido(datos) Pedido
        +consultarPedido(id) Pedido
        +confirmar(id) Pedido
        +cancelar(id) Pedido
        +pagar(id) Pedido
        +entregar(id) Pedido
        +resumen() Instantanea
        +reporte(tipo) ReporteGenerado
        +suscribir(observador)
    }

    %% ---------- Excepciones (extienden RuntimeException) ----------
    class SolicitudInvalidaException {
        <<exception>>
    }
    class NoEncontradoException {
        <<exception>>
    }
    class ConflictoException {
        <<exception>>
    }
    class PagoRechazadoException {
        <<exception>>
    }

    %% ===== Relaciones: modelo =====
    Restaurante o-- Plato : carta
    ItemPedido o-- Plato
    ItemPedido o-- ProductoPedido
    Pedido o-- Restaurante
    Pedido o-- ItemPedido : items
    Pedido o-- TipoEntrega
    Pedido o-- DesgloseTarifa
    Pedido *-- EstadoPedido : estado actual
    Pedido ..> PedidoBuilder : se construye con
    PedidoBuilder o-- Restaurante
    PedidoBuilder o-- ItemPedido
    PedidoBuilder o-- TipoEntrega
    PedidoBuilder o-- EstrategiaTarifa
    PedidoBuilder ..> Pedido : crea
    PedidoBuilder ..> DesgloseTarifa : calcula
    ParametrosApp *-- ParametrosApp : INSTANCIA unica

    %% ===== Decorator =====
    ProductoPedido <|.. PlatoBase
    ProductoPedido <|.. AdicionDecorator
    PlatoBase o-- Plato
    AdicionDecorator o-- ProductoPedido : envuelve
    AdicionDecorator <|-- QuesoExtra
    AdicionDecorator <|-- PorcionPapas
    AdicionDecorator <|-- SalsaExtra
    AdicionDecorator <|-- BebidaAdicional

    %% ===== Tipos de entrega =====
    TipoEntrega <|.. EntregaMoto
    TipoEntrega <|.. EntregaBicicleta
    TipoEntrega <|.. EntregaLocal

    %% ===== Strategy =====
    EstrategiaTarifa <|.. TarifaNormal
    EstrategiaTarifa <|.. TarifaEnvioGratis
    EstrategiaTarifa <|.. TarifaPrimerPedido
    EstrategiaTarifa <|.. TarifaPremium
    EstrategiaTarifa ..> DesgloseTarifa : devuelve

    %% ===== Chain of Responsibility =====
    ValidadorPedido o-- ValidadorPedido : siguiente
    ValidadorPedido <|-- ValidadorRestauranteAbierto
    ValidadorPedido <|-- ValidadorDisponibilidad
    ValidadorPedido <|-- ValidadorMaximoPlatos
    ValidadorPedido <|-- ValidadorMontoMinimo
    ValidadorPedido <|-- ValidadorEdad
    ValidadorPedido <|-- ValidadorEntrega
    ValidadorPedido ..> SolicitudPedido : valida
    SolicitudPedido o-- Restaurante
    SolicitudPedido o-- ItemPedido
    SolicitudPedido o-- TipoEntrega

    %% ===== State =====
    EstadoPedido <|.. EstadoPendiente
    EstadoPedido <|.. EstadoConfirmado
    EstadoPedido <|.. EstadoPagado
    EstadoPedido <|.. EstadoEntregado
    EstadoPedido <|.. EstadoCancelado
    EstadoPendiente ..> EstadoConfirmado : crea
    EstadoPendiente ..> EstadoCancelado : crea
    EstadoConfirmado ..> EstadoPagado : crea
    EstadoConfirmado ..> EstadoCancelado : crea
    EstadoPagado ..> EstadoEntregado : crea

    %% ===== Observer =====
    ObservadorPedido <|.. ResumenVentas
    ObservadorPedido <|.. NotificadorRestaurante
    ObservadorPedido <|.. CorreoSimulado
    ObservadorPedido ..> Pedido
    PublicadorPedidos o-- ObservadorPedido : avisa a
    PublicadorPedidos ..> Pedido
    ResumenVentas ..> Instantanea : devuelve

    %% ===== Adapter =====
    ProcesadorPago <|.. AdaptadorPasarelaExterna
    ProcesadorPago ..> ResultadoPago : devuelve
    AdaptadorPasarelaExterna o-- PasarelaExterna : adapta
    AdaptadorPasarelaExterna ..> ResultadoPago : crea
    AdaptadorPasarelaExterna ..> RespuestaExterna : usa
    PasarelaExterna ..> RespuestaExterna : devuelve

    %% ===== Template Method =====
    ReporteBase <|-- ReporteVentasPorPlato
    ReporteBase <|-- ReporteVentasPorRestaurante
    ReporteBase ..> Pedido : lee
    ReporteBase ..> ReporteGenerado : devuelve
    ReporteVentasPorPlato ..> ItemPedido : lee

    %% ===== Facade =====
    DatosPedido o-- DatosItem : items
    Catalogos o-- Registro : entregas, tarifas y reportes
    ArmadorItems o-- Registro : adiciones
    ArmadorItems ..> Restaurante
    ArmadorItems ..> DatosItem
    ArmadorItems ..> PlatoBase : crea
    ArmadorItems ..> ItemPedido : crea
    SaboresYaFachada o-- Restaurante
    SaboresYaFachada o-- Catalogos
    SaboresYaFachada o-- ArmadorItems
    SaboresYaFachada o-- ValidadorPedido : cadena
    SaboresYaFachada o-- ProcesadorPago
    SaboresYaFachada o-- ResumenVentas
    SaboresYaFachada *-- PublicadorPedidos : crea y guarda
    SaboresYaFachada *-- Pedido : guarda los creados
    SaboresYaFachada ..> PedidoBuilder : usa
    SaboresYaFachada ..> SolicitudPedido : crea
    SaboresYaFachada ..> DatosPedido
    SaboresYaFachada ..> ObservadorPedido
    SaboresYaFachada ..> TipoEntrega
    SaboresYaFachada ..> EstrategiaTarifa
    SaboresYaFachada ..> ItemPedido
    SaboresYaFachada ..> ResultadoPago
    SaboresYaFachada ..> ReporteGenerado : devuelve
    SaboresYaFachada ..> ReporteBase : genera
    SaboresYaFachada ..> Instantanea : devuelve
```

**Cómo se reconoce cada patrón en el dibujo:** Builder (`PedidoBuilder` crea `Pedido`), Singleton (`ParametrosApp` se contiene a sí misma), Decorator (`AdicionDecorator` envuelve un `ProductoPedido`), Adapter (`AdaptadorPasarelaExterna` implementa `ProcesadorPago` y envuelve `PasarelaExterna`), Facade (`SaboresYaFachada`), Strategy (`EstrategiaTarifa`), Chain (`ValidadorPedido` apunta a otro `ValidadorPedido`), State (`EstadoPedido`), Observer (`ObservadorPedido` + `PublicadorPedidos`) y Template Method (`ReporteBase`).

---

## 5. Diagrama de componentes

```mermaid
flowchart LR
    CL["Cliente HTTP<br/>(curl, Postman, navegador)"]
    EXT["Pasarela de pago externa (simulada)<br/>PasarelaExterna<br/>Interfaz ofrecida: procesarTransaccion<br/>(referencia, centavos, moneda)"]
    subgraph APP["Aplicacion Spring Boot (SaboresyaApplication)"]
        WEB["Componente web<br/>RestauranteController, PedidoController,<br/>ResumenController, ManejadorErrores y DTO<br/>Interfaz ofrecida: API REST /api/*"]
        CFG["Componente de configuracion<br/>SaboresyaConfig y AppConsola<br/>Interfaz ofrecida: beans de Spring"]
        DOM["Componente de dominio (sin Spring)<br/>SaboresYaFachada y los 10 patrones<br/>Interfaz ofrecida: SaboresYaFachada<br/>Interfaz requerida: ProcesadorPago"]
    end
    CL -->|"HTTP + JSON<br/>(ofrecida por web: API REST)"| WEB
    WEB -->|"requiere la interfaz SaboresYaFachada<br/>(crearPedido, confirmar, pagar, resumen...)"| DOM
    CFG -.->|"crea y conecta los objetos del dominio<br/>y carga los datos de ejemplo"| DOM
    CFG -.->|"ofrece el bean fachada<br/>que web recibe por constructor"| WEB
    DOM -->|"requiere procesarTransaccion<br/>(a traves de AdaptadorPasarelaExterna)"| EXT
    CFG -.->|"crea la pasarela y el adaptador"| EXT
```

Regla de arquitectura: el **dominio no depende de Spring ni de web ni de config**. La configuración ensambla el dominio y la capa web solo usa la fachada. El dominio necesita únicamente la interfaz `ProcesadorPago` (que implementa el adaptador) para hablar con la pasarela externa. La clase `PasarelaExterna` está empaquetada en `dominio/pago` solo porque es una simulación; conceptualmente es un tercero que no podemos modificar.

---

## 6. Reglas de negocio y decisiones de diseño

### Reglas de negocio

| Regla | Valor | Respuesta si se incumple |
|---|---|---|
| Plato en la carta del restaurante | Solo platos de ese restaurante | 400 |
| Plato disponible | `disponible = true` | 409 |
| Máximo de platos por pedido | **15 unidades** (suma de cantidades) | 400 |
| Monto mínimo | **$20.000** en platos con adiciones, sin envío | 400 |
| Restaurante abierto | Apertura inclusive, cierre exclusivo (ver horarios abajo) | 409 |
| Productos restringidos (licor) | Exigen `edadCliente` y **18 años o más** | 400 |
| Bicicleta | Máximo **5 platos** | 400 |
| Propina | Opcional, no negativa; se suma al total | 400 |
| Cantidad de cada plato | Mayor que cero | 400 |
| Pedido con al menos un plato | Obligatorio | 400 |

**Horarios de los datos de ejemplo** (hora de Bogotá): Parrilla Don Pepe 08:00 a 22:00, Pizzería Napoli 11:00 a 23:00, Sushi Noche 18:00 a 23:00. Tiramisú (id 6) está agotado y Cerveza Artesanal (id 3) es un producto restringido.

**Entregas:** moto $6.000 y 30 min; bicicleta $3.500 y 45 min (máximo 5 platos); recoger en el local $0 y 15 min.

**Tarifas** (campo `tipoCliente`): `NORMAL` (sin descuento), `ENVIO_GRATIS` (envío gratis si los platos suman $50.000 o más), `PRIMER_PEDIDO` (20 % de descuento sobre los platos) y `PREMIUM` (envío siempre gratis y 10 % de descuento sobre los platos). Total = platos + envío - descuento + propina.

**Estados y transiciones:**

| Estado | confirmar | cancelar | pagar | entregar |
|---|---|---|---|---|
| PENDIENTE | CONFIRMADO | CANCELADO | no (409) | no (409) |
| CONFIRMADO | no (409) | CANCELADO | PAGADO | no (409) |
| PAGADO | no (409) | no (409) | no (409) | ENTREGADO |
| ENTREGADO | no (409) | no (409) | no (409) | no (409) |
| CANCELADO | no (409) | no (409) | no (409) | no (409) |

Un pedido cancelado o entregado no puede confirmarse ni pagarse. Un pedido pagado tampoco puede volver a pagarse ni cancelarse.

**Resumen (F6):** cuenta pedidos creados, cancelados y pagados; los platos vendidos y los ingresos se suman cuando el pedido se **paga**. **Reportes (P13):** solo incluyen pedidos que generan ingreso (PAGADO y ENTREGADO).

### Decisiones de diseño

- **Pagar exige confirmar antes.** El enunciado deja abierto si un pedido pendiente puede pagarse directamente; se eligió que el pago solo sea válido desde CONFIRMADO. Cambiarlo es editar un solo estado (`EstadoPendiente.pagar()`).
- **Códigos HTTP.** Datos inválidos → 400; recurso inexistente → 404; choque con el estado del sistema (cerrado, agotado, transición no permitida) → 409; rechazo de la pasarela → 402.
- **Hora de Bogotá.** El reloj es un bean `Clock` con zona `America/Bogota`, independiente de la zona del servidor. Un restaurante cerrado responde 409.
- **`restauranteId` ausente llega como 0.** El DTO usa `int` (primitivo) y Jackson asigna 0 cuando falta la propiedad; como no existe el restaurante 0, la respuesta es **404** y no 400. Es una limitación conocida: usar `Integer` y rechazar `null` daría un 400 más preciso. Lo mismo ocurre con `platoId` o `cantidad` ausentes, que terminan en 400 por las reglas del dominio.
- **JSON roto o id no numérico → 400.** Los detecta Spring antes de llegar al controlador; el manejador los traduce a 400 con un mensaje genérico (no expone detalles internos).
- **Entregar sin ruta REST.** `SaboresYaFachada.entregar(id)` existe porque el estado ENTREGADO es parte del modelo, pero ninguna funcionalidad F1 a F6 lo pide, así que no se expuso. Por la API un pedido nunca llega a ENTREGADO; esa transición se prueba solo en `AppConsola`.
- **Los pedidos rechazados no consumen id.** El consecutivo se pide después de pasar la cadena de validación.
- **Tipos de entrega, tarifas, adiciones y reportes por nombre.** Una clase `Registro<T>` (un mapa con mensaje de error claro) los busca por nombre sin `if/switch`. No se considera un patrón del banco. Agregar una variante es una clase y una línea en `SaboresyaConfig`.
- **Concurrencia.** Los métodos de la fachada son `synchronized` porque la API atiende varias peticiones a la vez y los datos viven en memoria.
- **Pago.** La pasarela simulada rechaza cobros mayores a $400.000 (código "51"); el estado se valida **antes** de cobrar, así nunca se cobra un pedido que no se puede pagar, y si la pasarela rechaza el pedido queda en CONFIRMADO.
- **Auditoría de código (paso 3).** Se separaron `ArmadorItems` y `PublicadorPedidos` de la fachada (SRP), se eliminó código duplicado en tarifas, reportes y transiciones, y la fachada recibe el generador de ids en vez de llamar al Singleton (DIP).

---

## 7. Aportes por integrante

| Integrante | Aportes principales | Commits / archivos destacados |
|---|---|---|
| Juan Sebastian Herrera Rodriguez |  | [completar] |

---

## 8. Reflexión
 
**¿Qué patrón fue el más útil?** 
**State**. El pedido tiene cinco estados y cuatro acciones (confirmar, cancelar, pagar, entregar), y sin el patrón eso habría sido una tabla de `if` repartida por `Pedido` y la fachada. Con `EstadoPedido` cada estado dice solo lo que permite, todo lo demás lanza `ConflictoException` (409) por defecto, y el resto del sistema lo aprovecha sin saberlo: `Pedido.verificarPago()` revisa el estado antes de cobrar y `generaIngreso()` decide qué pedidos entran en los reportes. En segundo lugar, Strategy y el registro de catálogos hicieron que un cambio como "tarifa de estudiantes" sea una clase y una línea en `SaboresyaConfig`.
 
**¿Cuál fue el más difícil?** Facade, no por su código sino por mantenerla limpia. La primera versión de `SaboresYaFachada` armaba los ítems con decoradores, guardaba los observadores y repartía los avisos, y en la auditoría del paso 3 la detectamos como God Object: tuvimos que separar `ArmadorItems` y `PublicadorPedidos`. También costó justificar el Singleton: `ParametrosApp` solo se defiende por el consecutivo único, y por eso la fachada recibe un `IntSupplier` en vez de llamarlo directamente. Otro punto delicado fue la regla de los diagramas (composición si crea con `new` y guarda, agregación si recibe): al verificarla contra el código corregimos una flecha, porque `SaboresYaFachada` no hace `new Pedido`, lo recibe del Builder.
 
**¿Qué haríamos distinto?**
- Pruebas automáticas (JUnit) sobre el dominio en vez de depender solo de `AppConsola` y `pruebas.http`.
- Probar una ruta completa (por ejemplo, crear un pedido por HTTP) mucho antes, en vez de dejar toda la web para el final.
- Usar `Integer` para `restauranteId` en el DTO, de modo que un campo ausente dé 400 y no un 404 engañoso.
- Sacar de `ParametrosApp` los valores de las reglas (monto mínimo, máximo de platos, edad) hacia configuración, y decidir antes si el pago exige confirmar el pedido, porque lo fijamos como supuesto.
- Evitar que la demo dependa de la hora real: los horarios de los restaurantes hacen que el resultado cambie según el momento en que se ejecute.
 
**Aprendizajes del trabajo en equipo.** El proyecto se desarrolló de forma individual, con autorización del docente, trabajando como un equipo de dos con herramientas de IA (Claude y Gemini) bajo la guía del curso [completar: para qué usé cada una]. Lo más importante que aprendí es que dirigir a la IA es diseñar los pasos: primero el dominio, luego la auditoría, luego Spring, con reglas explícitas en cada instrucción (dominio sin Spring, sin `if` de variación, composición frente a agregación). Aprendí también que nada generado se acepta sin verificarlo: compilar, ejecutar la consola (53 comprobaciones) y contrastar los diagramas con el código revelaron errores reales, como la flecha equivocada y un manejador de errores que daba 500 ante un `Content-Type` incorrecto. Por último, entender es lo que permite defender: seguir el flujo de `crearPedido` clase por clase, explicar por qué cada relación es `*--` u `o--`, y saber qué línea tocar para un cambio en vivo, porque cada línea entregada es responsabilidad mía.
