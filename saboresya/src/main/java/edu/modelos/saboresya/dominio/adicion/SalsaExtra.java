package edu.modelos.saboresya.dominio.adicion;

/** Adición: salsa extra. */
public class SalsaExtra extends AdicionDecorator {

    public SalsaExtra(ProductoPedido producto) {
        super(producto);
    }

    @Override
    protected String nombre() {
        return "salsa extra";
    }

    @Override
    protected int costo() {
        return 1_500;
    }
}
