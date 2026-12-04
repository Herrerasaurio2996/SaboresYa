package edu.modelos.saboresya.dominio.modelo;

import edu.modelos.saboresya.dominio.adicion.ProductoPedido;

/**
 * Línea del pedido: el plato de la carta, el producto ya decorado con sus adiciones
 * y cuántas unidades se piden.
 */
public record ItemPedido(Plato plato, ProductoPedido producto, int cantidad) {

    public int subtotal() {
        return producto.precio() * cantidad;
    }
}
