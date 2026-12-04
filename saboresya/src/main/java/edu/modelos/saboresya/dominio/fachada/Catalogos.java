package edu.modelos.saboresya.dominio.fachada;

import edu.modelos.saboresya.dominio.entrega.TipoEntrega;
import edu.modelos.saboresya.dominio.modelo.Registro;
import edu.modelos.saboresya.dominio.reporte.ReporteBase;
import edu.modelos.saboresya.dominio.tarifa.EstrategiaTarifa;

/** Los catálogos de variantes que la configuración arma y entrega a la fachada. */
public record Catalogos(Registro<TipoEntrega> entregas,
                        Registro<EstrategiaTarifa> tarifas,
                        Registro<ReporteBase> reportes) {
}
