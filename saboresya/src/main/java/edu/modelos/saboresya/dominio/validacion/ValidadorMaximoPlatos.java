package edu.modelos.saboresya.dominio.validacion;

import edu.modelos.saboresya.dominio.excepcion.SolicitudInvalidaException;

/** Regla: un pedido no puede superar un máximo de platos (unidades). */
public class ValidadorMaximoPlatos extends ValidadorPedido {

    private final int maximo;

    public ValidadorMaximoPlatos(int maximo) {
        this.maximo = maximo;
    }

    @Override
    protected void comprobar(SolicitudPedido solicitud) {
        if (solicitud.totalPlatos() > maximo) {
            throw new SolicitudInvalidaException("Un pedido admite máximo " + maximo
                    + " platos y se pidieron " + solicitud.totalPlatos());
        }
    }
}
