package edu.modelos.saboresya.dominio.observador;

import edu.modelos.saboresya.dominio.modelo.Pedido;

import java.util.ArrayList;
import java.util.List;

/** Observador que simula el aviso al restaurante: guarda los mensajes que "enviaría". */
public class NotificadorRestaurante implements ObservadorPedido {

    private final List<String> mensajes = new ArrayList<>();

    @Override
    public void alCrear(Pedido pedido) {
        avisar(pedido, "nuevo pedido de " + pedido.cantidadPlatos() + " platos, entrega "
                + pedido.entrega().nombre());
    }

    @Override
    public void alConfirmar(Pedido pedido) {
        avisar(pedido, "confirmado: puede empezar a prepararlo");
    }

    @Override
    public void alCancelar(Pedido pedido) {
        avisar(pedido, "cancelado: no lo prepare");
    }

    @Override
    public void alPagar(Pedido pedido) {
        avisar(pedido, "pagado");
    }

    @Override
    public void alEntregar(Pedido pedido) {
        avisar(pedido, "entregado al cliente");
    }

    public List<String> mensajes() {
        return List.copyOf(mensajes);
    }

    private void avisar(Pedido pedido, String texto) {
        mensajes.add("[Restaurante " + pedido.restaurante().nombre() + "] Pedido #" + pedido.id() + " " + texto);
    }
}
