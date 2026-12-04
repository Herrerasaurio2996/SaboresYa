package edu.modelos.saboresya.dominio.excepcion;

/** Datos inválidos o regla de negocio incumplida por el cliente (la capa web la traduce a HTTP 400). */
public class SolicitudInvalidaException extends RuntimeException {
    public SolicitudInvalidaException(String mensaje) {
        super(mensaje);
    }
}
