package edu.modelos.saboresya.dominio.tarifa;

/** Cliente ocasional: paga platos y envío completos. */
public class TarifaNormal implements EstrategiaTarifa {

    @Override
    public String nombre() {
        return "NORMAL";
    }

    @Override
    public DesgloseTarifa calcular(int subtotalPlatos, int costoEnvio) {
        return new DesgloseTarifa(subtotalPlatos, costoEnvio, 0);
    }
}
