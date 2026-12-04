package edu.modelos.saboresya.dominio.adicion;

/** Adición: queso extra. */
public class QuesoExtra extends AdicionDecorator {

    public QuesoExtra(ProductoPedido producto) {
        super(producto);
    }

    @Override
    protected String nombre() {
        return "queso extra";
    }

    @Override
    protected int costo() {
        return 2_500;
    }
}
