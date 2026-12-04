package edu.modelos.saboresya.dominio.excepcion;

/** La pasarela de pago externa rechazó el cobro (la capa web la traduce a HTTP 402). */
public class PagoRechazadoException extends RuntimeException {
    public PagoRechazadoException(String mensaje) {
        super(mensaje);
    }
}
