package edu.modelos.saboresya.dominio.excepcion;

/** El recurso pedido (restaurante, pedido) no existe (HTTP 404). */
public class NoEncontradoException extends RuntimeException {
    public NoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
