package edu.modelos.saboresya.dominio.validacion;

import edu.modelos.saboresya.dominio.excepcion.ConflictoException;
import edu.modelos.saboresya.dominio.modelo.ItemPedido;

/** Regla: todos los platos del pedido deben estar disponibles. */
public class ValidadorDisponibilidad extends ValidadorPedido {

    @Override
    protected void comprobar(SolicitudPedido solicitud) {
        for (ItemPedido item : solicitud.items()) {
            if (!item.plato().disponible()) {
                throw new ConflictoException("El plato '" + item.plato().nombre() + "' no está disponible");
            }
        }
    }
}
