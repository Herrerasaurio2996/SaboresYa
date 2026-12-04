package edu.modelos.saboresya.dominio.estado;

/** Pedido cobrado: solo falta entregarlo. Ya no se puede cancelar ni volver a pagar. */
public class EstadoPagado implements EstadoPedido {

    @Override
    public String nombre() {
        return "PAGADO";
    }

    @Override
    public EstadoPedido entregar() {
        return new EstadoEntregado();
    }

    @Override
    public boolean generaIngreso() {
        return true;
    }
}
