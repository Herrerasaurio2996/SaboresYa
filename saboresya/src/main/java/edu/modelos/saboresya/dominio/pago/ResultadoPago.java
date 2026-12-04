package edu.modelos.saboresya.dominio.pago;

/** Resultado del cobro en el lenguaje del dominio. */
public record ResultadoPago(boolean aprobado, String mensaje) {
}
