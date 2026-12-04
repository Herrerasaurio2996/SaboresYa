package edu.modelos.saboresya.dominio.observador;

import edu.modelos.saboresya.dominio.modelo.Pedido;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * Sujeto del patrón Observer: guarda los suscriptores y les reparte los avisos. Se separó de la
 * fachada para que ella solo orqueste casos de uso (SRP).
 */
public class PublicadorPedidos {

    private final List<ObservadorPedido> observadores = new ArrayList<>();

    public void suscribir(ObservadorPedido observador) {
        observadores.add(observador);
    }

    /** Envía el aviso indicado (por ejemplo {@code ObservadorPedido::alPagar}) a todos los suscriptores. */
    public void publicar(BiConsumer<ObservadorPedido, Pedido> aviso, Pedido pedido) {
        observadores.forEach(observador -> aviso.accept(observador, pedido));
    }
}
