package edu.modelos.saboresya.dominio.estado;

/** Estado final: el cliente ya recibió el pedido. */
public class EstadoEntregado implements EstadoPedido {

    @Override
    public String nombre() {
        return "ENTREGADO";
    }

    @Override
    public boolean generaIngreso() {
        return true;
    }
}
