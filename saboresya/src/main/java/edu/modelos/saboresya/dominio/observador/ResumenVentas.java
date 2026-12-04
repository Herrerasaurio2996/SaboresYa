package edu.modelos.saboresya.dominio.observador;

import edu.modelos.saboresya.dominio.modelo.Pedido;

/** Observador que acumula las cifras del resumen (F6) a partir de los avisos de los pedidos. */
public class ResumenVentas implements ObservadorPedido {

    /** Foto de las cifras en un instante. */
    public record Instantanea(int pedidosCreados, int pedidosCancelados, int pedidosPagados,
                              int platosVendidos, long ingresos) {
    }

    private int pedidosCreados;
    private int pedidosCancelados;
    private int pedidosPagados;
    private int platosVendidos;
    private long ingresos;

    @Override
    public void alCrear(Pedido pedido) {
        pedidosCreados++;
    }

    @Override
    public void alCancelar(Pedido pedido) {
        pedidosCancelados++;
    }

    /** Un pedido cuenta como venta cuando se paga: ahí suman platos e ingresos. */
    @Override
    public void alPagar(Pedido pedido) {
        pedidosPagados++;
        platosVendidos += pedido.cantidadPlatos();
        ingresos += pedido.total();
    }

    public Instantanea instantanea() {
        return new Instantanea(pedidosCreados, pedidosCancelados, pedidosPagados, platosVendidos, ingresos);
    }
}
