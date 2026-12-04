package edu.modelos.saboresya.dominio.entrega;

/**
 * Forma de entregar el pedido. Cada tipo trae su costo, su tiempo estimado y, si las tiene,
 * sus reglas propias (por polimorfismo, sin if por tipo). Los tipos disponibles se registran
 * en la configuración.
 */
public interface TipoEntrega {

    String nombre();

    /** Costo del envío en pesos. */
    int costo();

    int minutosEstimados();

    /** Regla propia del tipo de entrega; por defecto no tiene restricciones. */
    default void validar(int cantidadPlatos) {
    }
}
