package edu.modelos.saboresya.dominio.modelo;

import edu.modelos.saboresya.dominio.entrega.TipoEntrega;
import edu.modelos.saboresya.dominio.estado.EstadoPedido;
import edu.modelos.saboresya.dominio.estado.EstadoPendiente;
import edu.modelos.saboresya.dominio.tarifa.DesgloseTarifa;

import java.util.List;

/**
 * Pedido de un cliente a un restaurante. Solo se crea con {@link PedidoBuilder}.
 * Su ciclo de vida lo gobierna el estado actual (patrón State): el pedido no decide
 * qué transiciones son válidas, se lo pregunta al estado.
 */
public class Pedido {

    private final int id;
    private final Restaurante restaurante;
    private final List<ItemPedido> items;
    private final TipoEntrega entrega;
    private final String tipoCliente;
    private final DesgloseTarifa desglose;
    private final int propina;
    private final String notas;
    private EstadoPedido estado = new EstadoPendiente();

    /** Visibilidad de paquete: el único camino de construcción es el Builder. */
    Pedido(PedidoBuilder b, DesgloseTarifa desglose) {
        this.id = b.id;
        this.restaurante = b.restaurante;
        this.items = List.copyOf(b.items);
        this.entrega = b.entrega;
        this.tipoCliente = b.tarifa.nombre();
        this.desglose = desglose;
        this.propina = b.propina;
        this.notas = b.notas;
    }

    public void confirmar() {
        estado = estado.confirmar();
    }

    public void cancelar() {
        estado = estado.cancelar();
    }

    public void pagar() {
        estado = estado.pagar();
    }

    public void entregar() {
        estado = estado.entregar();
    }

    /**
     * Comprueba que el estado actual permite pagar, sin cambiarlo. Las transiciones son
     * funciones puras, así que basta con pedirle al estado la siguiente. Permite cobrar a la
     * pasarela solo si el pago será válido.
     */
    public void verificarPago() {
        estado.pagar();
    }

    public boolean generaIngreso() {
        return estado.generaIngreso();
    }

    public int cantidadPlatos() {
        return items.stream().mapToInt(ItemPedido::cantidad).sum();
    }

    /** Total a pagar: platos + envío - descuento + propina. */
    public int total() {
        return desglose.total() + propina;
    }

    public int id() {
        return id;
    }

    public Restaurante restaurante() {
        return restaurante;
    }

    public List<ItemPedido> items() {
        return items;
    }

    public TipoEntrega entrega() {
        return entrega;
    }

    public String tipoCliente() {
        return tipoCliente;
    }

    public DesgloseTarifa desglose() {
        return desglose;
    }

    public int propina() {
        return propina;
    }

    public String notas() {
        return notas;
    }

    public EstadoPedido estado() {
        return estado;
    }
}
