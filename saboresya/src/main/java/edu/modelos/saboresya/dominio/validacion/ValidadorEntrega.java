package edu.modelos.saboresya.dominio.validacion;

/** Regla: el tipo de entrega elegido aplica sus propias restricciones (cada tipo sabe cuáles). */
public class ValidadorEntrega extends ValidadorPedido {

    @Override
    protected void comprobar(SolicitudPedido solicitud) {
        solicitud.entrega().validar(solicitud.totalPlatos());
    }
}
