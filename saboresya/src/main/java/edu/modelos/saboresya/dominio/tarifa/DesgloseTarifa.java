package edu.modelos.saboresya.dominio.tarifa;

/** Resultado de aplicar una tarifa: platos, envío cobrado y descuento (todo en pesos). */
public record DesgloseTarifa(int subtotal, int envio, int descuento) {

    /** Desglose con un descuento porcentual sobre los platos (lo comparten las tarifas con descuento). */
    public static DesgloseTarifa conDescuentoPorcentual(int subtotal, int envio, int porcentaje) {
        return new DesgloseTarifa(subtotal, envio, subtotal * porcentaje / 100);
    }

    public int total() {
        return subtotal + envio - descuento;
    }
}
