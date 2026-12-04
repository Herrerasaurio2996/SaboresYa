package edu.modelos.saboresya.dominio.pago;

/** Interfaz de pago que el dominio espera (el "objetivo" del patrón Adapter). */
public interface ProcesadorPago {

    /** Cobra el monto (en pesos) del pedido indicado. */
    ResultadoPago cobrar(int pedidoId, int montoPesos);
}
