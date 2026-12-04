package edu.modelos.saboresya.dominio.adicion;

/** Adición: bebida (sin alcohol). */
public class BebidaAdicional extends AdicionDecorator {

    public BebidaAdicional(ProductoPedido producto) {
        super(producto);
    }

    @Override
    protected String nombre() {
        return "bebida";
    }

    @Override
    protected int costo() {
        return 5_000;
    }
}
