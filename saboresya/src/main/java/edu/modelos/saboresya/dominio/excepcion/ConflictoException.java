package edu.modelos.saboresya.dominio.excepcion;

/**
 * La petición es válida pero choca con el estado actual del sistema: restaurante cerrado,
 * plato agotado o transición de estado no permitida (HTTP 409).
 */
public class ConflictoException extends RuntimeException {
    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
