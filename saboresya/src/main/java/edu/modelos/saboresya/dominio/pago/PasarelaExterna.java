package edu.modelos.saboresya.dominio.pago;

/**
 * Pasarela de pago de un tercero, SIMULADA (el "adaptado" del patrón Adapter). Su formato no
 * coincide con el del dominio: recibe el monto en centavos, la moneda y una referencia de texto,
 * y responde con códigos. En un caso real sería una librería externa que no podemos modificar.
 * Simulación: rechaza con código "51" los cobros que superan el límite de la tarjeta de prueba.
 */
public class PasarelaExterna {

    private static final long LIMITE_CENTAVOS = 400_000L * 100;

    public RespuestaExterna procesarTransaccion(String referencia, long montoCentavos, String moneda) {
        if (montoCentavos > LIMITE_CENTAVOS) {
            return new RespuestaExterna("51", "FONDOS_INSUFICIENTES (ref " + referencia + ")");
        }
        return new RespuestaExterna("00", "APROBADA (ref " + referencia + ", " + moneda + ")");
    }
}
