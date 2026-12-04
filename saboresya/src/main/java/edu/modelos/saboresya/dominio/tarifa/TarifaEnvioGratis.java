package edu.modelos.saboresya.dominio.tarifa;

/** Promoción: el envío es gratis cuando los platos alcanzan un monto. */
public class TarifaEnvioGratis implements EstrategiaTarifa {

    private final int montoMinimo;

    public TarifaEnvioGratis(int montoMinimo) {
        this.montoMinimo = montoMinimo;
    }

    @Override
    public String nombre() {
        return "ENVIO_GRATIS";
    }

    @Override
    public DesgloseTarifa calcular(int subtotalPlatos, int costoEnvio) {
        int envio = subtotalPlatos >= montoMinimo ? 0 : costoEnvio;
        return new DesgloseTarifa(subtotalPlatos, envio, 0);
    }
}
