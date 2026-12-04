package edu.modelos.saboresya.dominio.tarifa;

/** Suscriptor Premium: envío siempre gratis y descuento porcentual sobre los platos. */
public class TarifaPremium implements EstrategiaTarifa {

    private final int porcentaje;

    public TarifaPremium(int porcentaje) {
        this.porcentaje = porcentaje;
    }

    @Override
    public String nombre() {
        return "PREMIUM";
    }

    @Override
    public DesgloseTarifa calcular(int subtotalPlatos, int costoEnvio) {
        return DesgloseTarifa.conDescuentoPorcentual(subtotalPlatos, 0, porcentaje);
    }
}
