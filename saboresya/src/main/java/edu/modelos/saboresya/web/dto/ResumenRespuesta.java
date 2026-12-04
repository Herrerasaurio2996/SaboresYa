package edu.modelos.saboresya.web.dto;

import edu.modelos.saboresya.dominio.observador.ResumenVentas;

/** Resumen de ventas (F6). */
public record ResumenRespuesta(int pedidosCreados, int pedidosCancelados, int pedidosPagados,
                               int platosVendidos, long ingresos) {

    public static ResumenRespuesta de(ResumenVentas.Instantanea r) {
        return new ResumenRespuesta(r.pedidosCreados(), r.pedidosCancelados(), r.pedidosPagados(),
                r.platosVendidos(), r.ingresos());
    }
}
