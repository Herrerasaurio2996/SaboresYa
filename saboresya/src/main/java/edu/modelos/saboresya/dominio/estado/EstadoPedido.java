package edu.modelos.saboresya.dominio.estado;

import edu.modelos.saboresya.dominio.excepcion.ConflictoException;

/**
 * PATRÓN STATE (P11). Cada estado sabe qué transiciones permite y a qué estado lleva. Por
 * defecto toda transición está prohibida; cada estado concreto solo sobrescribe las suyas.
 * Sin el patrón, cada operación del pedido sería un if/switch sobre una bandera de estado.
 *
 * Las transiciones son funciones puras: devuelven el siguiente estado sin modificar nada.
 *
 * Transiciones permitidas:
 * PENDIENTE  -> confirmar -> CONFIRMADO, cancelar -> CANCELADO
 * CONFIRMADO -> pagar -> PAGADO, cancelar -> CANCELADO
 * PAGADO     -> entregar -> ENTREGADO
 * CANCELADO y ENTREGADO son finales.
 */
public interface EstadoPedido {

    String nombre();

    default EstadoPedido confirmar() {
        throw rechazo("confirmar");
    }

    default EstadoPedido cancelar() {
        throw rechazo("cancelar");
    }

    default EstadoPedido pagar() {
        throw rechazo("pagar");
    }

    default EstadoPedido entregar() {
        throw rechazo("entregar");
    }

    /** Indica si un pedido en este estado cuenta como venta cobrada (para los reportes). */
    default boolean generaIngreso() {
        return false;
    }

    private ConflictoException rechazo(String accion) {
        return new ConflictoException("No se puede " + accion + " un pedido en estado " + nombre());
    }
}
