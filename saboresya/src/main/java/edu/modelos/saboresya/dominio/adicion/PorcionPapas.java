package edu.modelos.saboresya.dominio.adicion;

/** Adición: porción de papas. */
public class PorcionPapas extends AdicionDecorator {

    public PorcionPapas(ProductoPedido producto) {
        super(producto);
    }

    @Override
    protected String nombre() {
        return "porción de papas";
    }

    @Override
    protected int costo() {
        return 6_000;
    }
}
