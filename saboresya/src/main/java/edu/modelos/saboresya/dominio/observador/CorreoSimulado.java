package edu.modelos.saboresya.dominio.observador;

import edu.modelos.saboresya.dominio.modelo.Pedido;

import java.util.ArrayList;
import java.util.List;

/** Observador que simula el correo al cliente: guarda los mensajes que "enviaría". */
public class CorreoSimulado implements ObservadorPedido {

    private final List<String> correos = new ArrayList<>();

    @Override
    public void alCrear(Pedido pedido) {
        correos.add("[Correo] Recibimos tu pedido #" + pedido.id() + " por $" + pedido.total()
                + ". Tiempo estimado: " + pedido.entrega().minutosEstimados() + " min");
    }

    @Override
    public void alCancelar(Pedido pedido) {
        correos.add("[Correo] Tu pedido #" + pedido.id() + " fue cancelado");
    }

    @Override
    public void alPagar(Pedido pedido) {
        correos.add("[Correo] Recibimos el pago de $" + pedido.total() + " de tu pedido #" + pedido.id());
    }

    public List<String> correos() {
        return List.copyOf(correos);
    }
}
