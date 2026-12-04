package edu.modelos.saboresya.dominio.estado;

/** Pedido confirmado: se puede pagar o cancelar. */
public class EstadoConfirmado implements EstadoPedido {

    @Override
    public String nombre() {
        return "CONFIRMADO";
    }

    @Override
    public EstadoPedido pagar() {
        return new EstadoPagado();
    }

    @Override
    public EstadoPedido cancelar() {
        return new EstadoCancelado();
    }
}
