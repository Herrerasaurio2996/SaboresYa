package edu.modelos.saboresya.dominio.reporte;

import edu.modelos.saboresya.dominio.modelo.Pedido;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Reporte: cantidad de pedidos e ingresos (total cobrado) por restaurante. */
public class ReporteVentasPorRestaurante extends ReporteBase {

    @Override
    protected String titulo() {
        return "Ventas por restaurante";
    }

    @Override
    protected List<String> encabezado() {
        return List.of("Restaurante", "Pedidos", "Ingresos");
    }

    @Override
    protected List<List<String>> filas(List<Pedido> vendidos) {
        // Por restaurante: [0] = pedidos, [1] = ingresos.
        Map<String, long[]> acumulado = new TreeMap<>();
        for (Pedido pedido : vendidos) {
            long[] cifras = acumulado.computeIfAbsent(pedido.restaurante().nombre(), nombre -> new long[2]);
            cifras[0]++;
            cifras[1] += pedido.total();
        }
        return aFilas(acumulado);
    }
}
