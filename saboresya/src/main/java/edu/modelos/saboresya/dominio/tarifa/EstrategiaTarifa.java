package edu.modelos.saboresya.dominio.tarifa;

/**
 * PATRÓN STRATEGY (P9). Cada forma de cobrar vive en su propia clase y el pedido la recibe ya
 * elegida. Sin el patrón, el cálculo del total sería un if/else por tipo de cliente que habría
 * que editar cada vez que aparezca una tarifa nueva.
 */
public interface EstrategiaTarifa {

    String nombre();

    DesgloseTarifa calcular(int subtotalPlatos, int costoEnvio);
}
