package edu.modelos.saboresya.dominio.adicion;

import edu.modelos.saboresya.dominio.modelo.Plato;

/** Componente concreto del Decorator: el plato de la carta, sin adiciones. */
public class PlatoBase implements ProductoPedido {

    private final Plato plato;

    public PlatoBase(Plato plato) {
        this.plato = plato;
    }

    @Override
    public String descripcion() {
        return plato.nombre();
    }

    @Override
    public int precio() {
        return plato.precioBase();
    }
}
