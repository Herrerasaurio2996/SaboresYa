package edu.modelos.saboresya.dominio.estado;

/** Estado final: el pedido se canceló y no admite ninguna transición. */
public class EstadoCancelado implements EstadoPedido {

    @Override
    public String nombre() {
        return "CANCELADO";
    }
}
