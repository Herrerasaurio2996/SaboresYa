package edu.modelos.saboresya.dominio.reporte;

import java.util.List;

/** Reporte ya armado: título, encabezado de columnas, filas (valores en texto) y líneas de totales. */
public record ReporteGenerado(String titulo, List<String> encabezado, List<List<String>> filas,
                              List<String> totales) {
}
