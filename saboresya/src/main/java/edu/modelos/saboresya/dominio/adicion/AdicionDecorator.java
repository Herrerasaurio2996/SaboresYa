package edu.modelos.saboresya.dominio.adicion;

/**
 * PATRÓN DECORATOR (P4). Una adición envuelve un producto y le suma descripción y precio.
 * Como cada decorador es a su vez un {@link ProductoPedido}, las adiciones se combinan en
 * cualquier orden y cantidad. Sin el patrón habría una clase por cada combinación
 * (HamburguesaConQuesoYPapas...) o un if por adición dentro del cálculo del precio.
 */
public abstract class AdicionDecorator implements ProductoPedido {

    private final ProductoPedido producto;

    protected AdicionDecorator(ProductoPedido producto) {
        this.producto = producto;
    }

    /** Nombre de la adición, tal como se muestra en la descripción. */
    protected abstract String nombre();

    /** Pesos que suma la adición. */
    protected abstract int costo();

    @Override
    public String descripcion() {
        return producto.descripcion() + " + " + nombre();
    }

    @Override
    public int precio() {
        return producto.precio() + costo();
    }
}
