package edu.modelos.saboresya.dominio.reporte;

import edu.modelos.saboresya.dominio.modelo.Pedido;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * PATRÓN TEMPLATE METHOD (P13). {@link #generar} fija el esqueleto común de todo reporte
 * (solo pedidos cobrados; título, encabezado, filas, totales) y las subclases rellenan los pasos
 * que cambian. Sin el patrón, cada reporte repetiría la selección de pedidos y el cálculo de totales.
 */
public abstract class ReporteBase {

    /** Método plantilla: el orden de los pasos no se puede alterar. */
    public final ReporteGenerado generar(Collection<Pedido> pedidos) {
        List<Pedido> vendidos = pedidos.stream().filter(Pedido::generaIngreso).toList();
        return new ReporteGenerado(titulo(), encabezado(), filas(vendidos), totales(vendidos));
    }

    protected abstract String titulo();

    protected abstract List<String> encabezado();

    protected abstract List<List<String>> filas(List<Pedido> vendidos);

    /** Paso común (con implementación por defecto): cantidad de pedidos e ingresos. */
    protected List<String> totales(List<Pedido> vendidos) {
        long ingresos = vendidos.stream().mapToLong(Pedido::total).sum();
        return List.of("Pedidos incluidos: " + vendidos.size(), "Ingresos: " + ingresos);
    }

    /** Apoyo común: convierte "nombre -> [cantidad, valor]" en filas de texto. */
    protected static List<List<String>> aFilas(Map<String, long[]> acumulado) {
        return acumulado.entrySet().stream()
                .map(e -> List.of(e.getKey(), String.valueOf(e.getValue()[0]), String.valueOf(e.getValue()[1])))
                .toList();
    }
}
