package edu.modelos.saboresya.dominio.observador;

import edu.modelos.saboresya.dominio.modelo.Pedido;

/**
 * PATRÓN OBSERVER (P12). La fachada (sujeto) avisa a todos los observadores suscritos cada vez
 * que un pedido cambia; ella no sabe quiénes son ni qué hacen con el aviso. Sin el patrón, la
 * fachada llamaría a mano al resumen, al restaurante y al correo, y agregar un destinatario
 * obligaría a editarla.
 *
 * Cada observador sobrescribe solo los avisos que le interesan.
 */
public interface ObservadorPedido {

    default void alCrear(Pedido pedido) {
    }

    default void alConfirmar(Pedido pedido) {
    }

    default void alCancelar(Pedido pedido) {
    }

    default void alPagar(Pedido pedido) {
    }

    default void alEntregar(Pedido pedido) {
    }
}
