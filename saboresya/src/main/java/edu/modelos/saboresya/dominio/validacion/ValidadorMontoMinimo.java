package edu.modelos.saboresya.dominio.validacion;

import edu.modelos.saboresya.dominio.excepcion.SolicitudInvalidaException;

/** Regla: el valor de los platos (con adiciones, sin envío) debe alcanzar un monto mínimo. */
public class ValidadorMontoMinimo extends ValidadorPedido {

    private final int minimo;

    public ValidadorMontoMinimo(int minimo) {
        this.minimo = minimo;
    }

    @Override
    protected void comprobar(SolicitudPedido solicitud) {
        if (solicitud.subtotal() < minimo) {
            throw new SolicitudInvalidaException("El valor de los platos (" + solicitud.subtotal()
                    + ") no alcanza el monto mínimo de " + minimo);
        }
    }
}
