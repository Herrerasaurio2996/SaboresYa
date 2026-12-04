package edu.modelos.saboresya.dominio.fachada;

import edu.modelos.saboresya.dominio.entrega.TipoEntrega;
import edu.modelos.saboresya.dominio.excepcion.NoEncontradoException;
import edu.modelos.saboresya.dominio.excepcion.PagoRechazadoException;
import edu.modelos.saboresya.dominio.modelo.ItemPedido;
import edu.modelos.saboresya.dominio.modelo.Pedido;
import edu.modelos.saboresya.dominio.modelo.PedidoBuilder;
import edu.modelos.saboresya.dominio.modelo.Restaurante;
import edu.modelos.saboresya.dominio.observador.ObservadorPedido;
import edu.modelos.saboresya.dominio.observador.PublicadorPedidos;
import edu.modelos.saboresya.dominio.observador.ResumenVentas;
import edu.modelos.saboresya.dominio.pago.ProcesadorPago;
import edu.modelos.saboresya.dominio.pago.ResultadoPago;
import edu.modelos.saboresya.dominio.reporte.ReporteGenerado;
import edu.modelos.saboresya.dominio.tarifa.EstrategiaTarifa;
import edu.modelos.saboresya.dominio.validacion.SolicitudPedido;
import edu.modelos.saboresya.dominio.validacion.ValidadorPedido;

import java.time.Clock;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.IntSupplier;

/**
 * PATRÓN FACADE (P6). Única puerta de entrada al dominio: el cliente de la API (el controlador)
 * llama a un método y la fachada orquesta disponibilidad, tarifa, validación, creación, pago y
 * avisos. Sin ella, el controlador tendría que conocer y ordenar todas esas piezas (y la lógica
 * de negocio terminaría en la capa web). Solo orquesta: armar ítems y repartir avisos los hacen
 * {@link ArmadorItems} y {@link PublicadorPedidos}.
 *
 * Los métodos son synchronized porque la API web atiende peticiones en varios hilos y los
 * datos viven en memoria.
 */
public class SaboresYaFachada {

    private final Map<Integer, Restaurante> restaurantes = new LinkedHashMap<>();
    private final Catalogos catalogos;
    private final ArmadorItems armador;
    private final ValidadorPedido validaciones;
    private final ProcesadorPago pasarela;
    private final ResumenVentas resumen;
    private final IntSupplier generadorId;
    private final Clock reloj;
    private final Map<Integer, Pedido> pedidos = new LinkedHashMap<>();
    private final PublicadorPedidos publicador = new PublicadorPedidos();

    public SaboresYaFachada(List<Restaurante> restaurantes, Catalogos catalogos, ArmadorItems armador,
                            ValidadorPedido validaciones, ProcesadorPago pasarela, ResumenVentas resumen,
                            IntSupplier generadorId, Clock reloj) {
        restaurantes.forEach(restaurante -> this.restaurantes.put(restaurante.id(), restaurante));
        this.catalogos = catalogos;
        this.armador = armador;
        this.validaciones = validaciones;
        this.pasarela = pasarela;
        this.resumen = resumen;
        this.generadorId = generadorId;
        this.reloj = reloj;
        publicador.suscribir(resumen); // el resumen (F6) siempre recibe los avisos
    }

    /** Suscribe un observador adicional (restaurante, correo...). */
    public synchronized void suscribir(ObservadorPedido observador) {
        publicador.suscribir(observador);
    }

    // ---- F1: restaurantes y carta ----

    public synchronized List<Restaurante> listarRestaurantes() {
        return List.copyOf(restaurantes.values());
    }

    /** Devuelve el restaurante con su carta ({@link Restaurante#carta()}). */
    public synchronized Restaurante consultarRestaurante(int restauranteId) {
        return buscarRestaurante(restauranteId);
    }

    // ---- F2: crear pedido ----

    public synchronized Pedido crearPedido(DatosPedido datos) {
        Restaurante restaurante = buscarRestaurante(datos.restauranteId());
        TipoEntrega entrega = catalogos.entregas().obtener(datos.tipoEntrega());
        EstrategiaTarifa tarifa = catalogos.tarifas().obtener(datos.tipoCliente());
        List<ItemPedido> items = armador.armar(restaurante, datos.items());

        // Cadena de validación: si alguna regla falla, lanza y no se crea nada ni se gasta consecutivo.
        validaciones.validar(new SolicitudPedido(restaurante, items, entrega, datos.edadCliente(),
                LocalTime.now(reloj)));

        Pedido pedido = new PedidoBuilder()
                .id(generadorId.getAsInt())
                .restaurante(restaurante)
                .items(items)
                .entrega(entrega)
                .tarifa(tarifa)
                .propina(datos.propina() == null ? 0 : datos.propina())
                .notas(datos.notas())
                .build();
        pedidos.put(pedido.id(), pedido);
        publicador.publicar(ObservadorPedido::alCrear, pedido);
        return pedido;
    }

    // ---- F3: consultar pedido ----

    public synchronized Pedido consultarPedido(int pedidoId) {
        return buscarPedido(pedidoId);
    }

    // ---- F4 y F5: transiciones (el estado decide si son válidas) ----

    public synchronized Pedido confirmar(int pedidoId) {
        return transicionar(pedidoId, Pedido::confirmar, ObservadorPedido::alConfirmar);
    }

    public synchronized Pedido cancelar(int pedidoId) {
        return transicionar(pedidoId, Pedido::cancelar, ObservadorPedido::alCancelar);
    }

    public synchronized Pedido pagar(int pedidoId) {
        return transicionar(pedidoId, this::cobrarYMarcarPagado, ObservadorPedido::alPagar);
    }

    /** Marca el pedido como entregado (último paso del ciclo; la API web no lo expone por ahora). */
    public synchronized Pedido entregar(int pedidoId) {
        return transicionar(pedidoId, Pedido::entregar, ObservadorPedido::alEntregar);
    }

    // ---- F6: resumen y reportes ----

    public synchronized ResumenVentas.Instantanea resumen() {
        return resumen.instantanea();
    }

    public synchronized ReporteGenerado reporte(String tipo) {
        return catalogos.reportes().obtener(tipo).generar(pedidos.values());
    }

    // ---- apoyo interno ----

    /** Busca el pedido, aplica la transición y, si fue válida, avisa a los observadores. */
    private Pedido transicionar(int pedidoId, Consumer<Pedido> accion, BiConsumer<ObservadorPedido, Pedido> aviso) {
        Pedido pedido = buscarPedido(pedidoId);
        accion.accept(pedido);
        publicador.publicar(aviso, pedido);
        return pedido;
    }

    /** Valida el estado antes de cobrar (nunca se cobra un pedido que no se puede pagar), cobra y marca. */
    private void cobrarYMarcarPagado(Pedido pedido) {
        pedido.verificarPago();
        ResultadoPago resultado = pasarela.cobrar(pedido.id(), pedido.total());
        if (!resultado.aprobado()) {
            throw new PagoRechazadoException("Pago rechazado: " + resultado.mensaje());
        }
        pedido.pagar();
    }

    private Restaurante buscarRestaurante(int restauranteId) {
        Restaurante restaurante = restaurantes.get(restauranteId);
        if (restaurante == null) {
            throw new NoEncontradoException("El restaurante " + restauranteId + " no existe");
        }
        return restaurante;
    }

    private Pedido buscarPedido(int pedidoId) {
        Pedido pedido = pedidos.get(pedidoId);
        if (pedido == null) {
            throw new NoEncontradoException("El pedido " + pedidoId + " no existe");
        }
        return pedido;
    }
}
