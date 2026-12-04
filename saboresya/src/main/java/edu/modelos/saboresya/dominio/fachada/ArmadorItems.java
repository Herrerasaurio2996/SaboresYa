package edu.modelos.saboresya.dominio.fachada;

import edu.modelos.saboresya.dominio.adicion.PlatoBase;
import edu.modelos.saboresya.dominio.adicion.ProductoPedido;
import edu.modelos.saboresya.dominio.excepcion.SolicitudInvalidaException;
import edu.modelos.saboresya.dominio.modelo.ItemPedido;
import edu.modelos.saboresya.dominio.modelo.Plato;
import edu.modelos.saboresya.dominio.modelo.Registro;
import edu.modelos.saboresya.dominio.modelo.Restaurante;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

/**
 * Convierte las líneas pedidas en ítems: busca el plato en la carta y le envuelve las adiciones
 * (patrón Decorator) con las funciones registradas en el catálogo. Se separó de la fachada (SRP).
 */
public class ArmadorItems {

    private final Registro<UnaryOperator<ProductoPedido>> adiciones;

    public ArmadorItems(Registro<UnaryOperator<ProductoPedido>> adiciones) {
        this.adiciones = adiciones;
    }

    public List<ItemPedido> armar(Restaurante restaurante, List<DatosItem> datos) {
        if (datos == null || datos.isEmpty()) {
            throw new SolicitudInvalidaException("El pedido debe incluir al menos un plato");
        }
        List<ItemPedido> items = new ArrayList<>();
        for (DatosItem dato : datos) {
            if (dato.cantidad() <= 0) {
                throw new SolicitudInvalidaException("La cantidad de cada plato debe ser mayor que cero");
            }
            Plato plato = restaurante.obtenerPlato(dato.platoId());
            ProductoPedido producto = new PlatoBase(plato);
            List<String> nombres = dato.adiciones() == null ? List.of() : dato.adiciones();
            for (String nombre : nombres) {
                producto = adiciones.obtener(nombre).apply(producto);
            }
            items.add(new ItemPedido(plato, producto, dato.cantidad()));
        }
        return items;
    }
}
