package edu.modelos.saboresya.dominio.tarifa;

/** Cliente nuevo: descuento porcentual sobre el valor de los platos. */
public class TarifaPrimerPedido implements EstrategiaTarifa {

    private final int porcentaje;

    public TarifaPrimerPedido(int porcentaje) {
        this.porcentaje = porcentaje;
    }

    @Override
    public String nombre() {
        return "PRIMER_PEDIDO";
    }

    @Override
    public DesgloseTarifa calcular(int subtotalPlatos, int costoEnvio) {
        return DesgloseTarifa.conDescuentoPorcentual(subtotalPlatos, costoEnvio, porcentaje);
    }
}
