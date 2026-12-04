package edu.modelos.saboresya.dominio.estado;

/** Pedido recién creado: se puede confirmar o cancelar. */
public class EstadoPendiente implements EstadoPedido {

    @Override
    public String nombre() {
        return "PENDIENTE";
    }

    @Override
    public EstadoPedido confirmar() {
        return new EstadoConfirmado();
    }

    @Override
    public EstadoPedido cancelar() {
        return new EstadoCancelado();
    }
}
