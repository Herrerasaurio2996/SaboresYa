package edu.modelos.saboresya.dominio.reporte;

import edu.modelos.saboresya.dominio.modelo.ItemPedido;
import edu.modelos.saboresya.dominio.modelo.Pedido;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Reporte: unidades vendidas e ingreso por plato (valor de las líneas, con adiciones). */
public class ReporteVentasPorPlato extends ReporteBase {

    @Override
    protected String titulo() {
        return "Ventas por plato";
    }

    @Override
    protected List<String> encabezado() {
        return List.of("Plato", "Unidades", "Ingreso");
    }

    @Override
    protected List<List<String>> filas(List<Pedido> vendidos) {
        // Por plato: [0] = unidades, [1] = ingreso.
        Map<String, long[]> acumulado = new TreeMap<>();
        for (Pedido pedido : vendidos) {
            for (ItemPedido item : pedido.items()) {
                long[] cifras = acumulado.computeIfAbsent(item.plato().nombre(), nombre -> new long[2]);
                cifras[0] += item.cantidad();
                cifras[1] += item.subtotal();
            }
        }
        return aFilas(acumulado);
    }
}
