package edu.modelos.saboresya.web;

import edu.modelos.saboresya.dominio.fachada.SaboresYaFachada;
import edu.modelos.saboresya.web.dto.ReporteRespuesta;
import edu.modelos.saboresya.web.dto.ResumenRespuesta;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** F6: resumen de ventas (Observer) y reportes (Template Method). */
@RestController
public class ResumenController {

    private final SaboresYaFachada fachada;

    public ResumenController(SaboresYaFachada fachada) {
        this.fachada = fachada;
    }

    @GetMapping("/api/resumen")
    public ResumenRespuesta resumen() {
        return ResumenRespuesta.de(fachada.resumen());
    }

    /** Tipos disponibles: platos, restaurantes (no distingue mayúsculas). */
    @GetMapping("/api/reportes/{tipo}")
    public ReporteRespuesta reporte(@PathVariable String tipo) {
        return ReporteRespuesta.de(fachada.reporte(tipo));
    }
}
