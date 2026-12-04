package edu.modelos.saboresya.web.dto;

import edu.modelos.saboresya.dominio.reporte.ReporteGenerado;

import java.util.List;

/** Reporte generado con el Template Method (P13). */
public record ReporteRespuesta(String titulo, List<String> columnas, List<List<String>> filas,
                               List<String> totales) {

    public static ReporteRespuesta de(ReporteGenerado r) {
        return new ReporteRespuesta(r.titulo(), r.encabezado(), r.filas(), r.totales());
    }
}
