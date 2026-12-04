package edu.modelos.saboresya.dominio.validacion;

import edu.modelos.saboresya.dominio.excepcion.SolicitudInvalidaException;

/** Regla: si el pedido incluye productos restringidos, se exige la edad y que cumpla el mínimo. */
public class ValidadorEdad extends ValidadorPedido {

    private final int edadMinima;

    public ValidadorEdad(int edadMinima) {
        this.edadMinima = edadMinima;
    }

    @Override
    protected void comprobar(SolicitudPedido solicitud) {
        if (!solicitud.contieneRestringidos()) {
            return;
        }
        if (solicitud.edadCliente() == null) {
            throw new SolicitudInvalidaException(
                    "El pedido incluye productos restringidos: debe indicar la edad del cliente");
        }
        if (solicitud.edadCliente() < edadMinima) {
            throw new SolicitudInvalidaException(
                    "Los productos restringidos son para personas de " + edadMinima + " años o más");
        }
    }
}
