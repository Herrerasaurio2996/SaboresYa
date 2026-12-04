package edu.modelos.saboresya.dominio.validacion;

import edu.modelos.saboresya.dominio.entrega.TipoEntrega;
import edu.modelos.saboresya.dominio.modelo.ItemPedido;
import edu.modelos.saboresya.dominio.modelo.Restaurante;

import java.time.LocalTime;
import java.util.List;

/**
 * Lo que recorre la cadena de validación: los datos del pedido que se quiere crear, antes de
 * que el pedido exista. La edad es opcional (null si el cliente no la informó).
 */
public record SolicitudPedido(Restaurante restaurante, List<ItemPedido> items, TipoEntrega entrega,
                              Integer edadCliente, LocalTime hora) {

    public int totalPlatos() {
        return items.stream().mapToInt(ItemPedido::cantidad).sum();
    }

    /** Valor de los platos con sus adiciones, sin envío. */
    public int subtotal() {
        return items.stream().mapToInt(ItemPedido::subtotal).sum();
    }

    public boolean contieneRestringidos() {
        return items.stream().anyMatch(item -> item.plato().restringido());
    }
}
