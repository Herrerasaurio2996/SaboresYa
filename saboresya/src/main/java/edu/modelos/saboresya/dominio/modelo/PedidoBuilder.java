package edu.modelos.saboresya.dominio.modelo;

import edu.modelos.saboresya.dominio.entrega.TipoEntrega;
import edu.modelos.saboresya.dominio.excepcion.SolicitudInvalidaException;
import edu.modelos.saboresya.dominio.tarifa.DesgloseTarifa;
import edu.modelos.saboresya.dominio.tarifa.EstrategiaTarifa;

import java.util.ArrayList;
import java.util.List;

/**
 * PATRÓN BUILDER (P1). Un pedido tiene muchos datos y varios son opcionales (propina, notas);
 * el Builder los arma paso a paso y {@code build()} comprueba los obligatorios y calcula el
 * desglose con la estrategia de tarifa elegida.
 */
public class PedidoBuilder {

    // Visibilidad de paquete: Pedido los lee al construirse.
    int id;
    Restaurante restaurante;
    final List<ItemPedido> items = new ArrayList<>();
    TipoEntrega entrega;
    EstrategiaTarifa tarifa;
    int propina;
    String notas = "";

    public PedidoBuilder id(int id) {
        this.id = id;
        return this;
    }

    public PedidoBuilder restaurante(Restaurante restaurante) {
        this.restaurante = restaurante;
        return this;
    }

    public PedidoBuilder items(List<ItemPedido> items) {
        this.items.addAll(items);
        return this;
    }

    public PedidoBuilder entrega(TipoEntrega entrega) {
        this.entrega = entrega;
        return this;
    }

    public PedidoBuilder tarifa(EstrategiaTarifa tarifa) {
        this.tarifa = tarifa;
        return this;
    }

    /** Opcional. No puede ser negativa. */
    public PedidoBuilder propina(int propina) {
        if (propina < 0) {
            throw new SolicitudInvalidaException("La propina no puede ser negativa");
        }
        this.propina = propina;
        return this;
    }

    /** Opcional. */
    public PedidoBuilder notas(String notas) {
        this.notas = notas == null ? "" : notas;
        return this;
    }

    public Pedido build() {
        if (restaurante == null || entrega == null || tarifa == null || items.isEmpty()) {
            throw new SolicitudInvalidaException(
                    "Un pedido necesita restaurante, platos, tipo de entrega y tarifa");
        }
        int subtotal = items.stream().mapToInt(ItemPedido::subtotal).sum();
        DesgloseTarifa desglose = tarifa.calcular(subtotal, entrega.costo());
        return new Pedido(this, desglose);
    }
}
