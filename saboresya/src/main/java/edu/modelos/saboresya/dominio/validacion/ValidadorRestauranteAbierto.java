package edu.modelos.saboresya.dominio.validacion;

import edu.modelos.saboresya.dominio.excepcion.ConflictoException;

/** Regla: solo se reciben pedidos cuando el restaurante está abierto. */
public class ValidadorRestauranteAbierto extends ValidadorPedido {

    @Override
    protected void comprobar(SolicitudPedido solicitud) {
        if (!solicitud.restaurante().estaAbierto(solicitud.hora())) {
            throw new ConflictoException("El restaurante " + solicitud.restaurante().nombre()
                    + " está cerrado (atiende de " + solicitud.restaurante().apertura()
                    + " a " + solicitud.restaurante().cierre() + ")");
        }
    }
}
